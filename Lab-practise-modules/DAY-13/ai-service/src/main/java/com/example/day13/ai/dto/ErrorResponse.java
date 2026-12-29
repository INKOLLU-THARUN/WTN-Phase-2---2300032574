package com.example.day13.ai.dto;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String code, String message) {}
