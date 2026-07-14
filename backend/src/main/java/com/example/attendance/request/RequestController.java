package com.example.attendance.request;

import com.example.attendance.request.dto.CreateRequestBody;
import com.example.attendance.request.dto.RequestResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<RequestResponse> create(
            @Valid @RequestBody CreateRequestBody body,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Request request = requestService.createRequest(userId, body);
        return ResponseEntity.status(HttpStatus.CREATED).body(RequestResponse.from(request));
    }

    @GetMapping
    public ResponseEntity<Map<String, List<RequestResponse>>> getMyRequests(
            @RequestParam(required = false) RequestStatus status,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        List<RequestResponse> requests = requestService.getMyRequests(userId, status).stream()
                .map(RequestResponse::from)
                .toList();
        return ResponseEntity.ok(Map.of("requests", requests));
    }
}
