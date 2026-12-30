package com.samstracks.entity;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "attendance_date"}))
public class Attendance {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id")
    private Student student;
    @Column(name = "attendance_date", nullable = false)
    private LocalDate date;
    private boolean present;

    protected Attendance() {}
    public Attendance(Student student, LocalDate date) {
        this.student = student;
        this.date = date;
    }
    public Student getStudent() { return student; }
    public LocalDate getDate() { return date; }
    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }
}
