package com.nexa.NexaClass.controller;

import com.nexa.NexaClass.dto.FacultyOTPRequest;
import com.nexa.NexaClass.dto.FacultyLoginRequest;
import com.nexa.NexaClass.dto.VerifyFacultyOTPRequest;
import com.nexa.NexaClass.model.Faculty;
import com.nexa.NexaClass.service.FacultyService;
import com.nexa.NexaClass.service.OTPService;
import com.nexa.NexaClass.util.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    @Autowired
    private OTPService otpService;

    @Autowired
    private FacultyService facultyService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody FacultyOTPRequest request) {
        if (!facultyService.isValidFacultyEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Invalid faculty email format.");
        }

        if (facultyService.emailExists(request.getEmail())) {
            return ResponseEntity.badRequest().body("Faculty already registered.");
        }

        otpService.generateAndSendOTP(request.getEmail());
        otpService.storePendingFaculty(request);
        return ResponseEntity.ok("OTP sent to faculty email.");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyFacultyOTPRequest request) {
        if (otpService.validateOTP(request.getEmail(), request.getOtp())) {
            FacultyOTPRequest facultyRequest = otpService.getPendingFaculty(request.getEmail());
            facultyService.saveFaculty(facultyRequest);
            otpService.clearOTP(request.getEmail());
            otpService.clearPendingFaculty(request.getEmail());
            return ResponseEntity.ok("Faculty registration successful!");
        } else {
            return ResponseEntity.badRequest().body("Invalid OTP.");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody FacultyLoginRequest request) {
        Faculty faculty = facultyService.findByEmail(request.getEmail());

        if (faculty == null || !faculty.isOtpVerified() || 
            !facultyService.validateLogin(request.getEmail(), request.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials or OTP not verified.");
        }

        String token = jwtUtil.generateToken(request.getEmail(), "FACULTY");

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                request.getEmail(), null, List.of(new SimpleGrantedAuthority("ROLE_FACULTY"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return ResponseEntity.ok(Collections.singletonMap("token", token));
    }
}
