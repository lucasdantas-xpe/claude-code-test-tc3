package com.hospital.history.messaging;

import com.hospital.history.dto.AppointmentMessage;
import com.hospital.history.model.AppointmentHistory;
import com.hospital.history.model.AppointmentStatus;
import com.hospital.history.service.AppointmentHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentMessageListener {

    private final AppointmentHistoryService appointmentHistoryService;

    @RabbitListener(queues = "appointment.queue")
    public void receiveAppointmentMessage(AppointmentMessage message) {
        log.info("Mensagem recebida do RabbitMQ: {}", message);

        try {
            AppointmentHistory history = new AppointmentHistory();
            history.setAppointmentId(message.getAppointmentId());
            history.setPatientId(message.getPatientId());
            history.setPatientName(message.getPatientName());
            history.setPatientEmail(message.getPatientEmail());
            history.setDoctorId(message.getDoctorId());
            history.setDoctorName(message.getDoctorName());
            history.setDateTime(message.getDateTime());
            history.setStatus(AppointmentStatus.valueOf(message.getStatus()));
            history.setEventType(message.getEventType());

            appointmentHistoryService.saveAppointmentHistory(history);
            log.info("Histórico salvo com sucesso para consulta: {}", message.getAppointmentId());
        } catch (Exception e) {
            log.error("Erro ao processar mensagem do RabbitMQ", e);
        }
    }
}
