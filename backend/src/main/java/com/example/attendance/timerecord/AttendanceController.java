package com.example.attendance.timerecord;

import com.example.attendance.timerecord.dto.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private static final String SESSION_USER_ID = "userId";

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/clock-in")
    public ResponseEntity<TimeRecordResponse> clockIn(
            @Valid @RequestBody ClockRequest request, HttpSession session) {
        Long employeeId = (Long) session.getAttribute(SESSION_USER_ID);
        var response = attendanceService.clockIn(employeeId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/clock-out")
    public ResponseEntity<TimeRecordResponse> clockOut(
            @Valid @RequestBody ClockRequest request, HttpSession session) {
        Long employeeId = (Long) session.getAttribute(SESSION_USER_ID);
        var response = attendanceService.clockOut(employeeId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/today")
    public ResponseEntity<TodayAttendanceResponse> getToday(HttpSession session) {
        Long employeeId = (Long) session.getAttribute(SESSION_USER_ID);
        var response = attendanceService.getToday(employeeId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<MonthlyHistoryResponse> getHistory(
            @RequestParam String yearMonth, HttpSession session) {
        Long employeeId = (Long) session.getAttribute(SESSION_USER_ID);
        var response = attendanceService.getMonthlyHistory(employeeId, yearMonth);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/export")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam String yearMonth, HttpSession session) {
        Long employeeId = (Long) session.getAttribute(SESSION_USER_ID);
        byte[] csv = attendanceService.exportCsv(employeeId, yearMonth);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=attendance_" + yearMonth + ".csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }
}
