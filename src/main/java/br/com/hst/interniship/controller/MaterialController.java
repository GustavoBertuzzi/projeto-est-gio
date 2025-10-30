package br.com.hst.interniship.controller;

import br.com.hst.interniship.model.dto.materialDTO.MaterialDeleteDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialGetRequestDTO;
import br.com.hst.interniship.model.dto.materialDTO.MaterialRequestDTO;
import br.com.hst.interniship.service.MaterialService;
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
@RequestMapping("/material")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @PostMapping("/insert")
    @Operation(summary = "Inserts a new material", description = "Adds a new material for a person.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Material created successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid data."),
            @ApiResponse(responseCode = "409", description = "Material already exists."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<?> insert(@RequestBody @Valid MaterialRequestDTO dto) {
        BaseResponse response = materialService.insertMaterial(dto);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @PutMapping("/update")
    @Operation(summary = "Updates material", description = "Updates data of an existing material.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Material updated successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid data."),
            @ApiResponse(responseCode = "404", description = "Material not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<?> update(@RequestBody @Valid MaterialRequestDTO dto) {
        BaseResponse response = materialService.updateMaterial(dto.person().document(), dto);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "Deletes material", description = "Deletes material based on document and code.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Material deleted successfully."),
            @ApiResponse(responseCode = "400", description = "Invalid request."),
            @ApiResponse(responseCode = "404", description = "Material not found."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<?> delete(@RequestBody @Valid MaterialDeleteDTO dto) {
        BaseResponse response = materialService.deleteMaterial(dto);
        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }

    @GetMapping("/get")
    @Operation(summary = "Retrieves materials", description = "Lists materials of a person, with optional filtering by code.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Query successful."),
            @ApiResponse(responseCode = "204", description = "No materials found."),
            @ApiResponse(responseCode = "400", description = "Invalid request."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")
    })
    public ResponseEntity<?> get(@RequestBody @Valid MaterialGetRequestDTO dto) {
        var materials = materialService.findAll(dto);

        BaseResponse response = ResponseFactory.createResponse(
                materials.isEmpty() ? OperationCode.NO_CONTENT : OperationCode.SUCCESSFUL_Operation,
                materials.isEmpty() ? "No materials found." : materials
        );

        return ResponseEntity.status(response.getHttpStatus()).body(response);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleValidation(MethodArgumentNotValidException ex) {
        String requestId = null;
        Object target = ex.getBindingResult().getTarget();

        if (target instanceof MaterialGetRequestDTO dto) requestId = dto.requestID();
        else if (target instanceof MaterialDeleteDTO dto) requestId = dto.requestID();
        else if (target instanceof MaterialRequestDTO dto) requestId = dto.requestID();

        List<FieldError> errors = ex.getBindingResult().getFieldErrors();
        String message = errors.stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("; " + System.lineSeparator()));

        if (message.isBlank()) message = "Validation error in model";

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
