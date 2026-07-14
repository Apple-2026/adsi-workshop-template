package com.example.attendance.timerecord;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TimeRecordRepository extends JpaRepository<TimeRecord, Long> {

    List<TimeRecord> findByEmployeeIdAndRecordDateOrderByClockInAsc(Long employeeId, LocalDate recordDate);

    List<TimeRecord> findByEmployeeIdAndRecordDateBetweenOrderByRecordDateAscClockInAsc(
            Long employeeId, LocalDate startDate, LocalDate endDate);

    Optional<TimeRecord> findFirstByEmployeeIdAndRecordDateAndClockOutIsNullOrderByClockInDesc(
            Long employeeId, LocalDate recordDate);
}
