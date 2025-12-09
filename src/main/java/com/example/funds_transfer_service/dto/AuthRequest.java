package com.example.funds_transfer_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Login request with username and password")
public class AuthRequest {
    @Schema(
            description = "Login username",
            example = "user1"
    )
    private String username;
    
    @Schema(
            description = "Login password",
            example = "password1"
    )
    private String password; 
}
