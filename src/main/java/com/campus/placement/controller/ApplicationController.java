package com.campus.placement.controller;

import com.campus.placement.config.SessionAuthHelper;
import com.campus.placement.dto.ApplicationResponse;
import com.campus.placement.dto.ApplyDriveRequest;
import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.dto.UpdateRoundRequest;
import com.campus.placement.entity.enums.ApplicationRound;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.service.ApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final SessionAuthHelper sessionAuthHelper;

    public ApplicationController(ApplicationService applicationService, SessionAuthHelper sessionAuthHelper) {
        this.applicationService = applicationService;
        this.sessionAuthHelper = sessionAuthHelper;
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> applyToDrive(@Valid @RequestBody ApplyDriveRequest request,
                                                            HttpServletRequest httpRequest) {
        AuthUserResponse student = sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.STUDENT);
        ApplicationResponse response = applicationService.applyToDrive(student.getUserId(), request.getDriveId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(HttpServletRequest httpRequest) {
        AuthUserResponse student = sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.STUDENT);
        return ResponseEntity.ok(applicationService.getMyApplications(student.getUserId()));
    }

    @GetMapping("/drive/{driveId}")
    public ResponseEntity<List<ApplicationResponse>> getApplicantsForDrive(
            @PathVariable Long driveId,
            @RequestParam(name = "round", required = false) ApplicationRound round,
            HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(applicationService.getApplicantsForDrive(driveId, round));
    }

    @PatchMapping("/{id}/round")
    public ResponseEntity<ApplicationResponse> updateRound(@PathVariable Long id,
                                                           @Valid @RequestBody UpdateRoundRequest request,
                                                           HttpServletRequest httpRequest) {
        AuthUserResponse officer = sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(applicationService.updateApplicationRound(officer.getUserId(), id, request));
    }
}
