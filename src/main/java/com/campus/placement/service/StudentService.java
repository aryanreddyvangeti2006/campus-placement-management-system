package com.campus.placement.service;

import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.dto.StudentProfileUpdateRequest;
import java.util.List;

public interface StudentService {

    StudentProfileResponse getProfileByUserId(Long userId);

    StudentProfileResponse updateProfile(Long userId, StudentProfileUpdateRequest request);

    List<StudentProfileResponse> getAllStudents();
}
