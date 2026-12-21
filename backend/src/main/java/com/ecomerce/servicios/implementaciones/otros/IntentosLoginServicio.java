package com.ecomerce.servicios.implementaciones.otros;

import com.ecomerce.configuracion.errores.personalizados.DemasiadosIntentosException;
import com.ecomerce.configuracion.seguridad.SeguridadPropiedades;
import com.ecomerce.servicios.interfaces.otros.IAlmacenTemporal;
import com.ecomerce.servicios.interfaces.otros.IIntentosLoginServicio;
import org.springframework.stereotype.Service;

@Service
public class IntentosLoginServicio implements IIntentosLoginServicio {

    private static final String PREFIJO = "login:intentos:";

    private final IAlmacenTemporal almacen;
    private final SeguridadPropiedades propiedades;

    public IntentosLoginServicio(IAlmacenTemporal almacen, SeguridadPropiedades propiedades) {
        this.almacen = almacen;
        this.propiedades = propiedades;
    }

    /**
     * Cuenta antes de revisar la contraseña. Si contara después, muchas peticiones al mismo
     * tiempo podrían pasar todas antes del bloqueo.
     */
    @Override
    public void registrarIntento(String email) {
        String clave = PREFIJO + email;
        long intentos = almacen.incrementar(clave, propiedades.duracionBloqueo());
        if (intentos == propiedades.intentosMaximos()) {
            // El bloqueo dura completo desde el último intento permitido.
            almacen.renovar(clave, propiedades.duracionBloqueo());
        }
        if (intentos > propiedades.intentosMaximos()) {
            throw new DemasiadosIntentosException(
                    "Demasiados intentos fallidos. Probá de nuevo en unos minutos");
        }
    }

    @Override
    public void reiniciar(String email) {
        almacen.borrar(PREFIJO + email);
    }
}
