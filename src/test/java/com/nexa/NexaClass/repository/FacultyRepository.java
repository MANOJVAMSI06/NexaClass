package com.nexa.NexaClass.repository;

import com.nexa.NexaClass.model.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    Faculty findByEmail(String email);  // ✅ Correct
    boolean existsByEmail(String email);
}
