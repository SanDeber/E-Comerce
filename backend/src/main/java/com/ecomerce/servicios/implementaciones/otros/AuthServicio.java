package com.ecomerce.servicios.implementaciones.otros;

import com.ecomerce.configuracion.errores.personalizados.ConflictoException;
import com.ecomerce.configuracion.errores.personalizados.NoAutenticadoException;
import com.ecomerce.configuracion.errores.personalizados.SolicitudInvalidaException;
import com.ecomerce.dtos.request.LoginRequest;
import com.ecomerce.dtos.request.RefreshRequest;
import com.ecomerce.dtos.request.RegistroRequest;
import com.ecomerce.dtos.response.SesionResponse;
import com.ecomerce.modelos.Rol;
import com.ecomerce.modelos.Usuario;
import com.ecomerce.repositorios.UsuarioRepositorio;
import com.ecomerce.servicios.interfaces.otros.IAuthServicio;
import com.ecomerce.servicios.interfaces.otros.IIntentosLoginServicio;
import com.ecomerce.servicios.interfaces.otros.ITokenServicio;
import com.ecomerce.utilidades.TextoUtil;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServicio implements IAuthServicio {

    /** Límite de bcrypt. Una letra con tilde o un emoji ocupan más de un byte. */
    private static final int BYTES_MAXIMOS = 72;

    private final UsuarioRepositorio usuarios;
    private final PasswordEncoder encoder;
    private final ITokenServicio tokens;
    private final IIntentosLoginServicio intentos;

    public AuthServicio(
            UsuarioRepositorio usuarios,
            PasswordEncoder encoder,
            ITokenServicio tokens,
            IIntentosLoginServicio intentos) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.tokens = tokens;
        this.intentos = intentos;
    }

    @Override
    public SesionResponse registrar(RegistroRequest request) {
        String email = TextoUtil.normalizarEmail(request.email());
        if (request.contrasenia().getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS) {
            throw new SolicitudInvalidaException("La contraseña es demasiado larga");
        }
        if (usuarios.existsByEmail(email)) {
            throw new ConflictoException("Ese mail ya está registrado");
        }
        Usuario usuario =
                usuarios.save(
                        new Usuario(email, encoder.encode(request.contrasenia()), Rol.CLIENTE));
        return tokens.crearSesion(usuario);
    }

    @Override
    public SesionResponse iniciarSesion(LoginRequest request) {
        String email = TextoUtil.normalizarEmail(request.email());
        intentos.registrarIntento(email);
        // El mismo mensaje en los dos casos, para no revelar qué mails tienen cuenta.
        Usuario usuario =
                usuarios.findByEmailAndEliminadoFalse(email)
                        .filter(u -> encoder.matches(request.contrasenia(), u.getContrasenia()))
                        .orElseThrow(
                                () -> new NoAutenticadoException("Mail o contraseña incorrectos"));
        intentos.reiniciar(email);
        return tokens.crearSesion(usuario);
    }

    @Override
    public SesionResponse renovar(RefreshRequest request) {
        return tokens.consumirRefreshToken(request.refreshToken())
                .flatMap(usuarios::findByIdAndEliminadoFalse)
                .map(tokens::crearSesion)
                .orElseThrow(
                        () ->
                                new NoAutenticadoException(
                                        "La sesión venció. Iniciá sesión de nuevo"));
    }
}
