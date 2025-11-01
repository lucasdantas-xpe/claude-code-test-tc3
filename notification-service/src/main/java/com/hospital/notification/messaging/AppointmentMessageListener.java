package com.hospital.notification.messaging;

import com.hospital.notification.dto.AppointmentMessage;
import com.hospital.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentMessageListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "appointment.queue")
    public void receiveAppointmentMessage(AppointmentMessage message) {
        log.info("Mensagem recebida do RabbitMQ no Notification Service: {}", message);

        try {
            notificationService.processAppointmentNotification(message);
        } catch (Exception e) {
            log.error("Erro ao processar notificação", e);
        }
    }
}
