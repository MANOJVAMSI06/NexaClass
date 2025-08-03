package com.nexa.NexaClass.service;

import com.nexa.NexaClass.dto.StudentLoginRequest;
import com.nexa.NexaClass.model.Student;
import com.nexa.NexaClass.model.StudentRegistrationRequest;
import com.nexa.NexaClass.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;
import java.util.HashMap;
import java.util.Map;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Temporarily store registrations waiting for OTP verification
    private Map<String, StudentRegistrationRequest> pendingRegistrations = new HashMap<>();

    // Validate college email format
    public boolean isCollegeEmailValid(String email) {
        String emailRegex = "^[a-zA-Z0-9]+@sves\\.org\\.in$";
        return Pattern.matches(emailRegex, email);
    }

    // Save request before OTP verified
    public void savePendingStudent(StudentRegistrationRequest request) {
        pendingRegistrations.put(request.getEmail(), request);
    }

    public StudentRegistrationRequest getPendingStudent(String email) {
        return pendingRegistrations.get(email);
    }

    public void removePendingStudent(String email) {
        pendingRegistrations.remove(email);
    }

    // Register student after OTP verified
    public boolean finalizeRegistration(StudentRegistrationRequest request) {
        if (studentRepository.findByEmail(request.getEmail()).isPresent()) {
            return false;
        }

        Student student = new Student();
        student.setEmail(request.getEmail());
        student.setUserName(request.getUsername());
        student.setRollNo(request.getRollNo());
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setBranch(request.getBranch());
        student.setYear(request.getYear());
        student.setSection(request.getSection());

        studentRepository.save(student);
        return true;
    }

    // ✅ Validate login with hashed password
    public boolean validateLogin(StudentLoginRequest request) {
        Optional<Student> studentOptional = studentRepository.findByEmail(request.getEmail());
        if (studentOptional.isPresent()) {
            Student student = studentOptional.get();
            return passwordEncoder.matches(request.getPassword(), student.getPassword());
        }
        return false;
    }

    public boolean isAlreadyRegistered(String email) {
        return studentRepository.findByEmail(email).isPresent();
    }

    public Student findByEmail(String email) {
        return studentRepository.findByEmail(email).orElse(null);
    }
}
