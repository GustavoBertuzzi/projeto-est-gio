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

    // Defina os mesmos nomes que o listener espera
    private static final String EXCHANGE = "auditoria.exchange";
    private static final String ROUTING_KEY = "auditoria.key";

    public AuditoryProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendAuditory(RabbitMQDTO rabbitMQDTO) {
        // Envia a mensagem para o exchange correto
        log.info("Enviando mensagem para auditoria.exchange");
        rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, rabbitMQDTO);
        log.info("Mensagem enviada para auditoria.exchange: {}", rabbitMQDTO);
    }
}
