package com.campus.placement.service.impl;

import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.dto.LoginRequest;
import com.campus.placement.dto.StudentRegisterRequest;
import com.campus.placement.entity.Officer;
import com.campus.placement.entity.Student;
import com.campus.placement.entity.User;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.exception.BadRequestException;
import com.campus.placement.exception.UnauthorizedException;
import com.campus.placement.repository.OfficerRepository;
import com.campus.placement.repository.StudentRepository;
import com.campus.placement.repository.UserRepository;
import com.campus.placement.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final OfficerRepository officerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository,
                           StudentRepository studentRepository,
                           OfficerRepository officerRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.officerRepository = officerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public AuthUserResponse registerStudent(StudentRegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedRoll = request.getRollNumber().trim().toUpperCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("An account with email " + normalizedEmail + " already exists");
        }
        if (studentRepository.existsByRollNumber(normalizedRoll)) {
            throw new BadRequestException("Roll number " + normalizedRoll + " is already registered");
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setIsActive(Boolean.TRUE);
        User savedUser = userRepository.save(user);

        Student student = new Student();
        student.setUser(savedUser);
        student.setRollNumber(normalizedRoll);
        student.setFullName(request.getFullName().trim());
        student.setDepartment(request.getDepartment().trim());
        student.setGraduationYear(request.getGraduationYear());
        student.setTenthPercentage(request.getTenthPercentage());
        student.setTwelfthPercentage(request.getTwelfthPercentage());
        student.setUgCgpa(request.getUgCgpa());
        student.setUgPercentage(request.getUgPercentage());
        student.setActiveBacklogs(request.getActiveBacklogs());
        student.setSkills(request.getSkills());
        student.setPhone(request.getPhone());
        Student savedStudent = studentRepository.save(student);

        return new AuthUserResponse(
                savedUser.getId(),
                savedStudent.getId(),
                savedUser.getEmail(),
                savedStudent.getFullName(),
                savedUser.getRole()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthUserResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new UnauthorizedException("Account is deactivated. Contact the placement cell.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        if (user.getRole() == Role.STUDENT) {
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new UnauthorizedException("Student profile not found"));
            return new AuthUserResponse(user.getId(), student.getId(), user.getEmail(),
                    student.getFullName(), user.getRole());
        } else {
            Officer officer = officerRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new UnauthorizedException("Officer profile not found"));
            return new AuthUserResponse(user.getId(), officer.getId(), user.getEmail(),
                    officer.getFullName(), user.getRole());
        }
    }
}
