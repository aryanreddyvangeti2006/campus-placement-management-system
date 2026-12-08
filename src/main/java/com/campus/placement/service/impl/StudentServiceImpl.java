package com.campus.placement.service.impl;

import com.campus.placement.dto.StudentProfileResponse;
import com.campus.placement.dto.StudentProfileUpdateRequest;
import com.campus.placement.entity.Student;
import com.campus.placement.exception.ResourceNotFoundException;
import com.campus.placement.repository.StudentRepository;
import com.campus.placement.service.StudentService;
import com.campus.placement.service.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final DtoMapper dtoMapper;

    public StudentServiceImpl(StudentRepository studentRepository, DtoMapper dtoMapper) {
        this.studentRepository = studentRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentProfileResponse getProfileByUserId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user ID: " + userId));
        return dtoMapper.toStudentProfileResponse(student);
    }

    @Override
    @Transactional
    public StudentProfileResponse updateProfile(Long userId, StudentProfileUpdateRequest request) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user ID: " + userId));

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

        Student updated = studentRepository.save(student);
        return dtoMapper.toStudentProfileResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(dtoMapper::toStudentProfileResponse)
                .toList();
    }
}
