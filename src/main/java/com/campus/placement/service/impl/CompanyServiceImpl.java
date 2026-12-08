package com.campus.placement.service.impl;

import com.campus.placement.dto.CompanyRequest;
import com.campus.placement.dto.CompanyResponse;
import com.campus.placement.entity.Company;
import com.campus.placement.exception.BadRequestException;
import com.campus.placement.repository.CompanyRepository;
import com.campus.placement.service.CompanyService;
import com.campus.placement.service.mapper.DtoMapper;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final DtoMapper dtoMapper;

    public CompanyServiceImpl(CompanyRepository companyRepository, DtoMapper dtoMapper) {
        this.companyRepository = companyRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies() {
        return companyRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(dtoMapper::toCompanyResponse)
                .toList();
    }

    @Override
    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        if (companyRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new BadRequestException("Company '" + request.getName().trim() + "' already exists");
        }

        Company company = new Company();
        company.setName(request.getName().trim());
        company.setIndustry(request.getIndustry().trim());
        company.setWebsite(request.getWebsite());
        company.setLocation(request.getLocation().trim());
        company.setDescription(request.getDescription());

        Company saved = companyRepository.save(company);
        return dtoMapper.toCompanyResponse(saved);
    }
}
