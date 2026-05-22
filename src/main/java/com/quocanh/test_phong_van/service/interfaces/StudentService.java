package com.quocanh.test_phong_van.service.interfaces;

import com.quocanh.test_phong_van.dto.request.CreateStudentRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentInfoRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentPasswordRequest;
import com.quocanh.test_phong_van.dto.response.PagedResponse;
import com.quocanh.test_phong_van.dto.response.StudentResponse;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    StudentResponse create(CreateStudentRequest request);
    PagedResponse<StudentResponse> getAll(String search, Pageable pageable);
    StudentResponse getById(Long id);
    StudentResponse updateInfo(Long id, UpdateStudentInfoRequest request);
    void updatePassword(Long id, UpdateStudentPasswordRequest request);
    void delete(Long id);
}
