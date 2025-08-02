package com.nexa.NexaClass.service;

import org.springframework.stereotype.Service;
import com.nexa.NexaClass.dto.StudentOTPRequest;
import com.nexa.NexaClass.dto.FacultyOTPRequest;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OTPService {

    private final Map<String, String> otpMap = new HashMap<>();

    // ========== STUDENT OTP LOGIC ==========

    private final Map<String, StudentOTPRequest> pendingStudentMap = new HashMap<>();

    // Generate 6-digit OTP for student
    public String generateOTP(String email) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpMap.put(email, otp);
        return otp;
    }

    // Validate OTP for student
    public boolean validateOTP(String email, String otp) {
        String storedOtp = otpMap.get(email);
        return storedOtp != null && storedOtp.equals(otp);
    }

    // Clear OTP after use
    public void clearOTP(String email) {
        otpMap.remove(email);
    }

    // Store student request temporarily before OTP verification
    public void storePendingStudent(StudentOTPRequest request) {
        pendingStudentMap.put(request.getEmail(), request);
    }

    public StudentOTPRequest getPendingStudent(String email) {
        return pendingStudentMap.get(email);
    }

    public void clearPendingStudent(String email) {
        pendingStudentMap.remove(email);
    }

    // ========== FACULTY OTP LOGIC ==========

    private final Map<String, FacultyOTPRequest> pendingFacultyMap = new HashMap<>();

    // Store faculty request temporarily before OTP verification
    public void storePendingFaculty(FacultyOTPRequest request) {
        pendingFacultyMap.put(request.getEmail(), request);
    }

    public FacultyOTPRequest getPendingFaculty(String email) {
        return pendingFacultyMap.get(email);
    }

    public void clearPendingFaculty(String email) {
        pendingFacultyMap.remove(email);
    }

    // Send OTP to faculty (console log version)
    public void generateAndSendOTP(String email) {
        String otp = generateOTP(email);
        System.out.println("Generated OTP for " + email + ": " + otp);
        // In future, replace this with actual email sending logic
    }
}
