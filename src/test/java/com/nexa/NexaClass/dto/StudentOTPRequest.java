package com.nexa.NexaClass.dto;

import com.nexa.NexaClass.model.StudentRegistrationRequest;

public class StudentOTPRequest {
    private StudentRegistrationRequest student;

    // ✅ Add this getter to extract email from nested student object
    public String getEmail() {
        return student != null ? student.getEmail() : null;
    }

    public StudentRegistrationRequest getStudent() {
        return student;
    }

    public void setStudent(StudentRegistrationRequest student) {
        this.student = student;
    }
}
