package com.samstracks.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.samstracks.entity.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUsername(String username);
}
