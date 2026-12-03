package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.controller;

import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroResponseDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.ReservaRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.service.ILibroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LibroController.class)
class LibroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ILibroService iLibroService;

    @Test
    void listarLibros_Status200() throws Exception {
        when(iLibroService.listarLibros()).thenReturn(List.of());

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(iLibroService).listarLibros();
    }

    @Test
    void buscarLibro_Status200() throws Exception {
        Long id = 1L;
        when(iLibroService.buscarLibro(id)).thenReturn(new LibroResponseDto());

        mockMvc.perform(get("/api/libros/{id}", id))
                .andExpect(status().isOk());

        verify(iLibroService).buscarLibro(id);
    }

    @Test
    void crearLibro_Status201() throws Exception {
        LibroRequestDto requestDto = LibroRequestDto.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10L)
                .build();

        LibroResponseDto responseDto = LibroResponseDto.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10L)
                .build();

        when(iLibroService.crearLibro(any(LibroRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.isbn").value("9780132350884"));

        verify(iLibroService).crearLibro(any(LibroRequestDto.class));
    }

    @Test
    void crearLibro_CuandoDatosInvalidos_Status400() throws Exception {
        LibroRequestDto requestInvalido = LibroRequestDto.builder()
                .titulo("")
                .autor("Robert C. Martin")
                .isbn("123")
                .stock(-5L)
                .build();

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestInvalido)))
                .andExpect(status().isBadRequest());

        verify(iLibroService, never()).crearLibro(any());
    }

    @Test
    void actualizarLibro_Status200() throws Exception {
        Long id = 1L;
        LibroRequestDto requestDto = LibroRequestDto.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10L)
                .build();

        LibroResponseDto responseDto = LibroResponseDto.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10L)
                .build();

        when(iLibroService.actualizarLibro(eq(id), any(LibroRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(put("/api/libros/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        verify(iLibroService).actualizarLibro(eq(id), any(LibroRequestDto.class));
    }

    @Test
    void eliminarLibro_Status204() throws Exception {
        Long id = 1L;
        doNothing().when(iLibroService).eliminarLibro(id);

        mockMvc.perform(delete("/api/libros/{id}", id))
                .andExpect(status().isNoContent());

        verify(iLibroService).eliminarLibro(id);
    }

    @Test
    void reservarLibro_Status200() throws Exception {
        Long id = 1L;
        ReservaRequestDto reservaDto = ReservaRequestDto.builder()
                .cantidad(3L)
                .build();

        LibroResponseDto responseDto = LibroResponseDto.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(7L)
                .build();

        when(iLibroService.reservarLibro(eq(id), any(ReservaRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/libros/{id}/reservas", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservaDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(7));

        verify(iLibroService).reservarLibro(eq(id), any(ReservaRequestDto.class));
    }

    @Test
    void reservarLibro_CuandoCantidadInvalida_Status400() throws Exception {
        Long id = 1L;
        ReservaRequestDto reservaInvalida = ReservaRequestDto.builder()
                .cantidad(-5L)
                .build();

        mockMvc.perform(post("/api/libros/{id}/reservas", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reservaInvalida)))
                .andExpect(status().isBadRequest());

        verify(iLibroService, never()).reservarLibro(any(), any());
    }
}