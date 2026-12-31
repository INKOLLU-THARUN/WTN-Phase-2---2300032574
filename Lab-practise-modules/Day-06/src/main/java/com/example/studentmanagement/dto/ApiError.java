package com.example.studentmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

@Schema(name = "ApiError", description = "Standard error response returned for failed API requests")
public class ApiError {

    @Schema(description = "HTTP status code", example = "404")
    private int status;

    @Schema(description = "Short HTTP error reason", example = "Not Found")
    private String error;

    @Schema(description = "Human-readable error message", example = "Student not found with id: 99")
    private String message;

    @Schema(description = "Timestamp when the error occurred", example = "2026-12-27T19:15:00")
    private LocalDateTime timestamp;

    @Schema(description = "List of validation or field-level error details", example = "[\"Email must be valid\"]")
    private List<String> details;

    public ApiError() {
    }

    public ApiError(int status, String error, String message, LocalDateTime timestamp, List<String> details) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.timestamp = timestamp;
        this.details = details;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}
