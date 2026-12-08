package com.campus.placement.dto;

import java.math.BigDecimal;

public class StudentProfileResponse {

    private Long id;
    private Long userId;
    private String email;
    private String rollNumber;
    private String fullName;
    private String department;
    private Integer graduationYear;
    private BigDecimal tenthPercentage;
    private BigDecimal twelfthPercentage;
    private BigDecimal ugCgpa;
    private BigDecimal ugPercentage;
    private Integer activeBacklogs;
    private String skills;
    private String phone;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
