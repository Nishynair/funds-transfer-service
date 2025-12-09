package com.example.funds_transfer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Response returned after authentication succeeds")
public class AuthResponse {
    @Schema(
            description = "JWT token that must be included as Authorization: Bearer <token>",
            example = "abc123..."
    )
    private String token;
}