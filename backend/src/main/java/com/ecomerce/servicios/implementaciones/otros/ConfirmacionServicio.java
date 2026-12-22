package com.ecomerce.servicios.implementaciones.otros;

import com.ecomerce.configuracion.errores.personalizados.SolicitudInvalidaException;
import com.ecomerce.dtos.response.ConfirmacionResponse;
import com.ecomerce.servicios.interfaces.otros.IAlmacenTemporal;
import com.ecomerce.servicios.interfaces.otros.IConfirmacionServicio;
import com.ecomerce.utilidades.TokenUtil;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class ConfirmacionServicio implements IConfirmacionServicio {

    private static final Duration DURACION = Duration.ofMinutes(5);

    private final IAlmacenTemporal almacen;

    public ConfirmacionServicio(IAlmacenTemporal almacen) {
        this.almacen = almacen;
    }

    @Override
    public ConfirmacionResponse pedir(String accion) {
        String codigo = TokenUtil.generar();
        almacen.guardar(clave(accion, codigo), "", DURACION);
        return new ConfirmacionResponse(codigo, Instant.now().plus(DURACION));
    }

    @Override
    public void validar(String accion, String codigo) {
        if (almacen.consumir(clave(accion, codigo)).isEmpty()) {
            throw new SolicitudInvalidaException(
                    "La confirmación no es válida o venció. Pedila de nuevo");
        }
    }

    private static String clave(String accion, String codigo) {
        return "confirmacion:" + accion + ":" + TokenUtil.hash(codigo);
    }
}
