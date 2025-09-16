package br.com.hst.interniship.model.dto.rabbitMQ;

import br.com.hst.interniship.service.BaseResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

public record RabbitMQDTO (
        @Schema(description = "Usuário que enviou a requisição", example = "admin")
        String user,

        @Schema(description = "Requisição de ID presente nas requisições de material", example = "Java-010 ou null")
        @NotBlank(message = "requestId não pode ser vazio")
        @Pattern(regexp = "^[\\p{L}\\p{N}_-]+$", message = "O requestId só pode conter letras, números, underscore ou hífen")
        String requestId,

        @Schema(description = "Requisição de Request presente nas requisições de RabbitMQ", example = "materialDTO")
        @NotNull(message = "Request Body em RabbitMQDTO não pode ser vazio/nulo")
        Object request,

        @Schema(description = "Requisição de Response presente nas requisições de RabbitMQ")
        @NotNull(message = "ResponseBody em RabbitMQDTO não pode ser vazio/nulo")
        Object response,

        @Schema(description = "Requisição de Data presente nas requisições de RabbitMQ", example = "09-12-2025")
        @NotNull(message = "Data em RabbitMQDTO não pode ser vazio/nulo")
        LocalDateTime date) {
}
