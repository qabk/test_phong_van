package com.quocanh.test_phong_van.dto.request;

import com.quocanh.test_phong_van.constant.Constants;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UpdateStudentPasswordRequest {

    @NotBlank(message = Constants.VAL_OLD_PWD_REQUIRED)
    private String oldPassword;

    @NotBlank(message = Constants.VAL_NEW_PWD_REQUIRED)
    @Size(min = 8, max = 72, message = Constants.VAL_NEW_PWD_SIZE)
    private String newPassword;
}
