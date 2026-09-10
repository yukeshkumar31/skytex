package com.skytex.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ShiftReportResponse {

    private LocalDate from;
    private LocalDate to;
    private int shiftCount;
    private BigDecimal totalHours = BigDecimal.ZERO;
    private int employeesWithShifts;
    private List<EmployeeRow> byEmployee = new ArrayList<>();

    public LocalDate getFrom() {
        return from;
    }

    public void setFrom(LocalDate from) {
        this.from = from;
    }

    public LocalDate getTo() {
        return to;
    }

    public void setTo(LocalDate to) {
        this.to = to;
    }

    public int getShiftCount() {
        return shiftCount;
    }

    public void setShiftCount(int shiftCount) {
        this.shiftCount = shiftCount;
    }

    public BigDecimal getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(BigDecimal totalHours) {
        this.totalHours = totalHours;
    }

    public int getEmployeesWithShifts() {
        return employeesWithShifts;
    }

    public void setEmployeesWithShifts(int employeesWithShifts) {
        this.employeesWithShifts = employeesWithShifts;
    }

    public List<EmployeeRow> getByEmployee() {
        return byEmployee;
    }

    public void setByEmployee(List<EmployeeRow> byEmployee) {
        this.byEmployee = byEmployee;
    }

    public static class EmployeeRow {
        private Long employeeId;
        private String employeeCode;
        private String employeeName;
        private String role;
        private int shiftCount;
        private BigDecimal hoursWorked = BigDecimal.ZERO;
        private List<String> looms = new ArrayList<>();

        public Long getEmployeeId() {
            return employeeId;
        }

        public void setEmployeeId(Long employeeId) {
            this.employeeId = employeeId;
        }

        public String getEmployeeCode() {
            return employeeCode;
        }

        public void setEmployeeCode(String employeeCode) {
            this.employeeCode = employeeCode;
        }

        public String getEmployeeName() {
            return employeeName;
        }

        public void setEmployeeName(String employeeName) {
            this.employeeName = employeeName;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public int getShiftCount() {
            return shiftCount;
        }

        public void setShiftCount(int shiftCount) {
            this.shiftCount = shiftCount;
        }

        public BigDecimal getHoursWorked() {
            return hoursWorked;
        }

        public void setHoursWorked(BigDecimal hoursWorked) {
            this.hoursWorked = hoursWorked;
        }

        public List<String> getLooms() {
            return looms;
        }

        public void setLooms(List<String> looms) {
            this.looms = looms;
        }
    }
}
