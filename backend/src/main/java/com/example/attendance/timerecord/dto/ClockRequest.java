package com.example.attendance.timerecord.dto;

import jakarta.validation.constraints.Size;

public record ClockRequest(
        @Size(max = 500) String comment
) {}
