package com.ecomerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecomerce.repositorios.GrupoVariantesRepositorio;
import com.ecomerce.repositorios.ProductoRepositorio;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/** KAN-9 (crear), KAN-10 (eliminar) y KAN-11 (modificar). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductoTest {

    private static final String RUTA = "/api/admin/productos";
    private static final String CATEGORIAS = "/api/admin/categorias";
    private static final byte[] PNG =
            "\u0089PNG\r\n\u001A\ncontenido".getBytes(StandardCharsets.ISO_8859_1);

    @Autowired MockMvc mvc;
    @Autowired ProductoRepositorio productos;
    @Autowired GrupoVariantesRepositorio grupos;
    @Autowired EntityManager em;

    private String imagen;
    private long categoria;

    @BeforeEach
    void subirImagen() throws Exception {
        String json =
                subir(PNG).andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString();
        imagen = JsonPath.read(json, "$.datos.referencia");
        categoria = crearCategoria("Remeras");
    }

    @Test
    void administraCategorias() throws Exception {
        admin(post(CATEGORIAS), "{\"nombre\":\" remeras \"}").andExpect(status().isConflict());
        admin(post(CATEGORIAS), "{\"nombre\":\" \"}").andExpect(status().isBadRequest());
        long gorras = crearCategoria("Gorras");
        admin(put(CATEGORIAS + "/" + gorras), "{\"nombre\":\"Remeras\"}")
                .andExpect(status().isConflict());
        admin(put(CATEGORIAS + "/" + gorras), "{\"nombre\":\"GORRAS\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos.nombre").value("GORRAS"));
        admin(get(CATEGORIAS), null).andExpect(jsonPath("$.datos.totalElementos").value(2));

        // No se puede eliminar mientras tenga productos.
        long id = crear("Negro", "\"stock\":1");
        admin(delete(CATEGORIAS + "/" + categoria), null).andExpect(status().isConflict());
        long remeras = categoria;
        categoria = gorras;
        admin(put(RUTA + "/" + id), producto("Negro", "\"stock\":1")).andExpect(status().isOk());
        leer(id).andExpect(jsonPath("$.datos.categoria.nombre").value("GORRAS"));
        admin(delete(CATEGORIAS + "/" + remeras), null).andExpect(status().isOk());

        // Una eliminada no se puede usar, pero su nombre queda libre.
        categoria = remeras;
        admin(post(RUTA), producto("Rojo", "\"stock\":1")).andExpect(status().isNotFound());
        crearCategoria("Remeras");
    }

    @Test
    void creaUnProductoConTodosSusDatos() throws Exception {
        admin(post(RUTA), producto("Negro", "\"talles\":[{\"talle\":\" m \",\"stock\":3},"
                        + "{\"talle\":\"L\",\"stock\":0}],\"stockMinimo\":2,\"descripcion\":\"Lisa\""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.datos.nombre").value("Remera"))
                .andExpect(jsonPath("$.datos.precio").value(15000.5))
                .andExpect(jsonPath("$.datos.sexo").value("UNISEX"))
                .andExpect(jsonPath("$.datos.descripcion").value("Lisa"))
                .andExpect(jsonPath("$.datos.categoria.nombre").value("Remeras"))
                .andExpect(jsonPath("$.datos.talles[0].talle").value("M"))
                .andExpect(jsonPath("$.datos.talles[0].stock").value(3))
                .andExpect(jsonPath("$.datos.stock").value(3))
                .andExpect(jsonPath("$.datos.stockMinimo").value(2))
                .andExpect(jsonPath("$.datos.imagenes[0].url")
                        .value("http://localhost:8080/imagenes/" + imagen))
                .andExpect(jsonPath("$.datos.variantes").isEmpty());
    }

    @Test
    void rechazaProductosIncompletosOContradictorios() throws Exception {
        admin(post(RUTA), "{}")
                .andExpect(status().isBadRequest())
                // nombre, precio, color, sexo, categoría e imágenes
                .andExpect(jsonPath("$.errores", hasSize(6)));
        esInvalido("\"stockMinimo\":1");
        esInvalido("\"stock\":-1");
        esInvalido("\"stock\":1,\"talles\":[{\"talle\":\"M\",\"stock\":1}]");
        esInvalido("\"talles\":[{\"talle\":\"M\",\"stock\":1},{\"talle\":\"m\",\"stock\":1}]");
        esInvalido("\"talles\":[{\"talle\":\"M\"}]");
        String propia = imagen;
        for (String falsa : new String[] {"no-existe.png", "../../pom.xml"}) {
            imagen = falsa;
            esInvalido("\"stock\":1");
        }
        imagen = propia;
        admin(post(RUTA), producto("Rojo", "\"stock\":1,\"variantes\":[999999]"))
                .andExpect(status().isNotFound());
    }

    @Test
    void modificaTodosLosDatos() throws Exception {
        long id = crear("Negro", "\"talles\":[{\"talle\":\"S\",\"stock\":1},{\"talle\":\"M\",\"stock\":2}]");
        String json =
                subir(PNG).andReturn().getResponse().getContentAsString();
        String otra = JsonPath.read(json, "$.datos.referencia");

        admin(put(RUTA + "/" + id),
                        "{\"nombre\":\"Camisa\",\"precio\":20,\"color\":\"Azul\",\"sexo\":\"MUJER\","
                                + "\"categoriaId\":" + categoria + ","
                                + "\"imagenes\":[\"" + otra + "\",\"" + imagen + "\"],"
                                + "\"talles\":[{\"talle\":\"M\",\"stock\":9},{\"talle\":\"XL\",\"stock\":4}]}")
                .andExpect(status().isOk());

        leer(id)
                .andExpect(jsonPath("$.datos.nombre").value("Camisa"))
                .andExpect(jsonPath("$.datos.precio").value(20))
                .andExpect(jsonPath("$.datos.color").value("Azul"))
                .andExpect(jsonPath("$.datos.sexo").value("MUJER"))
                .andExpect(jsonPath("$.datos.imagenes[*].referencia", contains(otra, imagen)))
                .andExpect(jsonPath("$.datos.talles[*].talle", contains("M", "XL")))
                .andExpect(jsonPath("$.datos.stock").value(13));

        // De tener talles a no tenerlos.
        admin(put(RUTA + "/" + id), producto("Azul", "\"stock\":7"));
        leer(id)
                .andExpect(jsonPath("$.datos.talles").isEmpty())
                .andExpect(jsonPath("$.datos.stock").value(7));
        admin(put(RUTA + "/999999"), producto("Azul", "\"stock\":7"))
                .andExpect(status().isNotFound());
    }

    @Test
    void elAdministradorEligeLosDestacados() throws Exception {
        long id = crear("Negro", "\"stock\":1");
        leer(id).andExpect(jsonPath("$.datos.destacado").value(false));

        admin(put(RUTA + "/" + id), producto("Negro", "\"stock\":1,\"destacado\":true"))
                .andExpect(status().isOk());
        leer(id).andExpect(jsonPath("$.datos.destacado").value(true));

        long otro = crear("Rojo", "\"stock\":1,\"destacado\":true");
        leer(otro).andExpect(jsonPath("$.datos.destacado").value(true));
    }

    @Test
    void lasVariantesSeVenDesdeTodosLosColores() throws Exception {
        long negra = crear("Negro", "\"stock\":1");
        long blanca = crear("Blanco", "\"stock\":0,\"variantes\":[" + negra + "]");
        // Indicar un solo color alcanza para entrar al grupo entero.
        long roja = crear("Rojo", "\"stock\":5,\"variantes\":[" + negra + "]");

        variantesDe(negra, blanca, roja);
        variantesDe(blanca, negra, roja);
        variantesDe(roja, negra, blanca);
        leer(roja)
                .andExpect(jsonPath("$.datos.variantes[1].color").value("Blanco"))
                .andExpect(jsonPath("$.datos.variantes[1].stock").value(0));
        assertThat(grupos.count()).isEqualTo(1);
    }

    @Test
    void modificarCambiaElGrupoDeVariantes() throws Exception {
        long negra = crear("Negro", "\"stock\":1");
        long blanca = crear("Blanco", "\"stock\":1,\"variantes\":[" + negra + "]");
        long roja = crear("Rojo", "\"stock\":1,\"variantes\":[" + negra + "]");
        long verde = crear("Verde", "\"stock\":1");
        long azul = crear("Azul", "\"stock\":1,\"variantes\":[" + verde + "]");

        // Saca la blanca y une el otro grupo.
        admin(put(RUTA + "/" + negra),
                        producto("Negro", "\"stock\":1,\"variantes\":[" + roja + "," + azul + "]"))
                .andExpect(status().isOk());
        variantesDe(negra, roja, verde, azul);
        variantesDe(blanca);
        variantesDe(verde, negra, roja, azul);
        assertThat(grupos.count()).isEqualTo(1);

        // Sin variantes el grupo desaparece.
        admin(put(RUTA + "/" + negra), producto("Negro", "\"stock\":1"));
        variantesDe(negra);
        variantesDe(verde);
        assertThat(grupos.count()).isZero();

        admin(put(RUTA + "/" + negra),
                        producto("Negro", "\"stock\":1,\"variantes\":[" + negra + "]"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void eliminarPideDosPasosYNoBorraElRegistro() throws Exception {
        long id = crear("Negro", "\"stock\":1");
        long otro = crear("Blanco", "\"stock\":1,\"variantes\":[" + id + "]");

        admin(delete(RUTA + "/" + id), null).andExpect(status().isBadRequest());
        admin(delete(RUTA + "/" + id + "?codigo=inventado"), null)
                .andExpect(status().isBadRequest());
        String codigo = pedirCodigo(id);
        // El código de un producto no sirve para otro.
        admin(delete(RUTA + "/" + otro + "?codigo=" + codigo), null)
                .andExpect(status().isBadRequest());
        leer(id).andExpect(status().isOk());

        admin(delete(RUTA + "/" + id + "?codigo=" + codigo), null).andExpect(status().isOk());

        leer(id).andExpect(status().isNotFound());
        variantesDe(otro);
        admin(get(RUTA), null).andExpect(jsonPath("$.datos.totalElementos").value(1));
        assertThat(productos.findById(id).orElseThrow().isEliminado()).isTrue();
        admin(post(RUTA + "/" + id + "/eliminacion"), null).andExpect(status().isNotFound());
    }

    @Test
    void soloAceptaImagenesDeVerdad() throws Exception {
        subir("<script>alert(1)</script>".getBytes()).andExpect(status().isBadRequest());
        subir(new byte[0]).andExpect(status().isBadRequest());

        mvc.perform(get("/imagenes/" + imagen))
                .andExpect(status().isOk())
                .andExpect(content().bytes(PNG));
        mvc.perform(get("/imagenes/..%2F..%2Fpom.xml")).andExpect(status().is4xxClientError());
    }

    @Test
    void soloElAdminAdministraProductos() throws Exception {
        mvc.perform(get(RUTA)).andExpect(status().isUnauthorized());
        for (AbstractMockHttpServletRequestBuilder<?> peticion :
                new AbstractMockHttpServletRequestBuilder<?>[] {
                    get(CATEGORIAS), get(RUTA), get(RUTA + "/1"), post(RUTA + "/1/eliminacion"),
                    delete(RUTA + "/1?codigo=x"),
                    multipart("/api/imagenes").file(new MockMultipartFile("archivo", PNG)),
                    post(RUTA).contentType(MediaType.APPLICATION_JSON)
                            .content(producto("Negro", "\"stock\":1"))
                }) {
            mvc.perform(peticion.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                    .andExpect(status().isForbidden());
        }
    }

    private void esInvalido(String extra) throws Exception {
        admin(post(RUTA), producto("Negro", extra)).andExpect(status().isBadRequest());
    }

    private String producto(String color, String extra) {
        return ("{\"nombre\":\"Remera\",\"precio\":15000.50,\"color\":\"%s\",\"sexo\":\"UNISEX\","
                        + "\"categoriaId\":%d,\"imagenes\":[\"%s\"],%s}")
                .formatted(color, categoria, imagen, extra);
    }

    private long crear(String color, String extra) throws Exception {
        String json =
                admin(post(RUTA), producto(color, extra))
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.datos.id")).longValue();
    }

    private long crearCategoria(String nombre) throws Exception {
        String json =
                admin(post(CATEGORIAS), "{\"nombre\":\"" + nombre + "\"}")
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.datos.id")).longValue();
    }

    private String pedirCodigo(long id) throws Exception {
        return JsonPath.read(
                admin(post(RUTA + "/" + id + "/eliminacion"), null)
                        .andExpect(status().isOk())
                        .andReturn().getResponse().getContentAsString(),
                "$.datos.codigo");
    }

    /** Lee desde la base y no desde lo que quedó en memoria. */
    private ResultActions leer(long id) throws Exception {
        em.flush();
        em.clear();
        return admin(get(RUTA + "/" + id), null);
    }

    private void variantesDe(long id, long... esperadas) throws Exception {
        String json = leer(id).andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<java.util.List<Number>>read(json, "$.datos.variantes[*].id"))
                .extracting(Number::longValue)
                .containsExactlyElementsOf(java.util.Arrays.stream(esperadas).boxed().toList());
    }

    private ResultActions subir(byte[] contenido) throws Exception {
        return admin(
                multipart("/api/imagenes").file(new MockMultipartFile("archivo", contenido)), null);
    }

    private ResultActions admin(AbstractMockHttpServletRequestBuilder<?> peticion, String json)
            throws Exception {
        if (json != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(
                peticion.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    }
}
