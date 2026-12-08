package com.campus.placement.service;

import com.campus.placement.dto.ApplicationResponse;
import com.campus.placement.dto.UpdateRoundRequest;
import com.campus.placement.entity.enums.ApplicationRound;
import java.util.List;

public interface ApplicationService {

    ApplicationResponse applyToDrive(Long studentUserId, Long driveId);

    List<ApplicationResponse> getMyApplications(Long studentUserId);

    List<ApplicationResponse> getApplicantsForDrive(Long driveId, ApplicationRound roundFilter);

    ApplicationResponse updateApplicationRound(Long officerUserId, Long applicationId, UpdateRoundRequest request);
}
