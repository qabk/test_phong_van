package com.quocanh.test_phong_van.controller;

import com.quocanh.test_phong_van.constant.Constants;
import com.quocanh.test_phong_van.dto.request.CreateStudentRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentInfoRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentPasswordRequest;
import com.quocanh.test_phong_van.dto.response.PagedResponse;
import com.quocanh.test_phong_van.dto.response.StudentResponse;
import com.quocanh.test_phong_van.service.interfaces.StudentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(Constants.API_STUDENTS)

public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody CreateStudentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.create(request));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<StudentResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestParam(required = false) String search) {

        String[] parts = sort.split(",");
        Sort.Direction dir = parts.length > 1 && parts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, parts[0]));

        return ResponseEntity.ok(studentService.getAll(search, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getById(id));
    }

    @PatchMapping("/{id}/info")
    public ResponseEntity<StudentResponse> updateInfo(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStudentInfoRequest request) {
        return ResponseEntity.ok(studentService.updateInfo(id, request));
    }

    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStudentPasswordRequest request) {
        studentService.updatePassword(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
