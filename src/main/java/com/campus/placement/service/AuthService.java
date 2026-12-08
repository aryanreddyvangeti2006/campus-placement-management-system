package com.campus.placement.service;

import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.dto.LoginRequest;
import com.campus.placement.dto.StudentRegisterRequest;

public interface AuthService {

    AuthUserResponse registerStudent(StudentRegisterRequest request);

    AuthUserResponse login(LoginRequest request);
}
