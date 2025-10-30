package br.com.hst.interniship.model.dto.rabbitMQ;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public record RabbitMQDTO (
        @Schema(description = "User who sent the request", example = "admin")
        String user,

        @Schema(description = "Request ID present in material requests", example = "Java-010 or null")
        @NotBlank(message = "requestID cannot be empty")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "requestID can only contain letters, numbers, underscore, or hyphen")
        String requestID,

        @Schema(description = "Request body present in RabbitMQ requests", example = "materialDTO")
        @NotNull(message = "Request body in RabbitMQDTO cannot be empty/null")
        Object request,

        @Schema(description = "Response present in RabbitMQ requests")
        Object response,

        @Schema(description = "Date present in RabbitMQ requests", example = "09-12-2025")
        @NotNull(message = "Date in RabbitMQDTO cannot be empty/null")
        LocalDateTime date) {
}
