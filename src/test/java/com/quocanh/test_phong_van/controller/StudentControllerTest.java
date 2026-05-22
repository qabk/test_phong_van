package com.quocanh.test_phong_van.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quocanh.test_phong_van.constant.Constants;
import com.quocanh.test_phong_van.dto.request.CreateStudentRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentInfoRequest;
import com.quocanh.test_phong_van.dto.request.UpdateStudentPasswordRequest;
import com.quocanh.test_phong_van.dto.response.PagedResponse;
import com.quocanh.test_phong_van.dto.response.StudentResponse;
import com.quocanh.test_phong_van.exception.DuplicateResourceException;
import com.quocanh.test_phong_van.exception.InvalidPasswordException;
import com.quocanh.test_phong_van.exception.ResourceNotFoundException;
import com.quocanh.test_phong_van.service.interfaces.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    private StudentResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = StudentResponse.builder()
                .id(1L)
                .username("john_doe")
                .email("john@example.com")
                .fullName("John Doe")
                .phoneNumber("0912345678")
                .createdAt(LocalDateTime.of(2026, 5, 22, 10, 0))
                .updatedAt(LocalDateTime.of(2026, 5, 22, 10, 0))
                .build();
    }

    // ── POST /api/v1/students ────────────────────────────────────────────────

    @Nested
    class CreateStudent {

        @Test
        void returns201_withBody_onSuccess() throws Exception {
            CreateStudentRequest req = new CreateStudentRequest();
            req.setUsername("john_doe");
            req.setEmail("john@example.com");
            req.setFullName("John Doe");
            req.setPassword("Secret@123");
            req.setPhoneNumber("0912345678");

            when(studentService.create(any())).thenReturn(sampleResponse);

            mockMvc.perform(post(Constants.API_STUDENTS)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.username").value("john_doe"))
                    .andExpect(jsonPath("$.email").value("john@example.com"))
                    .andExpect(jsonPath("$.password").doesNotExist());
        }

        @Test
        void returns400_whenRequiredFieldsMissing() throws Exception {
            CreateStudentRequest req = new CreateStudentRequest();
            // username, email, fullName, password all missing

            mockMvc.perform(post(Constants.API_STUDENTS)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());

            verify(studentService, never()).create(any());
        }

        @Test
        void returns400_whenPasswordTooShort() throws Exception {
            CreateStudentRequest req = new CreateStudentRequest();
            req.setUsername("john_doe");
            req.setEmail("john@example.com");
            req.setFullName("John Doe");
            req.setPassword("short"); // < 8 chars

            mockMvc.perform(post(Constants.API_STUDENTS)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returns409_whenUsernameAlreadyExists() throws Exception {
            CreateStudentRequest req = new CreateStudentRequest();
            req.setUsername("john_doe");
            req.setEmail("john@example.com");
            req.setFullName("John Doe");
            req.setPassword("Secret@123");

            when(studentService.create(any())).thenThrow(new DuplicateResourceException(
                    String.format(Constants.ERR_USERNAME_EXISTS, "john_doe")));

            mockMvc.perform(post(Constants.API_STUDENTS)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value(String.format(Constants.ERR_USERNAME_EXISTS, "john_doe")));
        }
    }

    // ── GET /api/v1/students ─────────────────────────────────────────────────

    @Nested
    class GetAllStudents {

        @Test
        void returns200_withPagedResponse() throws Exception {
            PagedResponse<StudentResponse> paged = PagedResponse.<StudentResponse>builder()
                    .content(List.of(sampleResponse))
                    .page(0).size(10).totalElements(1).totalPages(1).last(true)
                    .build();

            when(studentService.getAll(isNull(), any(Pageable.class))).thenReturn(paged);

            mockMvc.perform(get(Constants.API_STUDENTS))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].username").value("john_doe"))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.last").value(true));
        }

        @Test
        void passesSearchParam_toService() throws Exception {
            PagedResponse<StudentResponse> paged = PagedResponse.<StudentResponse>builder()
                    .content(List.of(sampleResponse))
                    .page(0).size(10).totalElements(1).totalPages(1).last(true)
                    .build();

            when(studentService.getAll(eq("john"), any(Pageable.class))).thenReturn(paged);

            mockMvc.perform(get(Constants.API_STUDENTS).param("search", "john"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].username").value("john_doe"));

            verify(studentService).getAll(eq("john"), any(Pageable.class));
        }
    }

    // ── GET /api/v1/students/{id} ────────────────────────────────────────────

    @Nested
    class GetStudentById {

        @Test
        void returns200_whenFound() throws Exception {
            when(studentService.getById(1L)).thenReturn(sampleResponse);

            mockMvc.perform(get(Constants.API_STUDENTS + "/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.fullName").value("John Doe"));
        }

        @Test
        void returns404_whenNotFound() throws Exception {
            when(studentService.getById(99L)).thenThrow(new ResourceNotFoundException(
                    String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L)));

            mockMvc.perform(get(Constants.API_STUDENTS + "/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.message").value(String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L)));
        }
    }

    // ── PATCH /api/v1/students/{id}/info ─────────────────────────────────────

    @Nested
    class UpdateStudentInfo {

        @Test
        void returns200_withUpdatedBody() throws Exception {
            UpdateStudentInfoRequest req = new UpdateStudentInfoRequest();
            req.setFullName("John Updated");

            StudentResponse updated = StudentResponse.builder()
                    .id(1L).username("john_doe").email("john@example.com")
                    .fullName("John Updated").build();

            when(studentService.updateInfo(eq(1L), any())).thenReturn(updated);

            mockMvc.perform(patch(Constants.API_STUDENTS + "/1/info")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.fullName").value("John Updated"));
        }

        @Test
        void returns404_whenStudentNotFound() throws Exception {
            UpdateStudentInfoRequest req = new UpdateStudentInfoRequest();
            req.setFullName("John Updated");

            when(studentService.updateInfo(eq(99L), any()))
                    .thenThrow(new ResourceNotFoundException(
                            String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L)));

            mockMvc.perform(patch(Constants.API_STUDENTS + "/99/info")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNotFound());
        }

        @Test
        void returns409_whenEmailAlreadyInUse() throws Exception {
            UpdateStudentInfoRequest req = new UpdateStudentInfoRequest();
            req.setEmail("taken@example.com");

            when(studentService.updateInfo(eq(1L), any()))
                    .thenThrow(new DuplicateResourceException(
                            String.format(Constants.ERR_EMAIL_IN_USE, "taken@example.com")));

            mockMvc.perform(patch(Constants.API_STUDENTS + "/1/info")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value(String.format(Constants.ERR_EMAIL_IN_USE, "taken@example.com")));
        }

        @Test
        void returns400_whenEmailFormatInvalid() throws Exception {
            UpdateStudentInfoRequest req = new UpdateStudentInfoRequest();
            req.setEmail("not-an-email");

            mockMvc.perform(patch(Constants.API_STUDENTS + "/1/info")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }
    }

    // ── PATCH /api/v1/students/{id}/password ─────────────────────────────────

    @Nested
    class UpdateStudentPassword {

        @Test
        void returns204_onSuccess() throws Exception {
            UpdateStudentPasswordRequest req = new UpdateStudentPasswordRequest();
            req.setOldPassword("Secret@123");
            req.setNewPassword("NewSecret@456");

            doNothing().when(studentService).updatePassword(eq(1L), any());

            mockMvc.perform(patch(Constants.API_STUDENTS + "/1/password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isNoContent());
        }

        @Test
        void returns401_whenOldPasswordWrong() throws Exception {
            UpdateStudentPasswordRequest req = new UpdateStudentPasswordRequest();
            req.setOldPassword("WrongPassword");
            req.setNewPassword("NewSecret@456");

            doThrow(new InvalidPasswordException(Constants.ERR_INVALID_PASSWORD))
                    .when(studentService).updatePassword(eq(1L), any());

            mockMvc.perform(patch(Constants.API_STUDENTS + "/1/password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(Constants.ERR_INVALID_PASSWORD));
        }

        @Test
        void returns400_whenNewPasswordTooShort() throws Exception {
            UpdateStudentPasswordRequest req = new UpdateStudentPasswordRequest();
            req.setOldPassword("Secret@123");
            req.setNewPassword("short"); // < 8 chars

            mockMvc.perform(patch(Constants.API_STUDENTS + "/1/password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void returns400_whenOldPasswordBlank() throws Exception {
            UpdateStudentPasswordRequest req = new UpdateStudentPasswordRequest();
            req.setOldPassword("");
            req.setNewPassword("NewSecret@456");

            mockMvc.perform(patch(Constants.API_STUDENTS + "/1/password")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isBadRequest());
        }
    }

    // ── DELETE /api/v1/students/{id} ─────────────────────────────────────────

    @Nested
    class DeleteStudent {

        @Test
        void returns204_onSuccess() throws Exception {
            doNothing().when(studentService).delete(1L);

            mockMvc.perform(delete(Constants.API_STUDENTS + "/1"))
                    .andExpect(status().isNoContent());

            verify(studentService).delete(1L);
        }

        @Test
        void returns404_whenNotFound() throws Exception {
            doThrow(new ResourceNotFoundException(String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L)))
                    .when(studentService).delete(99L);

            mockMvc.perform(delete(Constants.API_STUDENTS + "/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404));
        }
    }
}
