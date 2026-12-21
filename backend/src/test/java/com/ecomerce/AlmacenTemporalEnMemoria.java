package com.ecomerce;

import com.ecomerce.servicios.interfaces.otros.IAlmacenTemporal;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Reemplaza a Redis en las pruebas. Recuerda la duración pero no vence nada solo. */
@Component
@Primary
public class AlmacenTemporalEnMemoria implements IAlmacenTemporal {

    final Map<String, String> valores = new HashMap<>();
    final Map<String, Duration> duraciones = new HashMap<>();

    @Override
    public void guardar(String clave, String valor, Duration duracion) {
        valores.put(clave, valor);
        duraciones.put(clave, duracion);
    }

    @Override
    public Optional<String> consumir(String clave) {
        return Optional.ofNullable(valores.remove(clave));
    }

    @Override
    public long incrementar(String clave, Duration duracion) {
        if (!valores.containsKey(clave)) {
            guardar(clave, "0", duracion);
        }
        long total = Long.parseLong(valores.get(clave)) + 1;
        valores.put(clave, Long.toString(total));
        return total;
    }

    @Override
    public void renovar(String clave, Duration duracion) {
        duraciones.put(clave, duracion);
    }

    @Override
    public void borrar(String clave) {
        valores.remove(clave);
    }
}
