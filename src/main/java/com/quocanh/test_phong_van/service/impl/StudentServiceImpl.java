package com.quocanh.test_phong_van.service.impl;

import com.quocanh.test_phong_van.constant.Constants;
import com.quocanh.test_phong_van.dto.request.CreateStudentRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentInfoRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentPasswordRequest;
import com.quocanh.test_phong_van.dto.response.PagedResponse;
import com.quocanh.test_phong_van.dto.response.StudentResponse;
import com.quocanh.test_phong_van.entity.Student;
import com.quocanh.test_phong_van.exception.DuplicateResourceException;
import com.quocanh.test_phong_van.exception.InvalidPasswordException;
import com.quocanh.test_phong_van.exception.ResourceNotFoundException;
import com.quocanh.test_phong_van.repository.StudentRepository;
import com.quocanh.test_phong_van.service.interfaces.StudentService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentServiceImpl(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public StudentResponse create(CreateStudentRequest request) {
        if (studentRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException(
                    String.format(Constants.ERR_USERNAME_EXISTS, request.getUsername()));
        }
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    String.format(Constants.ERR_EMAIL_EXISTS, request.getEmail()));
        }

        Student student = Student.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .build();

        return toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getAll(String search, Pageable pageable) {
        Page<Student> page = studentRepository.findBySearch(search, pageable);
        return PagedResponse.<StudentResponse>builder()
                .content(page.getContent().stream().map(this::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Override
    public StudentResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public StudentResponse updateInfo(Long id, UpdateStudentInfoRequest request) {
        Student student = findOrThrow(id);

        if (request.getEmail() != null) {
            if (studentRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                throw new DuplicateResourceException(
                        String.format(Constants.ERR_EMAIL_IN_USE, request.getEmail()));
            }
            student.setEmail(request.getEmail());
        }
        if (request.getFullName() != null) {
            student.setFullName(request.getFullName());
        }
        if (request.getPhoneNumber() != null) {
            student.setPhoneNumber(request.getPhoneNumber());
        }

        return toResponse(studentRepository.save(student));
    }

    @Override
    public void updatePassword(Long id, UpdateStudentPasswordRequest request) {
        Student student = findOrThrow(id);

        if (!passwordEncoder.matches(request.getOldPassword(), student.getPassword())) {
            throw new InvalidPasswordException(Constants.ERR_INVALID_PASSWORD);
        }

        student.setPassword(passwordEncoder.encode(request.getNewPassword()));
        studentRepository.save(student);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException(String.format(Constants.ERR_STUDENT_NOT_FOUND, id));
        }
        studentRepository.deleteById(id);
    }

    private Student findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(String.format(Constants.ERR_STUDENT_NOT_FOUND, id)));
    }

    private StudentResponse toResponse(Student student) {
        return StudentResponse.builder()
                .id(student.getId())
                .username(student.getUsername())
                .email(student.getEmail())
                .fullName(student.getFullName())
                .phoneNumber(student.getPhoneNumber())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }
}
