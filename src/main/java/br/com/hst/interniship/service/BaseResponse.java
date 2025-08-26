package br.com.hst.interniship.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class BaseResponse {
    private String requestId;
    private String operationCode;
    private String returnDescription;
    private Object responseObject;

    @JsonIgnore
    private HttpStatus httpStatus;

}
