package com.hospital.history.repository;

import com.hospital.history.model.AppointmentHistory;
import com.hospital.history.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentHistoryRepository extends JpaRepository<AppointmentHistory, Long> {

    List<AppointmentHistory> findByPatientId(Long patientId);

    List<AppointmentHistory> findByDoctorId(Long doctorId);

    List<AppointmentHistory> findByAppointmentId(Long appointmentId);

    List<AppointmentHistory> findByStatus(AppointmentStatus status);

    @Query("SELECT ah FROM AppointmentHistory ah WHERE ah.patientId = :patientId AND ah.dateTime > :now ORDER BY ah.dateTime")
    List<AppointmentHistory> findUpcomingAppointmentsByPatient(@Param("patientId") Long patientId, @Param("now") LocalDateTime now);

    @Query("SELECT ah FROM AppointmentHistory ah WHERE ah.patientId = :patientId ORDER BY ah.dateTime DESC")
    List<AppointmentHistory> findPatientHistoryOrderByDateDesc(@Param("patientId") Long patientId);
}
