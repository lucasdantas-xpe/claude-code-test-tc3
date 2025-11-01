package com.hospital.appointment.service;

import com.hospital.appointment.config.RabbitMQConfig;
import com.hospital.appointment.dto.*;
import com.hospital.appointment.model.Appointment;
import com.hospital.appointment.model.User;
import com.hospital.appointment.model.UserRole;
import com.hospital.appointment.repository.AppointmentRepository;
import com.hospital.appointment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        User patient = userRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado"));

        User doctor = userRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Médico não encontrado"));

        if (patient.getRole() != UserRole.PACIENTE) {
            throw new RuntimeException("O usuário informado não é um paciente");
        }

        if (doctor.getRole() != UserRole.MEDICO) {
            throw new RuntimeException("O usuário informado não é um médico");
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setDateTime(request.getDateTime());
        appointment.setObservacoes(request.getObservacoes());

        appointment = appointmentRepository.save(appointment);

        // Enviar mensagem para RabbitMQ
        sendAppointmentMessage(appointment, "CREATED");

        return convertToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse updateAppointment(Long id, AppointmentUpdateRequest request) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consulta não encontrada"));

        if (request.getDateTime() != null) {
            appointment.setDateTime(request.getDateTime());
        }
        if (request.getStatus() != null) {
            appointment.setStatus(request.getStatus());
        }
        if (request.getObservacoes() != null) {
            appointment.setObservacoes(request.getObservacoes());
        }
        if (request.getDiagnostico() != null) {
            appointment.setDiagnostico(request.getDiagnostico());
        }
        if (request.getPrescricao() != null) {
            appointment.setPrescricao(request.getPrescricao());
        }

        appointment = appointmentRepository.save(appointment);

        // Enviar mensagem para RabbitMQ
        sendAppointmentMessage(appointment, "UPDATED");

        return convertToResponse(appointment);
    }

    public AppointmentResponse getAppointmentById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consulta não encontrada"));

        // Verificar permissões
        checkAccessPermission(appointment);

        return convertToResponse(appointment);
    }

    public List<AppointmentResponse> getAllAppointments() {
        User currentUser = getCurrentUser();

        List<Appointment> appointments;
        if (currentUser.getRole() == UserRole.PACIENTE) {
            // Pacientes só veem suas próprias consultas
            appointments = appointmentRepository.findByPatientId(currentUser.getId());
        } else {
            // Médicos e enfermeiros veem todas
            appointments = appointmentRepository.findAll();
        }

        return appointments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getUpcomingAppointments() {
        User currentUser = getCurrentUser();
        LocalDateTime now = LocalDateTime.now();

        List<Appointment> appointments;
        if (currentUser.getRole() == UserRole.PACIENTE) {
            appointments = appointmentRepository.findUpcomingAppointmentsByPatient(currentUser.getId(), now);
        } else if (currentUser.getRole() == UserRole.MEDICO) {
            appointments = appointmentRepository.findUpcomingAppointmentsByDoctor(currentUser.getId(), now);
        } else {
            appointments = appointmentRepository.findAll().stream()
                    .filter(a -> a.getDateTime().isAfter(now))
                    .collect(Collectors.toList());
        }

        return appointments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        User currentUser = getCurrentUser();

        // Pacientes só podem ver suas próprias consultas
        if (currentUser.getRole() == UserRole.PACIENTE && !currentUser.getId().equals(patientId)) {
            throw new AccessDeniedException("Você não tem permissão para visualizar consultas de outros pacientes");
        }

        List<Appointment> appointments = appointmentRepository.findByPatientId(patientId);
        return appointments.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Consulta não encontrada"));

        appointmentRepository.delete(appointment);

        // Enviar mensagem para RabbitMQ
        sendAppointmentMessage(appointment, "CANCELLED");
    }

    private void sendAppointmentMessage(Appointment appointment, String eventType) {
        try {
            AppointmentMessage message = new AppointmentMessage();
            message.setAppointmentId(appointment.getId());
            message.setPatientId(appointment.getPatient().getId());
            message.setPatientName(appointment.getPatient().getName());
            message.setPatientEmail(appointment.getPatient().getEmail());
            message.setDoctorId(appointment.getDoctor().getId());
            message.setDoctorName(appointment.getDoctor().getName());
            message.setDateTime(appointment.getDateTime());
            message.setStatus(appointment.getStatus().name());
            message.setEventType(eventType);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.APPOINTMENT_EXCHANGE,
                    RabbitMQConfig.APPOINTMENT_ROUTING_KEY,
                    message
            );

            log.info("Mensagem enviada para RabbitMQ: {}", message);
        } catch (Exception e) {
            log.error("Erro ao enviar mensagem para RabbitMQ", e);
            // Não falhar a operação se o envio da mensagem falhar
        }
    }

    private void checkAccessPermission(Appointment appointment) {
        User currentUser = getCurrentUser();

        // Pacientes só podem ver suas próprias consultas
        if (currentUser.getRole() == UserRole.PACIENTE &&
                !appointment.getPatient().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Você não tem permissão para visualizar esta consulta");
        }
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    private AppointmentResponse convertToResponse(Appointment appointment) {
        AppointmentResponse response = new AppointmentResponse();
        response.setId(appointment.getId());
        response.setPatient(convertUserToResponse(appointment.getPatient()));
        response.setDoctor(convertUserToResponse(appointment.getDoctor()));
        response.setDateTime(appointment.getDateTime());
        response.setStatus(appointment.getStatus());
        response.setObservacoes(appointment.getObservacoes());
        response.setDiagnostico(appointment.getDiagnostico());
        response.setPrescricao(appointment.getPrescricao());
        response.setCreatedAt(appointment.getCreatedAt());
        response.setUpdatedAt(appointment.getUpdatedAt());
        return response;
    }

    private UserResponse convertUserToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setCpf(user.getCpf());
        response.setTelefone(user.getTelefone());
        response.setCrm(user.getCrm());
        response.setEspecialidade(user.getEspecialidade());
        return response;
    }
}
