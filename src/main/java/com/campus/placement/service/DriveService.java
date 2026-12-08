package com.campus.placement.service;

import com.campus.placement.dto.DriveRequest;
import com.campus.placement.dto.DriveResponse;
import com.campus.placement.dto.StudentProfileResponse;
import java.util.List;

public interface DriveService {

    DriveResponse createDrive(Long officerUserId, DriveRequest request);

    DriveResponse updateDrive(Long driveId, DriveRequest request);

    DriveResponse closeDrive(Long driveId);

    List<DriveResponse> getAllDrivesForOfficer();

    List<DriveResponse> getDrivesForStudent(Long studentUserId, boolean eligibleOnly);

    DriveResponse getDriveById(Long driveId);

    List<StudentProfileResponse> getEligibleStudentsForDrive(Long driveId);
}
