package br.com.hst.interniship.model.dto.rabbitMQ;

import br.com.hst.interniship.service.BaseResponse;

import java.time.LocalDateTime;

public record RabbitMQDTO <T, R>(String user,
                          String requestId,
                          T request,
                          R response,
                          LocalDateTime date) {
}
