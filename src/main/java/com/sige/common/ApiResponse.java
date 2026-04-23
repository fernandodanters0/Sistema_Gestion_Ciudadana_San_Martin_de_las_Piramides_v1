package com.sige.common;

import java.util.Map;

public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private Map<String, String> errores;

    private ApiResponse(boolean success, String message, T data,
                        Map<String, String> errores) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errores = errores;
    }

    // Respuesta exitosa con datos
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, null);
    }

    // Respuesta de error simple
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, null);
    }

    // Respuesta de error con detalle de campos (validaciones)
    public static <T> ApiResponse<T> errorValidacion(
            String message, Map<String, String> errores) {
        return new ApiResponse<>(false, message, null, errores);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}