package com.foodloop.dto;

import java.util.Map;

/** Standard error body used by every API error. */
public record ErrorResponse(int status, String message, Map<String, String> errors) {
}
