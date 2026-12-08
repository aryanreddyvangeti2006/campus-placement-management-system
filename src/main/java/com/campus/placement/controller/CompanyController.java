package com.campus.placement.controller;

import com.campus.placement.config.SessionAuthHelper;
import com.campus.placement.dto.CompanyRequest;
import com.campus.placement.dto.CompanyResponse;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.service.CompanyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;
    private final SessionAuthHelper sessionAuthHelper;

    public CompanyController(CompanyService companyService, SessionAuthHelper sessionAuthHelper) {
        this.companyService = companyService;
        this.sessionAuthHelper = sessionAuthHelper;
    }

    @GetMapping
    public ResponseEntity<List<CompanyResponse>> getAllCompanies(HttpServletRequest httpRequest) {
        sessionAuthHelper.requireAuthenticatedUser(httpRequest.getSession(false));
        return ResponseEntity.ok(companyService.getAllCompanies());
    }

    @PostMapping
    public ResponseEntity<CompanyResponse> createCompany(@Valid @RequestBody CompanyRequest request,
                                                         HttpServletRequest httpRequest) {
        sessionAuthHelper.requireRole(httpRequest.getSession(false), Role.PLACEMENT_OFFICER);
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(request));
    }
}
