package com.hospital.history.service;

import com.hospital.history.model.AppointmentHistory;
import com.hospital.history.model.AppointmentStatus;
import com.hospital.history.repository.AppointmentHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentHistoryService {

    private final AppointmentHistoryRepository appointmentHistoryRepository;

    public List<AppointmentHistory> getPatientHistory(Long patientId) {
        log.info("Buscando histórico do paciente: {}", patientId);
        return appointmentHistoryRepository.findPatientHistoryOrderByDateDesc(patientId);
    }

    public List<AppointmentHistory> getDoctorHistory(Long doctorId) {
        log.info("Buscando histórico do médico: {}", doctorId);
        return appointmentHistoryRepository.findByDoctorId(doctorId);
    }

    public List<AppointmentHistory> getUpcomingAppointments(Long patientId) {
        log.info("Buscando consultas futuras do paciente: {}", patientId);
        return appointmentHistoryRepository.findUpcomingAppointmentsByPatient(patientId, LocalDateTime.now());
    }

    public List<AppointmentHistory> getAllAppointments() {
        log.info("Buscando todas as consultas");
        return appointmentHistoryRepository.findAll();
    }

    public List<AppointmentHistory> getAppointmentsByStatus(AppointmentStatus status) {
        log.info("Buscando consultas com status: {}", status);
        return appointmentHistoryRepository.findByStatus(status);
    }

    public List<AppointmentHistory> getAppointmentHistory(Long appointmentId) {
        log.info("Buscando histórico da consulta: {}", appointmentId);
        return appointmentHistoryRepository.findByAppointmentId(appointmentId);
    }

    public void saveAppointmentHistory(AppointmentHistory appointmentHistory) {
        log.info("Salvando histórico da consulta: {}", appointmentHistory.getAppointmentId());
        appointmentHistoryRepository.save(appointmentHistory);
    }
}
