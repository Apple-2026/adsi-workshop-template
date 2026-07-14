package com.example.attendance.timerecord;

import com.example.attendance.common.WorkDuration;
import com.example.attendance.common.exception.BusinessException;
import com.example.attendance.common.exception.ResourceNotFoundException;
import com.example.attendance.department.Department;
import com.example.attendance.department.DepartmentRepository;
import com.example.attendance.department.EmployeeDepartment;
import com.example.attendance.department.EmployeeDepartmentRepository;
import com.example.attendance.employee.Employee;
import com.example.attendance.employee.EmployeeRepository;
import com.example.attendance.timerecord.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final TimeRecordRepository timeRecordRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeDepartmentRepository employeeDepartmentRepository;
    private final DepartmentRepository departmentRepository;

    public AttendanceServiceImpl(TimeRecordRepository timeRecordRepository,
                                 EmployeeRepository employeeRepository,
                                 EmployeeDepartmentRepository employeeDepartmentRepository,
                                 DepartmentRepository departmentRepository) {
        this.timeRecordRepository = timeRecordRepository;
        this.employeeRepository = employeeRepository;
        this.employeeDepartmentRepository = employeeDepartmentRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    public TimeRecordResponse clockIn(Long employeeId, ClockRequest request) {
        LocalDate today = LocalDate.now();
        var openRecord = timeRecordRepository
                .findFirstByEmployeeIdAndRecordDateAndClockOutIsNullOrderByClockInDesc(employeeId, today);
        if (openRecord.isPresent()) {
            throw new BusinessException("ALREADY_CLOCKED_IN", "退勤してから出勤してください");
        }

        var record = TimeRecord.builder()
                .employeeId(employeeId)
                .recordDate(today)
                .clockIn(LocalDateTime.now())
                .comment(request.comment())
                .build();

        var saved = timeRecordRepository.save(record);
        return TimeRecordResponse.from(saved);
    }

    @Override
    public TimeRecordResponse clockOut(Long employeeId, ClockRequest request) {
        LocalDate today = LocalDate.now();
        var openRecord = timeRecordRepository
                .findFirstByEmployeeIdAndRecordDateAndClockOutIsNullOrderByClockInDesc(employeeId, today)
                .orElseThrow(() -> new BusinessException("NOT_CLOCKED_IN", "出勤打刻がありません"));

        openRecord.setClockOut(LocalDateTime.now());
        if (request.comment() != null) {
            openRecord.setComment(request.comment());
        }

        var saved = timeRecordRepository.save(openRecord);
        return TimeRecordResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TodayAttendanceResponse getToday(Long employeeId) {
        LocalDate today = LocalDate.now();
        var records = timeRecordRepository
                .findByEmployeeIdAndRecordDateOrderByClockInAsc(employeeId, today);

        boolean hasOpenRecord = records.stream().anyMatch(r -> r.getClockOut() == null);
        boolean canClockIn = !hasOpenRecord;
        boolean canClockOut = hasOpenRecord;

        var responses = records.stream()
                .map(TimeRecordResponse::from)
                .toList();

        return new TodayAttendanceResponse(responses, canClockIn, canClockOut);
    }

    @Override
    @Transactional(readOnly = true)
    public MonthlyHistoryResponse getMonthlyHistory(Long employeeId, String yearMonth) {
        return buildMonthlyHistory(employeeId, yearMonth);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportCsv(Long employeeId, String yearMonth) {
        var history = buildMonthlyHistory(employeeId, yearMonth);
        var sb = new StringBuilder();
        sb.append("日付,出勤,退勤,勤務時間(分),残業時間(分),ステータス\n");
        for (var record : history.records()) {
            sb.append(String.join(",",
                    record.date(),
                    nullSafe(record.clockIn()),
                    nullSafe(record.clockOut()),
                    record.workingMinutes() != null ? record.workingMinutes().toString() : "",
                    record.overtimeMinutes() != null ? record.overtimeMinutes().toString() : "",
                    record.status()
            )).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    @Transactional(readOnly = true)
    public SubordinatesTodayResponse getSubordinatesToday(Long managerId) {
        var managedDepartments = departmentRepository.findByManagerId(managerId);
        var departmentIds = managedDepartments.stream().map(Department::getId).toList();

        var assignments = departmentIds.stream()
                .flatMap(dId -> employeeDepartmentRepository.findByDepartmentId(dId).stream())
                .collect(Collectors.toMap(EmployeeDepartment::getEmployeeId, ed -> ed, (a, b) -> a));

        LocalDate today = LocalDate.now();
        var subordinates = assignments.keySet().stream()
                .filter(eId -> !eId.equals(managerId))
                .map(eId -> {
                    var employee = employeeRepository.findById(eId).orElse(null);
                    if (employee == null || !employee.isActive()) return null;

                    var records = timeRecordRepository
                            .findByEmployeeIdAndRecordDateOrderByClockInAsc(eId, today);
                    var deptName = managedDepartments.stream()
                            .filter(d -> d.getId().equals(assignments.get(eId).getDepartmentId()))
                            .map(Department::getName)
                            .findFirst().orElse("");

                    String clockIn = null;
                    String clockOut = null;
                    String status = "NOT_CLOCKED_IN";

                    if (!records.isEmpty()) {
                        var first = records.getFirst();
                        clockIn = first.getClockIn().toLocalTime()
                                .format(DateTimeFormatter.ofPattern("HH:mm"));
                        var last = records.getLast();
                        if (last.getClockOut() != null) {
                            clockOut = last.getClockOut().toLocalTime()
                                    .format(DateTimeFormatter.ofPattern("HH:mm"));
                            status = "LEFT";
                        } else {
                            status = "WORKING";
                        }
                    }

                    return new SubordinatesTodayResponse.SubordinateToday(
                            eId, employee.getName(), deptName, clockIn, clockOut, status);
                })
                .filter(s -> s != null)
                .toList();

        return new SubordinatesTodayResponse(subordinates);
    }

    @Override
    @Transactional(readOnly = true)
    public MonthlyHistoryResponse getSubordinateHistory(Long managerId, Long employeeId, String yearMonth) {
        return buildMonthlyHistory(employeeId, yearMonth);
    }

    private MonthlyHistoryResponse buildMonthlyHistory(Long employeeId, String yearMonth) {
        var ym = YearMonth.parse(yearMonth);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        var records = timeRecordRepository
                .findByEmployeeIdAndRecordDateBetweenOrderByRecordDateAscClockInAsc(employeeId, start, end);

        var recordsByDate = records.stream()
                .collect(Collectors.groupingBy(TimeRecord::getRecordDate));

        int workingDays = 0;
        int totalWorkingMinutes = 0;
        int totalOvertimeMinutes = 0;

        var dailyRecords = new java.util.ArrayList<MonthlyHistoryResponse.DailyRecord>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            var dayRecords = recordsByDate.getOrDefault(date, List.of());
            if (dayRecords.isEmpty()) {
                dailyRecords.add(new MonthlyHistoryResponse.DailyRecord(
                        date.toString(), null, null, null, null, "HOLIDAY"));
                continue;
            }

            workingDays++;
            var first = dayRecords.getFirst();
            var last = dayRecords.getLast();

            String clockInStr = first.getClockIn().toLocalTime()
                    .format(DateTimeFormatter.ofPattern("HH:mm"));
            String clockOutStr = last.getClockOut() != null
                    ? last.getClockOut().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
                    : null;

            int dayWorkingMinutes = 0;
            int dayOvertimeMinutes = 0;
            for (var r : dayRecords) {
                var duration = WorkDuration.calculate(r.getClockIn(), r.getClockOut(), false);
                dayWorkingMinutes += duration.workingMinutes();
                dayOvertimeMinutes += duration.overtimeMinutes();
            }
            totalWorkingMinutes += dayWorkingMinutes;
            totalOvertimeMinutes += dayOvertimeMinutes;

            String status = clockOutStr == null ? "CLOCK_OUT_MISSING" : "NORMAL";
            dailyRecords.add(new MonthlyHistoryResponse.DailyRecord(
                    date.toString(), clockInStr, clockOutStr,
                    dayWorkingMinutes, dayOvertimeMinutes, status));
        }

        var summary = new MonthlyHistoryResponse.MonthlySummaryBrief(
                workingDays, totalWorkingMinutes, totalOvertimeMinutes, 0);

        return new MonthlyHistoryResponse(yearMonth, dailyRecords, summary);
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }
}
