package com.ecomerce.servicios.implementaciones.otros;

import com.ecomerce.servicios.interfaces.otros.IAlmacenTemporal;
import java.time.Duration;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class AlmacenTemporalRedis implements IAlmacenTemporal {

    private final StringRedisTemplate redis;

    public AlmacenTemporalRedis(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void guardar(String clave, String valor, Duration duracion) {
        redis.opsForValue().set(clave, valor, duracion);
    }

    @Override
    public Optional<String> consumir(String clave) {
        return Optional.ofNullable(redis.opsForValue().getAndDelete(clave));
    }

    @Override
    public long incrementar(String clave, Duration duracion) {
        redis.opsForValue().setIfAbsent(clave, "0", duracion);
        return redis.opsForValue().increment(clave);
    }

    @Override
    public void renovar(String clave, Duration duracion) {
        redis.expire(clave, duracion);
    }

    @Override
    public void borrar(String clave) {
        redis.delete(clave);
    }
}
