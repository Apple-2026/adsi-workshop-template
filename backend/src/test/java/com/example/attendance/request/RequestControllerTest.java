package com.example.attendance.request;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.request.dto.CreateRequestBody;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RequestController.class)
@AutoConfigureMockMvc(addFilters = false)
class RequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RequestService requestService;

    private MockHttpSession createSession(Long userId) {
        var session = new MockHttpSession();
        session.setAttribute("userId", userId);
        return session;
    }

    @Test
    @DisplayName("POST /api/requests: 正常に201が返される")
    void create_returns201() throws Exception {
        var request = Request.builder()
                .id(1L).employeeId(1L).approverId(99L)
                .type(RequestType.ATTENDANCE_CORRECTION)
                .status(RequestStatus.PENDING)
                .targetDate(LocalDate.of(2026, 7, 10))
                .correctedClockIn("09:00").correctedClockOut("18:00")
                .reason("打刻忘れ")
                .build();
        when(requestService.createRequest(eq(1L), any(CreateRequestBody.class))).thenReturn(request);

        var body = new CreateRequestBody(
                RequestType.ATTENDANCE_CORRECTION,
                LocalDate.of(2026, 7, 10),
                "09:00", "18:00", null, "打刻忘れ", null);

        mockMvc.perform(post("/api/requests")
                        .session(createSession(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.type").value("ATTENDANCE_CORRECTION"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("POST /api/requests: バリデーションエラーで409")
    void create_businessError_returns409() throws Exception {
        when(requestService.createRequest(eq(1L), any(CreateRequestBody.class)))
                .thenThrow(new BusinessException("REASON_REQUIRED", "勤怠修正申請には理由が必須です"));

        var body = new CreateRequestBody(
                RequestType.ATTENDANCE_CORRECTION,
                LocalDate.of(2026, 7, 10),
                "09:00", "18:00", null, null, null);

        mockMvc.perform(post("/api/requests")
                        .session(createSession(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("REASON_REQUIRED"));
    }

    @Test
    @DisplayName("GET /api/requests: 自分の申請一覧が取得できる")
    void getMyRequests_returns200() throws Exception {
        var request = Request.builder()
                .id(1L).employeeId(1L).type(RequestType.LEAVE)
                .status(RequestStatus.PENDING)
                .targetDate(LocalDate.of(2026, 7, 15))
                .leaveType(LeaveType.FULL_DAY)
                .build();
        when(requestService.getMyRequests(1L, null)).thenReturn(List.of(request));

        mockMvc.perform(get("/api/requests")
                        .session(createSession(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requests[0].id").value(1))
                .andExpect(jsonPath("$.requests[0].type").value("LEAVE"));
    }
}
