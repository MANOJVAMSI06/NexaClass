package com.nexa.NexaClass.dto;

import lombok.Data;

@Data
public class VerifyFacultyOTPRequest {
    private String email;
    private String otp;
}
