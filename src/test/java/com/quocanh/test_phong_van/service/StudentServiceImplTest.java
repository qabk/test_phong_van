package com.quocanh.test_phong_van.service;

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
import com.quocanh.test_phong_van.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentServiceImpl service;

    private Student existingStudent;

    @BeforeEach
    void setUp() {
        existingStudent = Student.builder()
                .id(1L)
                .username("john_doe")
                .email("john@example.com")
                .fullName("John Doe")
                .password("$2a$hashed")
                .phoneNumber("0912345678")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // ── create ──────────────────────────────────────────────────────────────

    @Nested
    class Create {

        @Test
        void success_encodesPasswordAndReturnsMappedResponse() {
            CreateStudentRequest req = new CreateStudentRequest();
            req.setUsername("john_doe");
            req.setEmail("john@example.com");
            req.setFullName("John Doe");
            req.setPassword("Secret@123");
            req.setPhoneNumber("0912345678");

            when(studentRepository.existsByUsername("john_doe")).thenReturn(false);
            when(studentRepository.existsByEmail("john@example.com")).thenReturn(false);
            when(passwordEncoder.encode("Secret@123")).thenReturn("$2a$hashed");
            when(studentRepository.save(any(Student.class))).thenReturn(existingStudent);

            StudentResponse result = service.create(req);

            assertThat(result.getUsername()).isEqualTo("john_doe");
            assertThat(result.getEmail()).isEqualTo("john@example.com");
            assertThat(result.getFullName()).isEqualTo("John Doe");
            verify(passwordEncoder).encode("Secret@123");
            verify(studentRepository).save(argThat(s -> s.getPassword().equals("$2a$hashed")));
        }

        @Test
        void throwsDuplicateResourceException_whenUsernameExists() {
            CreateStudentRequest req = new CreateStudentRequest();
            req.setUsername("john_doe");
            req.setEmail("john@example.com");
            req.setFullName("John Doe");
            req.setPassword("Secret@123");

            when(studentRepository.existsByUsername("john_doe")).thenReturn(true);

            assertThatThrownBy(() -> service.create(req))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessage(String.format(Constants.ERR_USERNAME_EXISTS, "john_doe"));

            verify(studentRepository, never()).save(any());
        }

        @Test
        void throwsDuplicateResourceException_whenEmailExists() {
            CreateStudentRequest req = new CreateStudentRequest();
            req.setUsername("john_doe");
            req.setEmail("john@example.com");
            req.setFullName("John Doe");
            req.setPassword("Secret@123");

            when(studentRepository.existsByUsername("john_doe")).thenReturn(false);
            when(studentRepository.existsByEmail("john@example.com")).thenReturn(true);

            assertThatThrownBy(() -> service.create(req))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessage(String.format(Constants.ERR_EMAIL_EXISTS, "john@example.com"));

            verify(studentRepository, never()).save(any());
        }
    }

    // ── getAll ──────────────────────────────────────────────────────────────

    @Nested
    class GetAll {

        @Test
        void returnsPagedResponse_withMappedContent() {
            Pageable pageable = PageRequest.of(0, 10);
            when(studentRepository.findBySearch(null, pageable))
                    .thenReturn(new PageImpl<>(List.of(existingStudent), pageable, 1));

            PagedResponse<StudentResponse> result = service.getAll(null, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getPage()).isEqualTo(0);
            assertThat(result.isLast()).isTrue();
            assertThat(result.getContent().get(0).getUsername()).isEqualTo("john_doe");
        }

        @Test
        void passesSearchTermToRepository() {
            Pageable pageable = PageRequest.of(0, 10);
            when(studentRepository.findBySearch("john", pageable))
                    .thenReturn(new PageImpl<>(List.of(existingStudent), pageable, 1));

            service.getAll("john", pageable);

            verify(studentRepository).findBySearch("john", pageable);
        }
    }

    // ── getById ─────────────────────────────────────────────────────────────

    @Nested
    class GetById {

        @Test
        void returnsResponse_whenStudentExists() {
            when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));

            StudentResponse result = service.getById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getEmail()).isEqualTo("john@example.com");
        }

        @Test
        void throwsResourceNotFoundException_whenNotFound() {
            when(studentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage(String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L));
        }
    }

    // ── updateInfo ──────────────────────────────────────────────────────────

    @Nested
    class UpdateInfo {

        @Test
        void updatesOnlyProvidedFields() {
            UpdateStudentInfoRequest req = new UpdateStudentInfoRequest();
            req.setFullName("Jane Doe");

            when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));
            when(studentRepository.save(any())).thenReturn(existingStudent);

            service.updateInfo(1L, req);

            verify(studentRepository).save(argThat(s ->
                    s.getFullName().equals("Jane Doe") &&
                    s.getEmail().equals("john@example.com")  // unchanged
            ));
        }

        @Test
        void updatesEmail_whenEmailNotDuplicate() {
            UpdateStudentInfoRequest req = new UpdateStudentInfoRequest();
            req.setEmail("newemail@example.com");

            when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));
            when(studentRepository.existsByEmailAndIdNot("newemail@example.com", 1L)).thenReturn(false);
            when(studentRepository.save(any())).thenReturn(existingStudent);

            service.updateInfo(1L, req);

            verify(studentRepository).save(argThat(s -> s.getEmail().equals("newemail@example.com")));
        }

        @Test
        void throwsDuplicateResourceException_whenEmailTakenByAnotherStudent() {
            UpdateStudentInfoRequest req = new UpdateStudentInfoRequest();
            req.setEmail("taken@example.com");

            when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));
            when(studentRepository.existsByEmailAndIdNot("taken@example.com", 1L)).thenReturn(true);

            assertThatThrownBy(() -> service.updateInfo(1L, req))
                    .isInstanceOf(DuplicateResourceException.class)
                    .hasMessage(String.format(Constants.ERR_EMAIL_IN_USE, "taken@example.com"));

            verify(studentRepository, never()).save(any());
        }

        @Test
        void throwsResourceNotFoundException_whenStudentNotFound() {
            when(studentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.updateInfo(99L, new UpdateStudentInfoRequest()))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage(String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L));
        }
    }

    // ── updatePassword ──────────────────────────────────────────────────────

    @Nested
    class UpdatePassword {

        @Test
        void encodesNewPassword_whenOldPasswordMatches() {
            UpdateStudentPasswordRequest req = new UpdateStudentPasswordRequest();
            req.setOldPassword("Secret@123");
            req.setNewPassword("NewSecret@456");

            when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));
            when(passwordEncoder.matches("Secret@123", "$2a$hashed")).thenReturn(true);
            when(passwordEncoder.encode("NewSecret@456")).thenReturn("$2a$newhash");
            when(studentRepository.save(any())).thenReturn(existingStudent);

            service.updatePassword(1L, req);

            verify(studentRepository).save(argThat(s -> s.getPassword().equals("$2a$newhash")));
        }

        @Test
        void throwsInvalidPasswordException_whenOldPasswordWrong() {
            UpdateStudentPasswordRequest req = new UpdateStudentPasswordRequest();
            req.setOldPassword("WrongPassword");
            req.setNewPassword("NewSecret@456");

            when(studentRepository.findById(1L)).thenReturn(Optional.of(existingStudent));
            when(passwordEncoder.matches("WrongPassword", "$2a$hashed")).thenReturn(false);

            assertThatThrownBy(() -> service.updatePassword(1L, req))
                    .isInstanceOf(InvalidPasswordException.class)
                    .hasMessage(Constants.ERR_INVALID_PASSWORD);

            verify(studentRepository, never()).save(any());
        }

        @Test
        void throwsResourceNotFoundException_whenStudentNotFound() {
            when(studentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.updatePassword(99L, new UpdateStudentPasswordRequest()))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage(String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L));
        }
    }

    // ── delete ──────────────────────────────────────────────────────────────

    @Nested
    class Delete {

        @Test
        void deletesStudent_whenExists() {
            when(studentRepository.existsById(1L)).thenReturn(true);

            service.delete(1L);

            verify(studentRepository).deleteById(1L);
        }

        @Test
        void throwsResourceNotFoundException_whenNotFound() {
            when(studentRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> service.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessage(String.format(Constants.ERR_STUDENT_NOT_FOUND, 99L));

            verify(studentRepository, never()).deleteById(any());
        }
    }
}
