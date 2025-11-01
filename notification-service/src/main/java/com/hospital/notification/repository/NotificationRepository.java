package com.hospital.notification.repository;

import com.hospital.notification.model.Notification;
import com.hospital.notification.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByPatientId(Long patientId);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findByAppointmentId(Long appointmentId);
}
