package model.dto;

import java.time.LocalDate;

public record RegisterDTO(String name, String document, String ocupation, int age, LocalDate dt_last_update) {

}
