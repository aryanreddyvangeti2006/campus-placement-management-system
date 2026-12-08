package com.campus.placement.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class StudentRegisterRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    private String password;

    @NotBlank(message = "Roll number is required")
    @Size(max = 30, message = "Roll number cannot exceed 30 characters")
    private String rollNumber;

    @NotBlank(message = "Full name is required")
    @Size(max = 120)
    private String fullName;

    @NotBlank(message = "Department is required")
    @Size(max = 80)
    private String department;

    @NotNull(message = "Graduation year is required")
    @Min(value = 2020, message = "Graduation year must be 2020 or later")
    @Max(value = 2035, message = "Graduation year must be 2035 or earlier")
    private Integer graduationYear;

    @NotNull(message = "10th percentage is required")
    @DecimalMin(value = "0.00", message = "10th % must be at least 0")
    @DecimalMax(value = "100.00", message = "10th % cannot exceed 100")
    private BigDecimal tenthPercentage;

    @NotNull(message = "12th percentage is required")
    @DecimalMin(value = "0.00", message = "12th % must be at least 0")
    @DecimalMax(value = "100.00", message = "12th % cannot exceed 100")
    private BigDecimal twelfthPercentage;

    @NotNull(message = "UG CGPA is required")
    @DecimalMin(value = "0.00", message = "CGPA must be at least 0")
    @DecimalMax(value = "10.00", message = "CGPA cannot exceed 10")
    private BigDecimal ugCgpa;

    @NotNull(message = "UG percentage is required")
    @DecimalMin(value = "0.00", message = "UG % must be at least 0")
    @DecimalMax(value = "100.00", message = "UG % cannot exceed 100")
    private BigDecimal ugPercentage;

    @NotNull(message = "Active backlogs count is required")
    @Min(value = 0, message = "Active backlogs cannot be negative")
    private Integer activeBacklogs;

    @Size(max = 500)
    private String skills;

    @Size(max = 20)
    private String phone;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public BigDecimal getTenthPercentage() {
        return tenthPercentage;
    }

    public void setTenthPercentage(BigDecimal tenthPercentage) {
        this.tenthPercentage = tenthPercentage;
    }

    public BigDecimal getTwelfthPercentage() {
        return twelfthPercentage;
    }

    public void setTwelfthPercentage(BigDecimal twelfthPercentage) {
        this.twelfthPercentage = twelfthPercentage;
    }

    public BigDecimal getUgCgpa() {
        return ugCgpa;
    }

    public void setUgCgpa(BigDecimal ugCgpa) {
        this.ugCgpa = ugCgpa;
    }

    public BigDecimal getUgPercentage() {
        return ugPercentage;
    }

    public void setUgPercentage(BigDecimal ugPercentage) {
        this.ugPercentage = ugPercentage;
    }

    public Integer getActiveBacklogs() {
        return activeBacklogs;
    }

    public void setActiveBacklogs(Integer activeBacklogs) {
        this.activeBacklogs = activeBacklogs;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
