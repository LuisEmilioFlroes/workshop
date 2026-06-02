package com.ejemplo.demo.api.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private long categoriaId;

    @BeforeEach
    void crearCategoriaBase() throws Exception {
        String result = mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Categoria Base\",\"descripcion\":\"Para tests\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        categoriaId = Long.parseLong(result.replaceAll(".*\"id\":(\\d+).*", "$1"));
    }

    @Test
    @DisplayName("Debe crear producto correctamente y retornar 201")
    void debeCrearProductoCorrectamente() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(
                                "{\"nombre\":\"Coca Cola\",\"descripcion\":\"500ml\",\"precio\":5.50,\"categoriaId\":%d}",
                                categoriaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Coca Cola"))
                .andExpect(jsonPath("$.categoriaId").value(categoriaId));
    }

    @Test
    @DisplayName("Debe retornar 400 cuando datos de producto son invalidos")
    void debeRetornar400CuandoDatosInvalidos() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"precio\":-1,\"categoriaId\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("Debe retornar 404 cuando producto no existe")
    void debeRetornar404CuandoProductoNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/productos/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("Debe retornar 404 cuando la categoria del producto no existe")
    void debeRetornar404CuandoCategoriaNoExiste() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Producto\",\"precio\":10.00,\"categoriaId\":99999}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("Debe eliminar producto existente y retornar 204")
    void debeEliminarProducto() throws Exception {
        String result = mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(
                                "{\"nombre\":\"Producto Temporal\",\"precio\":1.00,\"categoriaId\":%d}",
                                categoriaId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = Long.parseLong(result.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mockMvc.perform(delete("/api/v1/productos/" + id))
                .andExpect(status().isNoContent());
    }
}
