package br.com.hst.interniship.service;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.model.BaseResponse;
import br.com.hst.interniship.model.Study_HoursModel;
import org.springframework.http.HttpStatus;

public class ResponseFactory {

    public static BaseResponse success(String requestId, String message, Study_HoursModel model) {
        String msg = (message != null) ? message : OperationCode.SUCCESSFUL_Operation.getDescription();
        return new BaseResponse(
                requestId,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                msg,
                model,
                HttpStatus.OK
        );
    }

    public static BaseResponse success(String requestId, Object data) {
        return new BaseResponse(
                requestId,
                OperationCode.SUCCESSFUL_Operation.getCode(),
                OperationCode.SUCCESSFUL_Operation.getDescription(),
                data,
                HttpStatus.OK
        );
    }

    public static BaseResponse error(String requestId, OperationCode code) {
        return new BaseResponse(
                requestId,
                code.getCode(),
                code.getDescription(),
                null,
                code.getHttpStatus()
        );
    }

    public static BaseResponse custom(String requestId, OperationCode code, String message, Object data) {
        String msg = (message != null) ? message : code.getDescription();
        return new BaseResponse(
                requestId,
                code.getCode(),
                msg,
                data,
                code.getHttpStatus()
        );
    }

    public static BaseResponse createResponse(OperationCode operationCode, Object data) {
        if (operationCode == null) {
            return new BaseResponse(
                    null,
                    OperationCode.INTERNAL_ServerError.getCode(),
                    "Operation code cannot be null.",
                    null,
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }

        return new BaseResponse(
                null,
                operationCode.getCode(),
                operationCode.getDescription(),
                data,
                operationCode.getHttpStatus() != null
                        ? operationCode.getHttpStatus()
                        : HttpStatus.OK
        );
    }
}
