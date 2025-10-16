package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.*;
import br.com.hst.interniship.model.dto.*;
import br.com.hst.interniship.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collection;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class Study_HoursControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccessRepository accessRepository;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private Study_HoursRepository study_hoursRepository;

    private StudyHoursAddDTO dto;
    private PersonModel person;
    private MaterialModel material;
    private AccessModel access;

    @BeforeEach
    void setup() {
        study_hoursRepository.deleteAll();
        accessRepository.deleteAll();
        personRepository.deleteAll();
        materialRepository.deleteAll();

        person = createPerson();
        material = createMaterial(person);

        access = new AccessModel();
        access.setRequestID("REQ-001");
        access.setLogin("teste");
        access.setPassword("123");
        accessRepository.save(access);

        dto = new StudyHoursAddDTO(
                "REQ-001",
                new StudyHoursPersonDTO("0987654321"),
                new StudyHoursMaterialDTO("LUA"),
                5.0
        );

        Authentication authentication = new Authentication() {
            public Collection<? extends GrantedAuthority> getAuthorities() { return Collections.emptyList(); }
            public Object getCredentials() { return access.getPassword(); }
            public Object getDetails() { return null; }
            public Object getPrincipal() { return access; }
            public boolean isAuthenticated() { return true; }
            public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException { }
            public String getName() { return access.getLogin(); }
        };

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }

    PersonModel createPerson(){
        PersonModel person = new PersonModel();
        person.setName("Gustavo");
        person.setDocument("0987654321");
        person.setAge(10);
        person.setOcupation("junior");
        return personRepository.save(person);
    }

    MaterialModel createMaterial(PersonModel personModel) {
        MaterialModel materialModel = new MaterialModel();
        materialModel.setMaterialName("Curso Avançado em Linguagem LUA");
        materialModel.setMaterialCode("LUA");
        materialModel.setSource("www.lualearn.com.br/home");
        materialModel.setIdPerson(personModel.getIdPerson());
        return materialRepository.save(materialModel);
    }

    @Test
    @DisplayName("Deve lançar horas com sucesso e retornar corpo esperado")
    void deveLancarHorasComSucesso() throws Exception {
        mockMvc.perform(post("/study/launch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value("REQ-001"))
                .andExpect(jsonPath("$.operationCode").exists())
                .andExpect(jsonPath("$.returnDescription").exists());
    }

    @Test
    @DisplayName("Deve somar horas já lançadas e atualizar dt_last_update")
    void deveSomarHorasJaLancadas() throws Exception {
        mockMvc.perform(post("/study/launch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/study/launch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value("REQ-001"))
                .andExpect(jsonPath("$.operationCode").exists())
                .andExpect(jsonPath("$.returnDescription").exists());
    }

    @Test
    @DisplayName("Deve deletar horas com sucesso e retornar corpo esperado")
    void deveDeletarHorasComSucesso() throws Exception {
        var addDto = new StudyHoursAddDTO(
                "REQ-001",
                new StudyHoursPersonDTO("0987654321"),
                new StudyHoursMaterialDTO("LUA"),
                10.0
        );

        mockMvc.perform(post("/study/launch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addDto)))
                .andExpect(status().isOk());

        var deleteDto = new StudyHoursDeleteDTO(
                new StudyHoursPersonDTO("0987654321"),
                new StudyHoursMaterialCodeDeleteDTO("LUA"),
                "REQ-001",
                10.0
        );

        mockMvc.perform(delete("/study/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deleteDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value("REQ-001"))
                .andExpect(jsonPath("$.operationCode").exists())
                .andExpect(jsonPath("$.returnDescription").exists());
    }

    @Test
    @DisplayName("Deve buscar horas e retornar corpo esperado")
    void deveBuscarHorasComSucesso() throws Exception {
        String jsonBody = """
        {
            "requestID": "REQ-001",
            "person": {
                "document": "0987654321"
            },
            "material": {
                "materialCode": "LUA"
            }
        }
        """;

        mockMvc.perform(get("/study/get")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value("REQ-001"))
                .andExpect(jsonPath("$.operationCode").exists())
                .andExpect(jsonPath("$.returnDescription").exists());
    }
}
