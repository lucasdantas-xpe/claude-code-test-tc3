package com.hospital.appointment.dto;

import com.hospital.appointment.model.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String name;
    private String email;
    private UserRole role;
    private String cpf;
    private String telefone;
    private String crm;
    private String especialidade;
}
