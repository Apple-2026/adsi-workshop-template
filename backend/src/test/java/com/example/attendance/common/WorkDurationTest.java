package com.example.attendance.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class WorkDurationTest {

    @Test
    @DisplayName("通常勤務 9:00-18:00 -> 実働480分, 残業0分")
    void calculate_normalWork_returns480min() {
        var clockIn = LocalDateTime.of(2026, 7, 14, 9, 0);
        var clockOut = LocalDateTime.of(2026, 7, 14, 18, 0);

        var duration = WorkDuration.calculate(clockIn, clockOut, false);

        assertThat(duration.workingMinutes()).isEqualTo(480);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
        assertThat(duration.lateNightMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("残業あり 9:00-20:00 -> 実働600分, 残業120分")
    void calculate_overtime_returns600minWith120overtime() {
        var clockIn = LocalDateTime.of(2026, 7, 14, 9, 0);
        var clockOut = LocalDateTime.of(2026, 7, 14, 20, 0);

        var duration = WorkDuration.calculate(clockIn, clockOut, false);

        assertThat(duration.workingMinutes()).isEqualTo(600);
        assertThat(duration.overtimeMinutes()).isEqualTo(120);
        assertThat(duration.lateNightMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("深夜残業 9:00-23:00 -> 深夜残業60分")
    void calculate_lateNight_returns60lateNightMinutes() {
        var clockIn = LocalDateTime.of(2026, 7, 14, 9, 0);
        var clockOut = LocalDateTime.of(2026, 7, 14, 23, 0);

        var duration = WorkDuration.calculate(clockIn, clockOut, false);

        assertThat(duration.workingMinutes()).isEqualTo(780);
        assertThat(duration.overtimeMinutes()).isEqualTo(300);
        assertThat(duration.lateNightMinutes()).isEqualTo(60);
    }

    @Test
    @DisplayName("午前半休 13:00-18:00 -> 300分, 休憩控除なし")
    void calculate_amHalfLeave_returns300minNoBreak() {
        var clockIn = LocalDateTime.of(2026, 7, 14, 13, 0);
        var clockOut = LocalDateTime.of(2026, 7, 14, 18, 0);

        var duration = WorkDuration.calculate(clockIn, clockOut, true);

        assertThat(duration.workingMinutes()).isEqualTo(300);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
        assertThat(duration.lateNightMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("午後半休 9:00-12:00 -> 180分, 休憩控除なし")
    void calculate_pmHalfLeave_returns180minNoBreak() {
        var clockIn = LocalDateTime.of(2026, 7, 14, 9, 0);
        var clockOut = LocalDateTime.of(2026, 7, 14, 12, 0);

        var duration = WorkDuration.calculate(clockIn, clockOut, true);

        assertThat(duration.workingMinutes()).isEqualTo(180);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
        assertThat(duration.lateNightMinutes()).isEqualTo(0);
    }

    @Test
    @DisplayName("退勤未打刻(null)の場合は全て0を返す")
    void calculate_nullClockOut_returnsZero() {
        var clockIn = LocalDateTime.of(2026, 7, 14, 9, 0);

        var duration = WorkDuration.calculate(clockIn, null, false);

        assertThat(duration.workingMinutes()).isEqualTo(0);
        assertThat(duration.overtimeMinutes()).isEqualTo(0);
        assertThat(duration.lateNightMinutes()).isEqualTo(0);
    }
}
