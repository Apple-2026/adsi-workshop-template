package com.example.attendance.request;

import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import com.example.attendance.employee.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApprovalController.class)
@AutoConfigureMockMvc(addFilters = false)
class ApprovalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RequestService requestService;

    @MockitoBean
    private EmployeeRepository employeeRepository;

    private MockHttpSession createSession(Long userId) {
        var session = new MockHttpSession();
        session.setAttribute("userId", userId);
        return session;
    }

    @Test
    @DisplayName("GET /api/approvals/pending: 未処理一覧が取得できる")
    void getPending_returns200() throws Exception {
        var request = Request.builder()
                .id(10L).employeeId(3L).approverId(99L)
                .type(RequestType.LEAVE).status(RequestStatus.PENDING)
                .targetDate(LocalDate.of(2026, 7, 15))
                .leaveType(LeaveType.FULL_DAY)
                .build();
        when(requestService.getPendingApprovals(99L)).thenReturn(List.of(request));

        var employee = Employee.builder().id(3L).name("鈴木花子").email("suzuki@example.com")
                .password("pass").role(Role.EMPLOYEE).build();
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(employee));

        mockMvc.perform(get("/api/approvals/pending")
                        .session(createSession(99L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requests[0].id").value(10))
                .andExpect(jsonPath("$.requests[0].employee.name").value("鈴木花子"));
    }

    @Test
    @DisplayName("POST /api/approvals/{id}/approve: 承認が成功する")
    void approve_returns200() throws Exception {
        var request = Request.builder()
                .id(10L).employeeId(3L).approverId(99L)
                .type(RequestType.LEAVE).status(RequestStatus.APPROVED)
                .targetDate(LocalDate.of(2026, 7, 15))
                .leaveType(LeaveType.FULL_DAY)
                .build();
        when(requestService.approve(10L, 99L)).thenReturn(request);

        mockMvc.perform(post("/api/approvals/10/approve")
                        .session(createSession(99L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @DisplayName("POST /api/approvals/{id}/reject: 差し戻しが成功する")
    void reject_returns200() throws Exception {
        var request = Request.builder()
                .id(10L).employeeId(3L).approverId(99L)
                .type(RequestType.LEAVE).status(RequestStatus.REJECTED)
                .targetDate(LocalDate.of(2026, 7, 15))
                .leaveType(LeaveType.FULL_DAY)
                .build();
        when(requestService.reject(10L, 99L)).thenReturn(request);

        mockMvc.perform(post("/api/approvals/10/reject")
                        .session(createSession(99L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }
}
