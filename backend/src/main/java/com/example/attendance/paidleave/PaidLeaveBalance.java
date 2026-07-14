package com.example.attendance.paidleave;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "paid_leave_balances",
       uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "fiscal_year"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaidLeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "fiscal_year", nullable = false)
    private int fiscalYear;

    @Column(name = "granted_days", nullable = false)
    @Builder.Default
    private int grantedDays = 20;

    @Column(name = "used_days", nullable = false)
    @Builder.Default
    private double usedDays = 0;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public double getRemainingDays() {
        return grantedDays - usedDays;
    }
}
