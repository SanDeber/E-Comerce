package com.ecomerce.configuracion.seguridad;

import com.ecomerce.modelos.Rol;
import com.ecomerce.modelos.Usuario;
import com.ecomerce.repositorios.UsuarioRepositorio;
import com.ecomerce.utilidades.TextoUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea la cuenta de administrador al iniciar, con ADMIN_EMAIL y ADMIN_PASSWORD. El registro
 * público solo crea clientes. Si la cuenta ya existe no la toca.
 */
@Component
public class AdminInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicial.class);

    private final UsuarioRepositorio usuarios;
    private final PasswordEncoder encoder;
    private final String email;
    private final String contrasenia;

    public AdminInicial(
            UsuarioRepositorio usuarios,
            PasswordEncoder encoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.contrasenia:}") String contrasenia) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.email = TextoUtil.normalizarEmail(email);
        this.contrasenia = contrasenia;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isEmpty()) {
            return;
        }
        var existente = usuarios.findByEmailAndEliminadoFalse(email);
        if (existente.isPresent()) {
            if (existente.get().getRol() != Rol.ADMIN) {
                log.warn("ADMIN_EMAIL ya está registrado como cliente. Usá otro mail");
            }
            return;
        }
        if (contrasenia.length() < 8) {
            throw new IllegalStateException("ADMIN_PASSWORD debe tener 8 caracteres o más");
        }
        usuarios.save(new Usuario(email, encoder.encode(contrasenia), Rol.ADMIN));
        log.info("Cuenta de administrador creada");
    }
}
