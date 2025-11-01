package com.hospital.appointment.dto;

import com.hospital.appointment.model.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentUpdateRequest {
    private LocalDateTime dateTime;
    private AppointmentStatus status;
    private String observacoes;
    private String diagnostico;
    private String prescricao;
}
