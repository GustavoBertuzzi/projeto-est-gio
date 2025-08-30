package br.com.hst.interniship.rabbitMQ;

import br.com.hst.interniship.controller.MaterialController;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
public class AuditoryProducer {

    private static final Logger log = LoggerFactory.getLogger(AuditoryProducer.class);
    private final RabbitTemplate rabbitTemplate;
    public static final String QUEUE = "auditoria-queue";

    public AuditoryProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendAuditory(RabbitMQDTO rabbitMQDTO) {
        rabbitTemplate.convertAndSend(QUEUE, rabbitMQDTO);
        log.warn("Mensagem enviada para auditoria: " + rabbitMQDTO);
    }
}
