package br.com.hst.interniship.service;

import br.com.hst.interniship.exception.ResourceNotFoundException;
import br.com.hst.interniship.model.AccessModel;
import br.com.hst.interniship.model.PersonModel;
import br.com.hst.interniship.model.dto.personDTO.PersonDTO;
import br.com.hst.interniship.model.dto.personDTO.PersonRequestDTO;
import br.com.hst.interniship.model.dto.rabbitMQ.RabbitMQDTO;
import br.com.hst.interniship.rabbitMQ.AuditoryProducer;
import br.com.hst.interniship.repository.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PersonService {

    @Autowired
    AuditoryProducer auditoryProducer;

    private static final Logger logger = LoggerFactory.getLogger(PersonService.class);

    private final PersonRepository repository;

    public PersonService(PersonRepository repository) {
        this.repository = repository;
    }

    public void addPerson(PersonRequestDTO request) {
        Optional<PersonModel> existing = repository.findByDocument(request.person().document());
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Pessoa com este documento já existe.");
        }
        PersonModel person = new PersonModel(
                request.person().name(),
                request.person().document(),
                request.person().age(),
                request.person().ocupation()
        );
        repository.save(person);

        //Tenta enviar a mensagem para RabbitMQ, se falhar, ele ainda lança horas com sucesso, apenas avisa no terminal
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccessModel accessModel = (AccessModel) authentication.getPrincipal();

        RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                accessModel.getLogin(),
                request.requestID(),
                request,
                accessModel,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            logger.warn("Enviando mensagem de Inserção de Pessoas para RabbitMQ com sucesso");
        } catch (Exception ex) {
            logger.warn("Falha ao enviar mensagem de Inserção de Pessoas para RabbitMQ: {}", ex.getMessage());
        }
    }

    public void updatePerson(PersonRequestDTO request) {
        PersonDTO dto = request.person();
        PersonModel person = repository.findByDocument(dto.document())
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada para atualização"));
        person.setName(dto.name());
        person.setAge(dto.age());
        person.setOcupation(dto.ocupation());
        repository.save(person);

        //Tenta enviar a mensagem para RabbitMQ, se falhar, ele ainda lança horas com sucesso, apenas avisa no terminal
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccessModel accessModel = (AccessModel) authentication.getPrincipal();

        RabbitMQDTO rabbitMQDTO = new RabbitMQDTO(
                accessModel.getLogin(),
                request.requestID(),
                request,
                accessModel,
                LocalDateTime.now()
        );

        try {
            auditoryProducer.sendAuditory(rabbitMQDTO);
            logger.warn("Enviando mensagem de Atualização de Pessoas para RabbitMQ com sucesso");
        } catch (Exception ex) {
            logger.warn("Falha ao enviar mensagem de Atualização de Pessoas para RabbitMQ: {}", ex.getMessage());
        }

    }

    public PersonModel getPerson(String document) {
        return repository.findByDocument(document)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada"));
    }

    public void deletePerson(String document) {
        PersonModel person = repository.findByDocument(document)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa não encontrada para exclusão"));
        repository.delete(person);

        //Não possui o envio para auditoria como os outros pois NÃO recebe o DTO, apenas o documento
        //Para enviar a auditoria, passe o DTO como parâmetro
    }
}
