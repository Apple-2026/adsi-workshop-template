package com.example.attendance.paidleave;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaidLeaveController.class)
@AutoConfigureMockMvc(addFilters = false)
class PaidLeaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaidLeaveService paidLeaveService;

    private MockHttpSession createSession(Long userId) {
        var session = new MockHttpSession();
        session.setAttribute("userId", userId);
        return session;
    }

    @Test
    @DisplayName("GET /api/paid-leave/balance: 残日数が取得できる")
    void getBalance_returns200() throws Exception {
        var balance = PaidLeaveBalance.builder()
                .employeeId(1L).fiscalYear(2026)
                .grantedDays(20).usedDays(3.5)
                .build();
        when(paidLeaveService.getBalance(eq(1L), anyInt())).thenReturn(balance);

        mockMvc.perform(get("/api/paid-leave/balance")
                        .session(createSession(1L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fiscalYear").value(2026))
                .andExpect(jsonPath("$.grantedDays").value(20))
                .andExpect(jsonPath("$.usedDays").value(3.5))
                .andExpect(jsonPath("$.remainingDays").value(16.5));
    }
}
