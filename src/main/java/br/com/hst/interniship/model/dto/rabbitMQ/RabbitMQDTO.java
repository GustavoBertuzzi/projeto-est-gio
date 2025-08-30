package br.com.hst.interniship.model.dto.rabbitMQ;

import br.com.hst.interniship.service.BaseResponse;

import java.time.LocalDateTime;

public record RabbitMQDTO (String user,
                           String requestId,
                           Object request,
                           Object response,
                           LocalDateTime date) {
}
