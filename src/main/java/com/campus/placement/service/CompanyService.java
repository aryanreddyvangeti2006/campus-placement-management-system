package com.campus.placement.service;

import com.campus.placement.dto.CompanyRequest;
import com.campus.placement.dto.CompanyResponse;
import java.util.List;

public interface CompanyService {

    List<CompanyResponse> getAllCompanies();

    CompanyResponse createCompany(CompanyRequest request);
}
