package com.samstracks.entity;

import jakarta.persistence.*;

@Entity
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String rollNo;
    @Column(nullable = false)
    private String name;

    protected Student() {}
    public Student(String rollNo, String name) {
        this.rollNo = rollNo;
        this.name = name;
    }
    public Long getId() { return id; }
    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
}
