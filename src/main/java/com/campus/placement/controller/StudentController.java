package com.campus.placement.controller;

import com.campus.placement.config.SessionAuthHelper;
import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.dto.StudentProfileUpdateRequest;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final SessionAuthHelper sessionAuthHelper;

    public StudentController(StudentService studentService, SessionAuthHelper sessionAuthHelper) {
        this.studentService = studentService;
        this.sessionAuthHelper = sessionAuthHelper;
    }

    @GetMapping("/me")
    public ResponseEntity<StudentProfileResponse> getMyProfile(HttpServletRequest httpRequest) {
        AuthUserResponse user = sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.STUDENT);
        return ResponseEntity.ok(studentService.getProfileByUserId(user.getUserId()));
    }

    @PutMapping("/me")
    public ResponseEntity<StudentProfileResponse> updateMyProfile(
            @Valid @RequestBody StudentProfileUpdateRequest request,
            HttpServletRequest httpRequest) {
        AuthUserResponse user = sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.STUDENT);
        return ResponseEntity.ok(studentService.updateProfile(user.getUserId(), request));
    }

    @GetMapping
    public ResponseEntity<List<StudentProfileResponse>> getAllStudents(HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(studentService.getAllStudents());
    }
}
