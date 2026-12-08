package com.campus.placement.dto;

import com.campus.placement.entity.enums.ApplicationRound;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ApplicationResponse {

    private Long id;
    private Long studentId;
    private String studentRollNumber;
    private String studentName;
    private String studentEmail;
    private String studentDepartment;
    private BigDecimal studentUgPercentage;
    private Integer studentActiveBacklogs;
    private String studentSkills;

    private Long driveId;
    private String companyName;
    private String jobRole;
    private BigDecimal packageLpa;

    private ApplicationRound currentRound;
    private List<ApplicationRound> allowedNextRounds;
    private String remarks;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
    private List<StatusHistoryResponse> history;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    public String getStudentDepartment() {
        return studentDepartment;
    }

    public void setStudentDepartment(String studentDepartment) {
        this.studentDepartment = studentDepartment;
    }

    public BigDecimal getStudentUgPercentage() {
        return studentUgPercentage;
    }

    public void setStudentUgPercentage(BigDecimal studentUgPercentage) {
        this.studentUgPercentage = studentUgPercentage;
    }

    public Integer getStudentActiveBacklogs() {
        return studentActiveBacklogs;
    }

    public void setStudentActiveBacklogs(Integer studentActiveBacklogs) {
        this.studentActiveBacklogs = studentActiveBacklogs;
    }

    public String getStudentSkills() {
        return studentSkills;
    }

    public void setStudentSkills(String studentSkills) {
        this.studentSkills = studentSkills;
    }

    public Long getDriveId() {
        return driveId;
    }

    public void setDriveId(Long driveId) {
        this.driveId = driveId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public BigDecimal getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(BigDecimal packageLpa) {
        this.packageLpa = packageLpa;
    }

    public ApplicationRound getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(ApplicationRound currentRound) {
        this.currentRound = currentRound;
    }

    public List<ApplicationRound> getAllowedNextRounds() {
        return allowedNextRounds;
    }

    public void setAllowedNextRounds(List<ApplicationRound> allowedNextRounds) {
        this.allowedNextRounds = allowedNextRounds;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<StatusHistoryResponse> getHistory() {
        return history;
    }

    public void setHistory(List<StatusHistoryResponse> history) {
        this.history = history;
    }
}
