package br.com.hst.interniship.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterDTO(
        @Schema(description = "Request ID present in login requests", example = "Java-010 or null")
        @NotBlank(message = "requestID cannot be empty")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "requestID can only contain letters, numbers, underscore, or hyphen")
        @Valid
        String requestID,

        @NotBlank(message = "Login is required")
        @Size(max = 50, message = "Name must have at most 50 characters")
        @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Name must contain only letters")
        @Column(name="login", unique = true)
        @Schema(description = "Login for authentication")
        String login,

        @Column(nullable = false)
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank(message = "Password is required")
        @Schema(description = "Password associated with the login for authentication")
        String password

) {}
