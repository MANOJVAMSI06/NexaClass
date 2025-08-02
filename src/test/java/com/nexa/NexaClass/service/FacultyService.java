package com.nexa.NexaClass.service;

import com.nexa.NexaClass.dto.FacultyOTPRequest;
import com.nexa.NexaClass.dto.FacultyLoginRequest;
import com.nexa.NexaClass.model.Faculty;
import com.nexa.NexaClass.repository.FacultyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class FacultyService {

    @Autowired
    private FacultyRepository facultyRepository;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public boolean isValidFacultyEmail(String email) {
        return email.endsWith("@srivasaviengg.ac.in");
    }

    public boolean emailExists(String email) {
        return facultyRepository.findByEmail(email) != null;
    }

    public void saveFaculty(FacultyOTPRequest request) {
        Faculty faculty = new Faculty();
        faculty.setName(request.getName());
        faculty.setEmail(request.getEmail());
        faculty.setPassword(encoder.encode(request.getPassword()));
        faculty.setOtpVerified(true);
        facultyRepository.save(faculty);
    }

    public Faculty findByEmail(String email) {
        return facultyRepository.findByEmail(email);
    }

    public boolean validateLogin(String email, String rawPassword) {
        Faculty faculty = facultyRepository.findByEmail(email);

        if (faculty == null) {
            System.out.println("Faculty not found for email: " + email);
            return false;
        }

        System.out.println("Encoded password in DB: " + faculty.getPassword());
        System.out.println("Password match: " + encoder.matches(rawPassword, faculty.getPassword()));
        
        return encoder.matches(rawPassword, faculty.getPassword());
    }

}
