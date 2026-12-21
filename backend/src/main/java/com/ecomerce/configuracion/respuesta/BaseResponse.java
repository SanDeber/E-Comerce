package com.ecomerce.configuracion.respuesta;

import java.time.Instant;
import java.util.List;

/**
 * Formato único de todas las respuestas de la API, salgan bien o mal.
 *
 * @param datos resultado de la petición; null si hubo un error
 * @param errores detalle por campo cuando falla una validación; vacío en los demás casos
 */
public record BaseResponse<T>(
        boolean exito, String mensaje, T datos, List<ErrorCampo> errores, Instant fecha) {

    public record ErrorCampo(String campo, String mensaje) {}

    public static <T> BaseResponse<T> ok(String mensaje, T datos) {
        return new BaseResponse<>(true, mensaje, datos, List.of(), Instant.now());
    }

    public static BaseResponse<Void> error(String mensaje) {
        return error(mensaje, List.of());
    }

    public static BaseResponse<Void> error(String mensaje, List<ErrorCampo> errores) {
        return new BaseResponse<>(false, mensaje, null, errores, Instant.now());
    }
}
