package com.nexa.NexaClass.controller;

import com.nexa.NexaClass.dto.StudentLoginRequest;
import com.nexa.NexaClass.dto.VerifyOTPRequest;
import com.nexa.NexaClass.model.Student;
import com.nexa.NexaClass.model.StudentRegistrationRequest;
import com.nexa.NexaClass.service.EmailService;
import com.nexa.NexaClass.service.OTPService;
import com.nexa.NexaClass.service.StudentService;
import com.nexa.NexaClass.util.JwtUtil;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private OTPService otpService;

    @Autowired
    private EmailService emailService;

    // Step 1: Student submits registration request -> Save temporarily & send OTP
    @PostMapping("/register")
    public String register(@RequestBody StudentRegistrationRequest request) {
        if (!studentService.isCollegeEmailValid(request.getEmail())) {
            return "Invalid college email. Only @sves.org.in allowed.";
        }

        if (studentService.isAlreadyRegistered(request.getEmail())) {
            return "Email already registered.";
        }

        // Save to temporary map only
        studentService.savePendingStudent(request);

        // Send OTP
        String otp = otpService.generateOTP(request.getEmail());
        emailService.sendOTPEmail(request.getEmail(), otp);

        return "OTP sent to your email. Please verify to complete registration.";
    }


    // Step 2: Verify OTP and complete registration
    @PostMapping("/verify-otp")
    public String verifyOTP(@RequestBody VerifyOTPRequest request) {
        if (otpService.validateOTP(request.getEmail(), request.getOtp())) {
            StudentRegistrationRequest pending = studentService.getPendingStudent(request.getEmail());

            if (pending != null) {
                boolean saved = studentService.finalizeRegistration(pending);
                if (saved) {
                    studentService.removePendingStudent(request.getEmail());
                    otpService.clearOTP(request.getEmail());
                    return "Registration successful!";
                } else {
                    return "Registration failed. Email already used.";
                }
            } else {
                return "No pending registration found.";
            }
        } else {
            return "Invalid OTP.";
        }
    }


    // Step 3: Student login
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody StudentLoginRequest request) {
        if (!studentService.validateLogin(request)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials or OTP not verified.");
        }

        String token = jwtUtil.generateToken(request.getEmail(), "STUDENT");

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                request.getEmail(), null, List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return ResponseEntity.ok(Collections.singletonMap("token", token));
    }



}
