package com.samstracks.service;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samstracks.dto.*;
import com.samstracks.entity.Attendance;
import com.samstracks.repository.*;

@Service
@Transactional
public class AttendanceService {
    private final AttendanceRepository attendance;
    private final StudentRepository students;

    public AttendanceService(AttendanceRepository attendance, StudentRepository students) {
        this.attendance = attendance;
        this.students = students;
    }

    public void save(List<Mark> marks) {
        for (Mark m : marks) {
            Attendance a = attendance.findByStudentIdAndDate(m.studentId(), m.date())
                .orElseGet(() -> new Attendance(students.findById(m.studentId()).orElseThrow(), m.date()));
            a.setPresent(m.present());
            attendance.save(a);
        }
    }

    public List<Mark> byDate(LocalDate date) {
        return attendance.findByDate(date).stream().map(this::toMark).toList();
    }

    public List<Mark> history(Long studentId) {
        return attendance.findByStudentIdOrderByDateDesc(studentId).stream().map(this::toMark).toList();
    }

    public List<Summary> summary() {
        return students.findAll().stream().map(s -> {
            var records = attendance.findByStudentIdOrderByDateDesc(s.getId());
            long present = records.stream().filter(Attendance::isPresent).count();
            return new Summary(s.getId(), s.getRollNo(), s.getName(), present, records.size());
        }).toList();
    }

    private Mark toMark(Attendance a) {
        return new Mark(a.getStudent().getId(), a.getDate(), a.isPresent());
    }
}
