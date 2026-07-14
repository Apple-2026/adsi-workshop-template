package com.example.attendance.timerecord;

import com.example.attendance.timerecord.dto.*;

public interface AttendanceService {

    TimeRecordResponse clockIn(Long employeeId, ClockRequest request);

    TimeRecordResponse clockOut(Long employeeId, ClockRequest request);

    TodayAttendanceResponse getToday(Long employeeId);

    MonthlyHistoryResponse getMonthlyHistory(Long employeeId, String yearMonth);

    byte[] exportCsv(Long employeeId, String yearMonth);

    SubordinatesTodayResponse getSubordinatesToday(Long managerId);

    MonthlyHistoryResponse getSubordinateHistory(Long managerId, Long employeeId, String yearMonth);
}
