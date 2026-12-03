package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.globalException;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionControllerTest {

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private GlobalExceptionController globalExceptionController;

    @BeforeEach
    void setUp() {
        when(request.getRequestURI()).thenReturn("/api/libros");
    }

    @Test
    void handlerResponseStatusException_CuandoEsNotFound_Retorna404() {

        ResponseStatusException ex = new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Libro no encontrado con ID: 1"
        );

        ResponseEntity<ErrorResponseDto> response = globalExceptionController
                .handlerResponseStatusException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Not Found", response.getBody().getError());
        assertEquals("Libro no encontrado con ID: 1", response.getBody().getMessage());
        assertEquals("/api/libros", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());

        verify(request, times(1)).getRequestURI();
    }

    @Test
    void handlerResponseStatusException_CuandoEsConflict_Retorna409() {

        ResponseStatusException ex = new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El ISBN ya existe: 9780132350884"
        );

        ResponseEntity<ErrorResponseDto> response = globalExceptionController
                .handlerResponseStatusException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("Conflict", response.getBody().getError());
        assertEquals("El ISBN ya existe: 9780132350884", response.getBody().getMessage());
        assertEquals("/api/libros", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());

        verify(request, times(1)).getRequestURI();
    }

    @Test
    void handlerResponseStatusException_CuandoEsUnprocessableContent_Retorna422() {

        ResponseStatusException ex = new ResponseStatusException(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Stock insuficiente para la reserva. Disponible: 10, Solicitado: 100"
        );

        ResponseEntity<ErrorResponseDto> response = globalExceptionController
                .handlerResponseStatusException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(422, response.getBody().getStatus());
        assertEquals("Unprocessable Content", response.getBody().getError());
        assertEquals("Stock insuficiente para la reserva. Disponible: 10, Solicitado: 100", response.getBody().getMessage());
        assertEquals("/api/libros", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());

        verify(request, times(1)).getRequestURI();
    }

    @Test
    void handlerValidationException_RetornaBadRequestConErroresConcatenados() {

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        FieldError error1 = new FieldError("libroRequestDto", "titulo", "El título es obligatorio");
        FieldError error2 = new FieldError("libroRequestDto", "autor", "El autor es obligatorio");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(error1, error2));

        ResponseEntity<ErrorResponseDto> response = globalExceptionController
                .handlerValidationException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getError());
        assertEquals("titulo:El título es obligatorio, autor:El autor es obligatorio", response.getBody().getMessage());
        assertEquals("/api/libros", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());

        verify(request, times(1)).getRequestURI();
    }

    @Test
    void handlerJsonException_RetornaBadRequestCuandoJsonEsInvalido() {

        HttpMessageNotReadableException ex = mock(HttpMessageNotReadableException.class);

        ResponseEntity<ErrorResponseDto> response = globalExceptionController
                .handlerJsonException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getError());
        assertEquals("JSON incorrecto", response.getBody().getMessage());
        assertEquals("/api/libros", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());

        verify(request, times(1)).getRequestURI();
    }

    @Test
    void handlerException_RetornaErrorGenerico() {

        Exception ex = new RuntimeException("Fallo inesperado en BD");

        ResponseEntity<ErrorResponseDto> response = globalExceptionController
                .handlerException(ex, request);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("Error en nuestros sistemas", response.getBody().getMessage());
        assertEquals("/api/libros", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());

        verify(request, times(1)).getRequestURI();
    }
}