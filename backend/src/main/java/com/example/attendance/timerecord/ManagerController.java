package com.example.attendance.timerecord;

import com.example.attendance.timerecord.dto.MonthlyHistoryResponse;
import com.example.attendance.timerecord.dto.SubordinatesTodayResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/manager")
public class ManagerController {

    private static final String SESSION_USER_ID = "userId";

    private final AttendanceService attendanceService;

    public ManagerController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/subordinates/today")
    public ResponseEntity<SubordinatesTodayResponse> getSubordinatesToday(HttpSession session) {
        Long managerId = (Long) session.getAttribute(SESSION_USER_ID);
        var response = attendanceService.getSubordinatesToday(managerId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/subordinates/{employeeId}/history")
    public ResponseEntity<MonthlyHistoryResponse> getSubordinateHistory(
            @PathVariable Long employeeId,
            @RequestParam String yearMonth,
            HttpSession session) {
        Long managerId = (Long) session.getAttribute(SESSION_USER_ID);
        var response = attendanceService.getSubordinateHistory(managerId, employeeId, yearMonth);
        return ResponseEntity.ok(response);
    }
}
