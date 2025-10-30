package br.com.hst.interniship.rabbitMQ;

import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AuditoryProducer {

    private static final Logger log = LoggerFactory.getLogger(AuditoryProducer.class);
    private final RabbitTemplate rabbitTemplate;

    // Use the same names that the listener expects
    private static final String EXCHANGE = "audit.exchange";
    private static final String ROUTING_KEY = "audit.key";

    public AuditoryProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendAuditory(RabbitMQDTO rabbitMQDTO) {
        // Sends the message to the correct exchange
        log.info("Sending message to audit.exchange");
        rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, rabbitMQDTO);
        log.info("Message sent to audit.exchange: {}", rabbitMQDTO);
    }
}
