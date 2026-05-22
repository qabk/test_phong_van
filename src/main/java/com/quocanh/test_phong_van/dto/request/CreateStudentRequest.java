package com.quocanh.test_phong_van.dto.request;

import com.quocanh.test_phong_van.constant.Constants;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateStudentRequest {

    @NotBlank(message = Constants.VAL_USERNAME_REQUIRED)
    @Size(min = 3, max = 50, message = Constants.VAL_USERNAME_SIZE)
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = Constants.VAL_USERNAME_PATTERN)
    private String username;

    @NotBlank(message = Constants.VAL_EMAIL_REQUIRED)
    @Email(message = Constants.VAL_EMAIL_FORMAT)
    @Size(max = 100)
    private String email;

    @NotBlank(message = Constants.VAL_FULLNAME_REQUIRED)
    @Size(min = 2, max = 100, message = Constants.VAL_FULLNAME_SIZE)
    private String fullName;

    @NotBlank(message = Constants.VAL_PASSWORD_REQUIRED)
    @Size(min = 8, max = 72, message = Constants.VAL_PASSWORD_SIZE)
    private String password;

    @Pattern(regexp = "^(\\+?[0-9]{10,15})?$", message = Constants.VAL_PHONE_PATTERN)
    private String phoneNumber;
}
