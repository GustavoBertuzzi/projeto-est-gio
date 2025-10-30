package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.dto.StudyHoursAddDTO;
import br.com.hst.interniship.model.dto.StudyHoursDeleteDTO;
import br.com.hst.interniship.model.dto.StudyHoursGetDTO;
import br.com.hst.interniship.service.Study_HoursService;
import br.com.hst.interniship.model.BaseResponse;
import br.com.hst.interniship.service.ResponseFactory;
import br.com.hst.interniship.OperationCode.OperationCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/study")
public class Study_HoursController {

    private final Study_HoursService study_HoursService;

    public Study_HoursController(Study_HoursService study_HoursService){
        this.study_HoursService = study_HoursService;
    }

    @PostMapping("/launch")
    @Operation(summary = "Launches study hours", description = "Adds study hours for an existing material.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Study hours successfully recorded"),
            @ApiResponse(responseCode = "400", description = "Invalid data insertion"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<?> launch(@RequestBody @Valid StudyHoursAddDTO studyHoursAddDTO) {
        BaseResponse response = study_HoursService.addHours(studyHoursAddDTO);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "Deletes study hours", description = "Deletes (subtracts) study hours from a material. Can delete all hours or partially.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Hours successfully deleted."),
            @ApiResponse(responseCode = "400", description = "Invalid parameter or request."),
            @ApiResponse(responseCode = "401", description = "Authentication token missing or invalid."),
            @ApiResponse(responseCode = "403", description = "User does not have permission to delete study hours."),
            @ApiResponse(responseCode = "404", description = "Material not found."),
            @ApiResponse(responseCode = "500", description = "Internal error processing the deletion of hours.")
    })
    public ResponseEntity<?> delete(@RequestBody @Valid StudyHoursDeleteDTO studyHoursDeleteDTO) {
        BaseResponse response = study_HoursService.delete(studyHoursDeleteDTO);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @GetMapping("/get")
    @Operation(summary = "Request of study hours", description = "Lists the hours recorded for a document or for all materials.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Query successful"),
            @ApiResponse(responseCode = "204", description = "Nothing found for the provided document"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters"),
            @ApiResponse(responseCode = "401", description = "Authentication token missing or invalid"),
            @ApiResponse(responseCode = "403", description = "Permission denied"),
            @ApiResponse(responseCode = "500", description = "Internal error processing the query")
    })
    public ResponseEntity<?> get(@RequestBody @Valid StudyHoursGetDTO studyHoursGetDTO) {
        BaseResponse response = study_HoursService.findStudyHours(studyHoursGetDTO);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleValidation(MethodArgumentNotValidException ex) {
        String requestId = null;
        Object target = ex.getBindingResult().getTarget();

        if (target instanceof StudyHoursAddDTO dto) requestId = dto.requestID();
        else if (target instanceof StudyHoursDeleteDTO dto) requestId = dto.requestID();
        else if (target instanceof StudyHoursGetDTO dto) requestId = dto.requestID();

        List<FieldError> errors = ex.getBindingResult().getFieldErrors();
        String message = errors.stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; " + System.lineSeparator()));

        if (message.isBlank()) message = "Validation error in the model";

        OperationCode code = errors.stream().anyMatch(e ->
                "NotBlank".equalsIgnoreCase(e.getCode()) || "NotNull".equalsIgnoreCase(e.getCode()))
                ? OperationCode.ARGUMENT_NullOrEmpty
                : errors.stream().anyMatch(e -> "Size".equalsIgnoreCase(e.getCode()))
                ? OperationCode.VARIABLE_MAX_CHARACTER
                : OperationCode.INVALID_RequestValue;

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ResponseFactory.custom(requestId, code, message, null));
    }
}
