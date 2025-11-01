package com.hospital.notification.service;

import com.hospital.notification.dto.AppointmentMessage;
import com.hospital.notification.model.Notification;
import com.hospital.notification.model.NotificationStatus;
import com.hospital.notification.model.NotificationType;
import com.hospital.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public void processAppointmentNotification(AppointmentMessage message) {
        log.info("Processando notificação para consulta: {}", message.getAppointmentId());

        Notification notification = new Notification();
        notification.setAppointmentId(message.getAppointmentId());
        notification.setPatientId(message.getPatientId());
        notification.setPatientName(message.getPatientName());
        notification.setPatientEmail(message.getPatientEmail());
        notification.setDoctorName(message.getDoctorName());
        notification.setAppointmentDateTime(message.getDateTime());
        notification.setType(NotificationType.EMAIL);
        notification.setStatus(NotificationStatus.PENDING);

        String emailMessage = buildEmailMessage(message);
        notification.setMessage(emailMessage);

        notification = notificationRepository.save(notification);

        // Enviar email
        try {
            emailService.sendEmail(
                    message.getPatientEmail(),
                    getEmailSubject(message.getEventType()),
                    emailMessage
            );
            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            log.info("Email enviado com sucesso para: {}", message.getPatientEmail());
        } catch (Exception e) {
            log.error("Erro ao enviar email", e);
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
        }

        notificationRepository.save(notification);
    }

    private String buildEmailMessage(AppointmentMessage message) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
        String formattedDateTime = message.getDateTime().format(formatter);

        return switch (message.getEventType()) {
            case "CREATED" -> String.format(
                    """
                    Olá %s,

                    Sua consulta foi agendada com sucesso!

                    Detalhes da consulta:
                    - Médico: %s
                    - Data e Hora: %s
                    - Status: %s

                    Por favor, compareça com 15 minutos de antecedência.

                    Atenciosamente,
                    Hospital System
                    """,
                    message.getPatientName(),
                    message.getDoctorName(),
                    formattedDateTime,
                    message.getStatus()
            );
            case "UPDATED" -> String.format(
                    """
                    Olá %s,

                    Sua consulta foi atualizada!

                    Novos detalhes da consulta:
                    - Médico: %s
                    - Data e Hora: %s
                    - Status: %s

                    Por favor, fique atento às alterações.

                    Atenciosamente,
                    Hospital System
                    """,
                    message.getPatientName(),
                    message.getDoctorName(),
                    formattedDateTime,
                    message.getStatus()
            );
            case "CANCELLED" -> String.format(
                    """
                    Olá %s,

                    Sua consulta foi cancelada.

                    Detalhes da consulta cancelada:
                    - Médico: %s
                    - Data e Hora: %s

                    Entre em contato conosco se tiver dúvidas.

                    Atenciosamente,
                    Hospital System
                    """,
                    message.getPatientName(),
                    message.getDoctorName(),
                    formattedDateTime
            );
            default -> String.format(
                    """
                    Olá %s,

                    Há uma atualização sobre sua consulta com %s em %s.

                    Atenciosamente,
                    Hospital System
                    """,
                    message.getPatientName(),
                    message.getDoctorName(),
                    formattedDateTime
            );
        };
    }

    private String getEmailSubject(String eventType) {
        return switch (eventType) {
            case "CREATED" -> "Consulta Agendada - Hospital System";
            case "UPDATED" -> "Consulta Atualizada - Hospital System";
            case "CANCELLED" -> "Consulta Cancelada - Hospital System";
            default -> "Notificação de Consulta - Hospital System";
        };
    }

    public List<Notification> getPatientNotifications(Long patientId) {
        return notificationRepository.findByPatientId(patientId);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }
}
