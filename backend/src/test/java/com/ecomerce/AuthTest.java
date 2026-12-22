package com.ecomerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecomerce.modelos.Rol;
import com.ecomerce.modelos.Usuario;
import com.ecomerce.repositorios.UsuarioRepositorio;
import com.jayway.jsonpath.JsonPath;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/** KAN-18 (registro) y KAN-19 (login). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthTest {

    private static final String CLAVE = "clave-segura";

    @Autowired MockMvc mvc;
    @Autowired UsuarioRepositorio usuarios;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtDecoder decoder;
    @Autowired AlmacenTemporalEnMemoria almacen;

    @BeforeEach
    void limpiar() {
        almacen.valores.clear();
    }

    @Test
    void registroCreaUnClienteConLaContraseniaHasheada() throws Exception {
        String json =
                enviar("registro", "Ana@Mail.com", CLAVE)
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.datos.email").value("ana@mail.com"))
                        .andExpect(jsonPath("$.datos.rol").value("CLIENTE"))
                        .andReturn().getResponse().getContentAsString();

        Usuario usuario = usuarios.findByEmailAndEliminadoFalse("ana@mail.com").orElseThrow();
        assertThat(usuario.getContrasenia()).doesNotContain(CLAVE);
        assertThat(encoder.matches(CLAVE, usuario.getContrasenia())).isTrue();

        var token = decoder.decode(JsonPath.read(json, "$.datos.token"));
        assertThat(token.getSubject()).isEqualTo(usuario.getId().toString());
        assertThat(Duration.between(token.getIssuedAt(), token.getExpiresAt()))
                .isEqualTo(Duration.ofHours(24));
        assertThat(almacen.duraciones.values()).contains(Duration.ofDays(7));
        assertThat(Instant.parse(JsonPath.read(json, "$.datos.refreshTokenVence")))
                .isAfter(Instant.now().plus(Duration.ofDays(6)));
        assertThat(almacen.valores.toString())
                .doesNotContain(JsonPath.<String>read(json, "$.datos.refreshToken"));
    }

    @Test
    void registroRechazaDatosInvalidosYMailsRepetidos() throws Exception {
        enviar("registro", "no-es-mail", CLAVE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("email"));
        enviar("registro", "ana@mail.com", "corta")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("contrasenia"));
        enviar("registro", "ana@mail.com", "ñ".repeat(40)).andExpect(status().isBadRequest());

        enviar("registro", "ana@mail.com", CLAVE).andExpect(status().isCreated());
        enviar("registro", "ANA@mail.com", CLAVE).andExpect(status().isConflict());
    }

    @Test
    void loginConDatosIncorrectosNoRevelaSiLaCuentaExiste() throws Exception {
        enviar("registro", "ana@mail.com", CLAVE);
        enviar("login", "ana@mail.com", CLAVE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos.token").isNotEmpty());

        String mensaje = "Mail o contraseña incorrectos";
        enviar("login", "ana@mail.com", "otra-clave")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value(mensaje));
        enviar("login", "nadie@mail.com", CLAVE)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value(mensaje));
    }

    @Test
    void cincoFallosBloqueanElLoginAunqueLuegoAcierte() throws Exception {
        enviar("registro", "ana@mail.com", CLAVE);
        for (int i = 0; i < 5; i++) {
            enviar("login", "ana@mail.com", "otra-clave").andExpect(status().isUnauthorized());
        }
        enviar("login", "ANA@mail.com", CLAVE).andExpect(status().isTooManyRequests());
        assertThat(almacen.duraciones.get("login:intentos:ana@mail.com"))
                .isEqualTo(Duration.ofMinutes(15));

        // Otra cuenta no queda afectada.
        enviar("registro", "beto@mail.com", CLAVE);
        enviar("login", "beto@mail.com", CLAVE).andExpect(status().isOk());
    }

    @Test
    void ingresarBienVuelveLaCuentaDeFallosACero() throws Exception {
        enviar("registro", "ana@mail.com", CLAVE);
        for (int vuelta = 0; vuelta < 2; vuelta++) {
            for (int i = 0; i < 4; i++) {
                enviar("login", "ana@mail.com", "otra-clave").andExpect(status().isUnauthorized());
            }
            enviar("login", "ana@mail.com", CLAVE).andExpect(status().isOk());
        }
    }

    @Test
    void elRefreshTokenSirveUnaSolaVez() throws Exception {
        String json =
                enviar("registro", "ana@mail.com", CLAVE)
                        .andReturn().getResponse().getContentAsString();
        String refresh = JsonPath.read(json, "$.datos.refreshToken");

        renovar(refresh)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos.token").isNotEmpty());
        renovar(refresh).andExpect(status().isUnauthorized());
        renovar("inventado").andExpect(status().isUnauthorized());
    }

    @Test
    void elTokenAbreSoloLoQueCorrespondeAlRol() throws Exception {
        enviar("registro", "ana@mail.com", CLAVE);
        usuarios.save(new Usuario("jefe@mail.com", encoder.encode(CLAVE), Rol.ADMIN));

        entrarAProductos("ana@mail.com").andExpect(status().isForbidden());
        entrarAProductos("jefe@mail.com").andExpect(status().isOk());
    }

    private ResultActions entrarAProductos(String email) throws Exception {
        String json = enviar("login", email, CLAVE).andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.datos.token");
        return mvc.perform(
                get("/api/admin/productos").header("Authorization", "Bearer " + token));
    }

    private ResultActions enviar(String ruta, String email, String contrasenia) throws Exception {
        return json(
                ruta,
                "{\"email\":\"%s\",\"contrasenia\":\"%s\"}".formatted(email, contrasenia));
    }

    private ResultActions renovar(String refreshToken) throws Exception {
        return json("refresh", "{\"refreshToken\":\"%s\"}".formatted(refreshToken));
    }

    private ResultActions json(String ruta, String cuerpo) throws Exception {
        return mvc.perform(
                post("/api/auth/" + ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }
}
