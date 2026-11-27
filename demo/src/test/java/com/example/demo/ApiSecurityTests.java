package com.example.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.model.AppUser;
import com.example.demo.repo.appUserRepo;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSecurityTests {

    private static final String PRODUCTO = """
            {"nombre":"Leche","descripcion":"Entera","lote":"A1","precioUnitario":20,"fechaCaducidad":"2027-01-01"}
            """;
    private static final String COMENTARIO = """
            {"username":"ana","comentario_corto":"Bueno","estrellas":5}
            """;

    @Autowired
    MockMvc mvc;

    @Autowired
    appUserRepo users;

    @Test
    void lecturasPublicas() throws Exception {
        for (String ruta : new String[] {"/productos", "/comentarios", "/categorias", "/imagenes"}) {
            mvc.perform(get(ruta)).andExpect(status().isOk());
        }
        mvc.perform(get("/producto/no-existe")).andExpect(status().isNotFound());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    @Test
    void permisosPorRol() throws Exception {
        String nombre = "user-" + UUID.randomUUID();
        String cuenta = "{\"username\":\"" + nombre + "\",\"password\":\"clave-segura-123\"}";
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(cuenta))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"));

        mvc.perform(post("/producto").contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isUnauthorized());

        String token = login(cuenta);
        mvc.perform(post("/producto").header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isForbidden());
        mvc.perform(post("/comentario").header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON).content(COMENTARIO))
                .andExpect(status().isCreated());
        mvc.perform(post("/comentario").header(HttpHeaders.AUTHORIZATION, token)
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        AppUser admin = users.findByUsername(nombre).orElseThrow();
        admin.setRole("ADMIN");
        users.save(admin);
        String tokenAdmin = login(cuenta);

        String creado = mvc.perform(post("/producto").header(HttpHeaders.AUTHORIZATION, tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(creado, "$.id");

        mvc.perform(patch("/producto/" + id).header(HttpHeaders.AUTHORIZATION, tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"Nuevo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nuevo"))
                .andExpect(jsonPath("$.lote").value("A1"));
    }

    @Test
    void tokenInvalido() throws Exception {
        mvc.perform(post("/comentario").header(HttpHeaders.AUTHORIZATION, "Bearer malo")
                .contentType(MediaType.APPLICATION_JSON).content(COMENTARIO))
                .andExpect(status().isUnauthorized());
    }

    private String login(String cuenta) throws Exception {
        String respuesta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuenta))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(respuesta, "$.accessToken");
    }
}
