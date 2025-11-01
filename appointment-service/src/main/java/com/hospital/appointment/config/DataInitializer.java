package com.hospital.appointment.config;

import com.hospital.appointment.model.User;
import com.hospital.appointment.model.UserRole;
import com.hospital.appointment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                log.info("Criando usuários de teste...");

                // Criar médico
                User medico = new User();
                medico.setUsername("medico");
                medico.setPassword(passwordEncoder.encode("medico123"));
                medico.setName("Dr. João Silva");
                medico.setEmail("medico@hospital.com");
                medico.setRole(UserRole.MEDICO);
                medico.setCrm("12345-SP");
                medico.setEspecialidade("Cardiologia");
                userRepository.save(medico);

                // Criar enfermeiro
                User enfermeiro = new User();
                enfermeiro.setUsername("enfermeiro");
                enfermeiro.setPassword(passwordEncoder.encode("enfermeiro123"));
                enfermeiro.setName("Maria Santos");
                enfermeiro.setEmail("enfermeiro@hospital.com");
                enfermeiro.setRole(UserRole.ENFERMEIRO);
                enfermeiro.setCrm("54321-SP");
                userRepository.save(enfermeiro);

                // Criar paciente
                User paciente = new User();
                paciente.setUsername("paciente");
                paciente.setPassword(passwordEncoder.encode("paciente123"));
                paciente.setName("Carlos Oliveira");
                paciente.setEmail("paciente@hospital.com");
                paciente.setRole(UserRole.PACIENTE);
                paciente.setCpf("123.456.789-00");
                paciente.setTelefone("(11) 98765-4321");
                userRepository.save(paciente);

                // Criar mais um paciente
                User paciente2 = new User();
                paciente2.setUsername("paciente2");
                paciente2.setPassword(passwordEncoder.encode("paciente123"));
                paciente2.setName("Ana Paula Costa");
                paciente2.setEmail("paciente2@hospital.com");
                paciente2.setRole(UserRole.PACIENTE);
                paciente2.setCpf("987.654.321-00");
                paciente2.setTelefone("(11) 91234-5678");
                userRepository.save(paciente2);

                log.info("Usuários de teste criados com sucesso!");
                log.info("Médico - username: medico, password: medico123");
                log.info("Enfermeiro - username: enfermeiro, password: enfermeiro123");
                log.info("Paciente - username: paciente, password: paciente123");
                log.info("Paciente2 - username: paciente2, password: paciente123");
            }
        };
    }
}
