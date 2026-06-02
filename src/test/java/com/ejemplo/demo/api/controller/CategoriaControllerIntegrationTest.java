package com.ejemplo.demo.api.controller;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoriaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Debe crear categoria correctamente y retornar 201")
    void debeCrearCategoriaCorrectamente() throws Exception {
        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Bebidas\",\"descripcion\":\"Gaseosas y jugos\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Bebidas"));
    }

    @Test
    @DisplayName("Debe retornar 400 cuando el nombre esta vacio")
    void debeRetornar400CuandoNombreVacio() throws Exception {
        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("Debe retornar 404 cuando la categoria no existe")
    void debeRetornar404CuandoCategoriaNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/categorias/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("Debe listar categorias con paginacion")
    void debeListarCategorias() throws Exception {
        // Crear una primero
        mockMvc.perform(post("/api/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Lacteos\",\"descripcion\":\"Leche y quesos\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("Debe actualizar categoria existente")
    void debeActualizarCategoria() throws Exception {
        // Crear
        String createResult = mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Snacks\",\"descripcion\":\"Papas y galletas\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Extraer id del JSON retornado
        long id = Long.parseLong(createResult.replaceAll(".*\"id\":(\\d+).*", "$1"));

        // Actualizar
        mockMvc.perform(put("/api/v1/categorias/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Snacks Actualizado\",\"descripcion\":\"Nueva descripcion\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Snacks Actualizado"));
    }

    @Test
    @DisplayName("Debe eliminar categoria existente y retornar 204")
    void debeEliminarCategoria() throws Exception {
        // Crear
        String createResult = mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Temporal\",\"descripcion\":\"Para eliminar\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = Long.parseLong(createResult.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mockMvc.perform(delete("/api/v1/categorias/" + id))
                .andExpect(status().isNoContent());
    }
}
