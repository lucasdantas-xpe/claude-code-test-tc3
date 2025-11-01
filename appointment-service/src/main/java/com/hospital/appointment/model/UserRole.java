package com.hospital.appointment.model;

public enum UserRole {
    MEDICO,      // Médicos: podem visualizar e editar o histórico de consultas
    ENFERMEIRO,  // Enfermeiros: podem registrar consultas e acessar o histórico
    PACIENTE     // Pacientes: podem visualizar apenas as suas consultas
}
