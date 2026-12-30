package com.samstracks.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.samstracks.entity.*;
import com.samstracks.repository.*;

@RestController
@RequestMapping("/api")
public class PeopleController {
    public record NewStudent(String rollNo, String name) {}
    public record NewTeacher(String username, String password) {}

    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final PasswordEncoder encoder;

    public PeopleController(StudentRepository students, TeacherRepository teachers, PasswordEncoder encoder) {
        this.students = students;
        this.teachers = teachers;
        this.encoder = encoder;
    }

    @GetMapping("/students")
    public List<Student> students() { return students.findAll(); }

    @PostMapping("/students")
    public Student addStudent(@RequestBody NewStudent s) {
        require(s.rollNo(), s.name());
        if (students.existsByRollNo(s.rollNo())) throw new ResponseStatusException(HttpStatus.CONFLICT);
        return students.save(new Student(s.rollNo(), s.name()));
    }

    @PostMapping("/teachers")
    public void addTeacher(@RequestBody NewTeacher t) {
        require(t.username(), t.password());
        if (teachers.findByUsername(t.username()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT);
        teachers.save(new Teacher(t.username(), encoder.encode(t.password())));
    }

    private void require(String... values) {
        for (String v : values)
            if (v == null || v.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
}
