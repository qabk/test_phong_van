package com.quocanh.test_phong_van.dto.request;

import com.quocanh.test_phong_van.constant.Constants;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateStudentInfoRequest {

    @Email(message = Constants.VAL_EMAIL_FORMAT)
    @Size(max = 100)
    private String email;

    @Size(min = 2, max = 100, message = Constants.VAL_FULLNAME_SIZE)
    private String fullName;

    @Pattern(regexp = "^(\\+?[0-9]{10,15})?$", message = Constants.VAL_PHONE_PATTERN)
    private String phoneNumber;
}
