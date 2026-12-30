package com.samstracks.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import com.samstracks.entity.*;
import com.samstracks.repository.*;

@Component
public class DataLoader implements CommandLineRunner {
    private final TeacherRepository teachers;
    private final StudentRepository students;
    private final PasswordEncoder encoder;

    public DataLoader(TeacherRepository teachers, StudentRepository students, PasswordEncoder encoder) {
        this.teachers = teachers;
        this.students = students;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (teachers.count() == 0)
            teachers.save(new Teacher("teacher", encoder.encode("teacher123")));
        if (students.count() == 0) {
            String[] names = {"Aarav Sharma", "Diya Patil", "Rohan Kulkarni", "Sneha Iyer", "Kabir Khan",
                "Ananya Deshmukh", "Vivaan Joshi", "Meera Nair", "Arjun Reddy", "Isha Gupta"};
            for (int i = 0; i < names.length; i++)
                students.save(new Student("S%02d".formatted(i + 1), names[i]));
        }
    }
}
