package br.com.hst.interniship.OperationCode;

import org.springframework.http.HttpStatus;

public enum OperationCode {

    SUCCESSFUL_Operation("00", "Operation Successful", HttpStatus.OK),
    INVALID_Credentials("10", "Invalid Credentials", HttpStatus.UNAUTHORIZED),
    LOGIN_AlreadyExists("11", "Login already at database", HttpStatus.BAD_REQUEST),
    LOGIN_NotFound("12", "Login not found at database", HttpStatus.BAD_REQUEST),
    ACCESS_Denied("13", "Access Denied", HttpStatus.BAD_REQUEST),
    INVALID_RequestValue("20", "Invalid Request Value", HttpStatus.BAD_REQUEST),
    PERSON_AlreadyExists("31", "Person already at database", HttpStatus.BAD_REQUEST),
    PERSON_NotFound("32", "Person not found at database", HttpStatus.BAD_REQUEST),
    ARGUMENT_NullOrEmpty("33", "Field cannot be null ", HttpStatus.BAD_REQUEST),
    MATERIAL_AlreadyExists("41", "Material already related to this Person", HttpStatus.UNAUTHORIZED),
    MATERIAL_NotFound("42", "Material not found at database", HttpStatus.NOT_FOUND),
    MATERIAL_StillRelated("43", "There are still materials related to this person, " +
            "delete then before trying this", HttpStatus.BAD_REQUEST),
    PERSON_HAS_MATERIAL("44", "Cannot delete person with registered materials", HttpStatus.BAD_REQUEST),
    HOURS_StillRelated("50", "There are still hours related to this material/person, " +
            "delete then before trying this", HttpStatus.BAD_REQUEST),
    HOURS_NotFound("51", "No study hours found for the provided parameters", HttpStatus.NOT_FOUND),
    INTERNAL_ServerError("99", "Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR),
    HOURS_MAX_RANGE("98", "the maximum number of hours has been added", HttpStatus.BAD_REQUEST),
    VARIABLE_MAX_CHARACTER("100", "the maximum number of character has been used", HttpStatus.BAD_REQUEST);

    public static OperationCode PERSON_HasRelatedMaterials;
    private final String code;
    private final String description;
    private final HttpStatus httpStatus;

    OperationCode(String code, String description, HttpStatus httpStatus) {
        this.code = code;
        this.description = description;
        this.httpStatus = httpStatus;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
