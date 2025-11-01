package com.hospital.history.controller;

import com.hospital.history.model.AppointmentHistory;
import com.hospital.history.model.AppointmentStatus;
import com.hospital.history.service.AppointmentHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class AppointmentHistoryController {

    private final AppointmentHistoryService appointmentHistoryService;

    @QueryMapping
    public List<AppointmentHistory> patientHistory(@Argument Long patientId) {
        return appointmentHistoryService.getPatientHistory(patientId);
    }

    @QueryMapping
    public List<AppointmentHistory> doctorHistory(@Argument Long doctorId) {
        return appointmentHistoryService.getDoctorHistory(doctorId);
    }

    @QueryMapping
    public List<AppointmentHistory> upcomingAppointments(@Argument Long patientId) {
        return appointmentHistoryService.getUpcomingAppointments(patientId);
    }

    @QueryMapping
    public List<AppointmentHistory> allAppointments() {
        return appointmentHistoryService.getAllAppointments();
    }

    @QueryMapping
    public List<AppointmentHistory> appointmentsByStatus(@Argument AppointmentStatus status) {
        return appointmentHistoryService.getAppointmentsByStatus(status);
    }

    @QueryMapping
    public List<AppointmentHistory> appointmentHistory(@Argument Long appointmentId) {
        return appointmentHistoryService.getAppointmentHistory(appointmentId);
    }
}
