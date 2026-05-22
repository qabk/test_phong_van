package com.quocanh.test_phong_van.constant;

public final class Constants {

    private Constants() {}

    // -- API Paths --------------------------------------------------------

    public static final String API_STUDENTS = "/api/v1/students";

    // -- Error Messages (use String.format where %s/%d placeholders appear) --

    public static final String ERR_USERNAME_EXISTS    = "Username '%s' already exists";
    public static final String ERR_EMAIL_EXISTS       = "Email '%s' already exists";
    public static final String ERR_EMAIL_IN_USE       = "Email '%s' is already in use";
    public static final String ERR_STUDENT_NOT_FOUND  = "Student with id %d not found";
    public static final String ERR_INVALID_PASSWORD   = "Current password is incorrect";

    // -- Validation Messages -----------------------------------------------

    public static final String VAL_USERNAME_REQUIRED  = "Username is required";
    public static final String VAL_USERNAME_SIZE      = "Username must be between 3 and 50 characters";
    public static final String VAL_USERNAME_PATTERN   = "Username may only contain letters, digits, and underscores";
    public static final String VAL_EMAIL_REQUIRED     = "Email is required";
    public static final String VAL_EMAIL_FORMAT       = "Invalid email format";
    public static final String VAL_FULLNAME_REQUIRED  = "Full name is required";
    public static final String VAL_FULLNAME_SIZE      = "Full name must be between 2 and 100 characters";
    public static final String VAL_PASSWORD_REQUIRED  = "Password is required";
    public static final String VAL_PASSWORD_SIZE      = "Password must be between 8 and 72 characters";
    public static final String VAL_OLD_PWD_REQUIRED   = "Current password is required";
    public static final String VAL_NEW_PWD_REQUIRED   = "New password is required";
    public static final String VAL_NEW_PWD_SIZE       = "New password must be between 8 and 72 characters";
    public static final String VAL_PHONE_PATTERN      = "Invalid phone number format";
}
