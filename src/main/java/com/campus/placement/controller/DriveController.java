package com.campus.placement.controller;

import com.campus.placement.config.SessionAuthHelper;
import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.dto.DriveRequest;
import com.campus.placement.dto.DriveResponse;
import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.service.DriveService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drives")
public class DriveController {

    private final DriveService driveService;
    private final SessionAuthHelper sessionAuthHelper;

    public DriveController(DriveService driveService, SessionAuthHelper sessionAuthHelper) {
        this.driveService = driveService;
        this.sessionAuthHelper = sessionAuthHelper;
    }

    @GetMapping
    public ResponseEntity<List<DriveResponse>> listDrives(
            @RequestParam(name = "eligibleOnly", defaultValue = "false") boolean eligibleOnly,
            HttpServletRequest httpRequest) {
        AuthUserResponse user = sessionAuthHelper.requireAuthenticatedUser(httpRequest.getSession(false));
        if (user.getRole() == Role.STUDENT) {
            return ResponseEntity.ok(driveService.getDrivesForStudent(user.getUserId(), eligibleOnly));
        }
        return ResponseEntity.ok(driveService.getAllDrivesForOfficer());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DriveResponse> getDriveById(@PathVariable Long id, HttpServletRequest httpRequest) {
        sessionAuthHelper.requireAuthenticatedUser(httpRequest.getSession(false));
        return ResponseEntity.ok(driveService.getDriveById(id));
    }

    @PostMapping
    public ResponseEntity<DriveResponse> createDrive(@Valid @RequestBody DriveRequest request,
                                                     HttpServletRequest httpRequest) {
        AuthUserResponse officer = sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(driveService.createDrive(officer.getUserId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DriveResponse> updateDrive(@PathVariable Long id,
                                                     @Valid @RequestBody DriveRequest request,
                                                     HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(driveService.updateDrive(id, request));
    }

    @PatchMapping("/{id}/close")
    public ResponseEntity<DriveResponse> closeDrive(@PathVariable Long id, HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(driveService.closeDrive(id));
    }

    @GetMapping("/{id}/eligible-students")
    public ResponseEntity<List<StudentProfileResponse>> getEligibleStudents(@PathVariable Long id,
                                                                            HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.ok(driveService.getEligibleStudentsForDrive(id));
    }
}
