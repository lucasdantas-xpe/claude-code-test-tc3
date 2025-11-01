package com.hospital.appointment.model;

public enum AppointmentStatus {
    AGENDADA,    // Consulta agendada
    CONFIRMADA,  // Paciente confirmou presença
    REALIZADA,   // Consulta foi realizada
    CANCELADA,   // Consulta cancelada
    FALTOU       // Paciente não compareceu
}
