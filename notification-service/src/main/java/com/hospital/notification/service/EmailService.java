package com.hospital.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Serviço de envio de emails.
 * Para ambiente de desenvolvimento, apenas loga as mensagens.
 * Em produção, deve-se integrar com um serviço de email real (SendGrid, AWS SES, etc.)
 */
@Service
@Slf4j
public class EmailService {

    public void sendEmail(String to, String subject, String body) {
        log.info("==================================================");
        log.info("ENVIANDO EMAIL");
        log.info("Para: {}", to);
        log.info("Assunto: {}", subject);
        log.info("Mensagem:");
        log.info(body);
        log.info("==================================================");

        // Em produção, implementar o envio real do email
        // Exemplo com Spring Mail:
        // SimpleMailMessage message = new SimpleMailMessage();
        // message.setTo(to);
        // message.setSubject(subject);
        // message.setText(body);
        // mailSender.send(message);
    }
}
