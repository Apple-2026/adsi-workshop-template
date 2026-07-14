package com.example.attendance.request;

import com.example.attendance.request.dto.ApprovalRequestItem;
import com.example.attendance.request.dto.RequestResponse;
import com.example.attendance.employee.EmployeeRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final RequestService requestService;
    private final EmployeeRepository employeeRepository;

    public ApprovalController(RequestService requestService, EmployeeRepository employeeRepository) {
        this.requestService = requestService;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping("/pending")
    public ResponseEntity<Map<String, List<ApprovalRequestItem>>> getPending(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        List<ApprovalRequestItem> items = requestService.getPendingApprovals(userId).stream()
                .map(r -> {
                    String name = employeeRepository.findById(r.getEmployeeId())
                            .map(e -> e.getName())
                            .orElse("不明");
                    return ApprovalRequestItem.from(r, name);
                })
                .toList();
        return ResponseEntity.ok(Map.of("requests", items));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<RequestResponse> approve(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Request request = requestService.approve(id, userId);
        return ResponseEntity.ok(RequestResponse.from(request));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<RequestResponse> reject(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Request request = requestService.reject(id, userId);
        return ResponseEntity.ok(RequestResponse.from(request));
    }
}
