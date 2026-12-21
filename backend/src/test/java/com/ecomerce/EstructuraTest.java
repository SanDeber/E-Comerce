package com.ecomerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecomerce.configuracion.respuesta.BaseResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.ResolvableType;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EstructuraTest {

    private static final String RUTA = "/api/ejemplos";

    @Autowired MockMvc mvc;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    RequestMappingHandlerMapping rutas;

    @Test
    void creaModificaListaYElimina() throws Exception {
        conSesion(post(RUTA), "{\"nombre\":\"Remera\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exito").value(true))
                .andExpect(jsonPath("$.mensaje").value("Ejemplo creado"))
                .andExpect(jsonPath("$.datos.nombre").value("Remera"))
                .andExpect(jsonPath("$.errores").isEmpty())
                .andExpect(jsonPath("$.fecha").isString());

        String listado =
                conSesion(get(RUTA), null)
                        .andExpect(jsonPath("$.datos.totalElementos").value(1))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        String ruta = RUTA + "/" + listado.replaceAll(".*\"id\":(\\d+).*", "$1");

        conSesion(put(ruta), "{\"nombre\":\"Camisa\"}")
                .andExpect(jsonPath("$.datos.nombre").value("Camisa"));
        conSesion(get(ruta), null).andExpect(jsonPath("$.datos.nombre").value("Camisa"));

        conSesion(delete(ruta), null).andExpect(status().isOk());
        esError(conSesion(get(ruta), null), 404);
        conSesion(get(RUTA), null).andExpect(jsonPath("$.datos.totalElementos").value(0));
    }

    @Test
    void validacionIndicaElCampo() throws Exception {
        esError(conSesion(post(RUTA), "{\"nombre\":\"\"}"), 400)
                .andExpect(jsonPath("$.errores[0].campo").value("nombre"))
                .andExpect(jsonPath("$.errores[0].mensaje").value("El nombre es obligatorio"));
    }

    @Test
    void datoRepetidoEsConflicto() throws Exception {
        conSesion(post(RUTA), "{\"nombre\":\"Gorra\"}").andExpect(status().isCreated());
        esError(conSesion(post(RUTA), "{\"nombre\":\"Gorra\"}"), 409);
    }

    @Test
    void erroresDeLaPeticionUsanElMismoFormato() throws Exception {
        esError(conSesion(get("/api/no-existe"), null), 404);
        esError(conSesion(delete(RUTA), null), 405);
        esError(conSesion(post(RUTA), "{mal"), 400);
        esError(conSesion(get(RUTA + "?tamanio=101"), null), 400);
        esError(conSesion(get(RUTA + "?pagina=-1"), null), 400);
    }

    @Test
    void errorInesperadoNoMuestraElDetalle() throws Exception {
        esError(conSesion(get(RUTA + "/falla"), null), 500)
                .andExpect(content().string(not(containsString("detalle interno"))));
    }

    @Test
    void erroresDeSeguridadUsanElMismoFormato() throws Exception {
        esError(mvc.perform(get(RUTA)), 401);
        esError(mvc.perform(get(RUTA).header("Authorization", "Bearer token-falso")), 401);
        esError(conSesion(get(RUTA + "/solo-admin"), null), 403);
    }

    @Test
    void soloAceptaLlamadasDeLaWebConfigurada() throws Exception {
        mvc.perform(preflight("http://localhost:3000"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mvc.perform(preflight("http://otro-sitio.com")).andExpect(status().isForbidden());
    }

    /** Falla si alguien agrega un endpoint que no devuelve BaseResponse. */
    @Test
    void todosLosEndpointsDevuelvenBaseResponse() {
        assertThat(rutas.getHandlerMethods().values())
                .filteredOn(m -> m.getBeanType().getPackageName().startsWith("com.ecomerce"))
                .isNotEmpty()
                .allSatisfy(
                        m -> {
                            ResolvableType tipo = ResolvableType.forMethodReturnType(m.getMethod());
                            if (tipo.toClass() == ResponseEntity.class) {
                                tipo = tipo.getGeneric(0);
                            }
                            assertThat(tipo.toClass()).as(m.toString()).isEqualTo(BaseResponse.class);
                        });
    }

    private ResultActions conSesion(MockHttpServletRequestBuilder peticion, String json)
            throws Exception {
        if (json != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(peticion.with(jwt()));
    }

    private static MockHttpServletRequestBuilder preflight(String origen) {
        return options(RUTA)
                .header("Origin", origen)
                .header("Access-Control-Request-Method", "GET");
    }

    private static ResultActions esError(ResultActions resultado, int estado) throws Exception {
        return resultado
                .andExpect(status().is(estado))
                .andExpect(jsonPath("$.exito").value(false))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andExpect(jsonPath("$.datos").isEmpty());
    }
}
