package com.example.attendance.paidleave;

import com.example.attendance.paidleave.dto.PaidLeaveBalanceResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/paid-leave")
public class PaidLeaveController {

    private final PaidLeaveService paidLeaveService;

    public PaidLeaveController(PaidLeaveService paidLeaveService) {
        this.paidLeaveService = paidLeaveService;
    }

    @GetMapping("/balance")
    public ResponseEntity<PaidLeaveBalanceResponse> getBalance(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        int fiscalYear = LocalDate.now().getYear();
        PaidLeaveBalance balance = paidLeaveService.getBalance(userId, fiscalYear);
        return ResponseEntity.ok(PaidLeaveBalanceResponse.from(balance));
    }
}
