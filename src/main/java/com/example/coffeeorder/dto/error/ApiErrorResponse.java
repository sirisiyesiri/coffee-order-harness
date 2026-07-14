package com.example.coffeeorder.dto.error;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(Instant timestamp, int status, String code, String message,
                               String path, List<FieldViolationResponse> violations) {
}
