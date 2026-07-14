package com.example.attendance.timerecord;

import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.timerecord.dto.ClockRequest;
import com.example.attendance.timerecord.dto.TimeRecordResponse;
import com.example.attendance.timerecord.dto.TodayAttendanceResponse;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AttendanceController.class)
@AutoConfigureMockMvc(addFilters = false)
class AttendanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AttendanceService attendanceService;

    private MockHttpSession createSession(Long userId) {
        var session = new MockHttpSession();
        session.setAttribute("userId", userId);
        return session;
    }

    @Test
    @DisplayName("POST /clock-in: 正常に201が返される")
    void clockIn_returns201() throws Exception {
        var response = new TimeRecordResponse(1L, LocalDate.now(), LocalDateTime.now(), null, "出勤");
        when(attendanceService.clockIn(eq(1L), any(ClockRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/attendance/clock-in")
                        .session(createSession(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ClockRequest("出勤"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /clock-out: 正常に200が返される")
    void clockOut_returns200() throws Exception {
        var response = new TimeRecordResponse(1L, LocalDate.now(),
                LocalDateTime.now().minusHours(8), LocalDateTime.now(), null);
        when(attendanceService.clockOut(eq(1L), any(ClockRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/attendance/clock-out")
                        .session(createSession(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ClockRequest(null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /clock-out: 未出勤で409が返される")
    void clockOut_notClockedIn_returns409() throws Exception {
        when(attendanceService.clockOut(eq(1L), any(ClockRequest.class)))
                .thenThrow(new BusinessException("NOT_CLOCKED_IN", "出勤打刻がありません"));

        mockMvc.perform(post("/api/attendance/clock-out")
                        .session(createSession(1L))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ClockRequest(null))))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /today: 本日の打刻一覧が取得できる")
    void getToday_returns200() throws Exception {
        var response = new TodayAttendanceResponse(List.of(), true, false);
        when(attendanceService.getToday(1L)).thenReturn(response);

        mockMvc.perform(get("/api/attendance/today")
                        .session(createSession(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canClockIn").value(true))
                .andExpect(jsonPath("$.canClockOut").value(false));
    }

    @Test
    @DisplayName("GET /history: 月別勤怠が取得できる")
    void getHistory_returns200() throws Exception {
        when(attendanceService.getMonthlyHistory(1L, "2026-07")).thenReturn(null);

        mockMvc.perform(get("/api/attendance/history")
                        .session(createSession(1L))
                        .param("yearMonth", "2026-07"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /history/export: CSVがダウンロードできる")
    void exportCsv_returns200() throws Exception {
        when(attendanceService.exportCsv(1L, "2026-07"))
                .thenReturn("日付,出勤,退勤\n".getBytes());

        mockMvc.perform(get("/api/attendance/history/export")
                        .session(createSession(1L))
                        .param("yearMonth", "2026-07"))
                .andExpect(status().isOk());
    }
}
