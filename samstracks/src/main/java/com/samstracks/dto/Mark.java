package com.samstracks.dto;

import java.time.LocalDate;

public record Mark(Long studentId, LocalDate date, boolean present) {}
