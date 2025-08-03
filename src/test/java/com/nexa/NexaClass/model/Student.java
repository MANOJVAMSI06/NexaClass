package com.nexa.NexaClass.model;

import jakarta.persistence.*;

@Entity
@Table(name = "student")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String password;
<<<<<<< HEAD
    private String username;    // KEEP this
    private String rollNo;      // KEEP this (camelCase for roll_no)
    private String branch;
    private String section;
    private String year;

     // Getters and Setters



=======
>>>>>>> 3f93e256edf7541b429a7440d42d341523e62fc2
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUserName() { return username; }
    public void setUserName(String name) { this.username = name; }

    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
