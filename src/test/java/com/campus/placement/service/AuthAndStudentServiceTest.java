package com.campus.placement.service;

import com.campus.placement.dto.AuthUserResponse;
import com.campus.placement.dto.LoginRequest;
import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.dto.StudentRegisterRequest;
import com.campus.placement.entity.Student;
import com.campus.placement.entity.User;
import com.campus.placement.entity.enums.Role;
import com.campus.placement.exception.BadRequestException;
import com.campus.placement.exception.ResourceNotFoundException;
import com.campus.placement.exception.UnauthorizedException;
import com.campus.placement.repository.OfficerRepository;
import com.campus.placement.repository.StudentRepository;
import com.campus.placement.repository.UserRepository;
import com.campus.placement.service.impl.AuthServiceImpl;
import com.campus.placement.service.impl.StudentServiceImpl;
import com.campus.placement.service.mapper.DtoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthAndStudentServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private OfficerRepository officerRepository;

    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;
    private StudentServiceImpl studentService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        authService = new AuthServiceImpl(userRepository, studentRepository, officerRepository, passwordEncoder);
        studentService = new StudentServiceImpl(studentRepository, new DtoMapper());
    }

    @Test
    void registerStudent_shouldHashPasswordAndSaveStudent() {
        StudentRegisterRequest req = new StudentRegisterRequest();
        req.setEmail("new.student@campus.edu");
        req.setPassword("Secret@123");
        req.setRollNumber("21cs099");
        req.setFullName("New Student");
        req.setDepartment("CSE");
        req.setGraduationYear(2027);
        req.setTenthPercentage(new BigDecimal("85.00"));
        req.setTwelfthPercentage(new BigDecimal("82.00"));
        req.setUgCgpa(new BigDecimal("8.20"));
        req.setUgPercentage(new BigDecimal("77.00"));
        req.setActiveBacklogs(0);

        when(userRepository.existsByEmail("new.student@campus.edu")).thenReturn(false);
        when(studentRepository.existsByRollNumber("21CS099")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(50L);
            assertNotEquals("Secret@123", u.getPasswordHash());
            assertTrue(passwordEncoder.matches("Secret@123", u.getPasswordHash()));
            return u;
        });
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(60L);
            return s;
        });

        AuthUserResponse res = authService.registerStudent(req);

        assertEquals(Role.STUDENT, res.getRole());
        assertEquals(60L, res.getProfileId());
    }

    @Test
    void registerStudent_shouldRejectDuplicateEmail() {
        StudentRegisterRequest req = new StudentRegisterRequest();
        req.setEmail("dup@campus.edu");
        req.setRollNumber("21CS099");
        when(userRepository.existsByEmail("dup@campus.edu")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.registerStudent(req));
    }

    @Test
    void login_shouldSucceedWithValidBCryptPassword() {
        User user = new User();
        user.setId(3L);
        user.setEmail("aarav@campus.edu");
        user.setPasswordHash(passwordEncoder.encode("Password@123"));
        user.setRole(Role.STUDENT);
        user.setIsActive(true);

        Student student = new Student();
        student.setId(1L);
        student.setFullName("Aarav Sharma");
        student.setUser(user);

        LoginRequest req = new LoginRequest();
        req.setEmail("aarav@campus.edu");
        req.setPassword("Password@123");

        when(userRepository.findByEmail("aarav@campus.edu")).thenReturn(Optional.of(user));
        when(studentRepository.findByUserId(3L)).thenReturn(Optional.of(student));

        AuthUserResponse res = authService.login(req);

        assertEquals("Aarav Sharma", res.getFullName());
        assertEquals(Role.STUDENT, res.getRole());
    }

    @Test
    void login_shouldThrowUnauthorized_whenPasswordDoesNotMatch() {
        User user = new User();
        user.setId(3L);
        user.setEmail("aarav@campus.edu");
        user.setPasswordHash(passwordEncoder.encode("Password@123"));
        user.setRole(Role.STUDENT);
        user.setIsActive(true);

        LoginRequest req = new LoginRequest();
        req.setEmail("aarav@campus.edu");
        req.setPassword("WrongPass");

        when(userRepository.findByEmail("aarav@campus.edu")).thenReturn(Optional.of(user));

        assertThrows(UnauthorizedException.class, () -> authService.login(req));
    }

    @Test
    void getProfileByUserId_shouldThrowResourceNotFound_whenMissing() {
        when(studentRepository.findByUserId(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> studentService.getProfileByUserId(999L));
    }

    @Test
    void getProfileByUserId_shouldReturnDto_whenFound() {
        User u = new User();
        u.setId(3L);
        u.setEmail("aarav@campus.edu");
        Student s = new Student();
        s.setId(1L);
        s.setUser(u);
        s.setRollNumber("21CS001");
        s.setFullName("Aarav Sharma");
        s.setDepartment("CSE");

        when(studentRepository.findByUserId(3L)).thenReturn(Optional.of(s));

        StudentProfileResponse res = studentService.getProfileByUserId(3L);
        assertEquals("21CS001", res.getRollNumber());
    }
}
