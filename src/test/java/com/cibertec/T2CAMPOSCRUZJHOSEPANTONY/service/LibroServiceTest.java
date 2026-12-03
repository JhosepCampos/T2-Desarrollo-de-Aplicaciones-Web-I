package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.service;

import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroResponseDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.ReservaRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.entity.LibroEntity;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.repository.ILibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {

    @Mock
    private ILibroRepository iLibroRepository;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private LibroService libroService;

    private LibroRequestDto libroRequestDto;
    private LibroResponseDto libroResponseDto;
    private LibroEntity libroEntity;
    private ReservaRequestDto reservaRequestDto;

    @BeforeEach
    void setUp() {
        libroRequestDto = LibroRequestDto.builder()
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10L)
                .build();

        libroResponseDto = LibroResponseDto.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10L)
                .build();

        libroEntity = LibroEntity.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10L)
                .build();

        reservaRequestDto = ReservaRequestDto.builder()
                .cantidad(3L)
                .build();
    }

    @Test
    void listarLibros_RetornaListaLibros() {

        when(iLibroRepository.findAll()).thenReturn(List.of(libroEntity));
        when(objectMapper.convertValue(libroEntity, LibroResponseDto.class)).thenReturn(libroResponseDto);

        List<LibroResponseDto> resultado = libroService.listarLibros();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(libroResponseDto, resultado.getFirst());

        verify(iLibroRepository, times(1)).findAll();
        verify(objectMapper, times(1)).convertValue(libroEntity, LibroResponseDto.class);
    }

    @Test
    void buscarLibro_CuandoExiste_RetornaLibroResponseDto() {

        Long id = 1L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.of(libroEntity));
        when(objectMapper.convertValue(libroEntity, LibroResponseDto.class)).thenReturn(libroResponseDto);

        LibroResponseDto resultado = libroService.buscarLibro(id);

        assertNotNull(resultado);
        assertEquals(libroResponseDto, resultado);

        verify(iLibroRepository, times(1)).findById(id);
        verify(objectMapper, times(1)).convertValue(libroEntity, LibroResponseDto.class);
    }

    @Test
    void buscarLibro_CuandoNoExiste_LanzaNotFound() {

        Long id = 99L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.buscarLibro(id)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Libro no encontrado con ID: " + id, exception.getReason());
        verify(iLibroRepository, times(1)).findById(id);
        verify(objectMapper, never()).convertValue(any(), eq(LibroResponseDto.class));
    }

    @Test
    void crearLibro_CuandoIsbnNoExiste_GuardaYRetornaLibroResponseDto() {

        when(iLibroRepository.existsByIsbn(libroRequestDto.getIsbn())).thenReturn(false);
        when(objectMapper.convertValue(libroRequestDto, LibroEntity.class)).thenReturn(libroEntity);
        when(iLibroRepository.save(libroEntity)).thenReturn(libroEntity);
        when(objectMapper.convertValue(libroEntity, LibroResponseDto.class)).thenReturn(libroResponseDto);

        LibroResponseDto resultado = libroService.crearLibro(libroRequestDto);

        assertNotNull(resultado);
        assertEquals(libroResponseDto, resultado);

        verify(iLibroRepository, times(1)).existsByIsbn(libroRequestDto.getIsbn());
        verify(objectMapper, times(1)).convertValue(libroRequestDto, LibroEntity.class);
        verify(iLibroRepository, times(1)).save(libroEntity);
        verify(objectMapper, times(1)).convertValue(libroEntity, LibroResponseDto.class);
    }

    @Test
    void crearLibro_CuandoIsbnYaExiste_LanzaConflict() {

        when(iLibroRepository.existsByIsbn(libroRequestDto.getIsbn())).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.crearLibro(libroRequestDto)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("El ISBN ya existe: " + libroRequestDto.getIsbn(), exception.getReason());
        verify(iLibroRepository, times(1)).existsByIsbn(libroRequestDto.getIsbn());
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void actualizarLibro_CuandoExisteYIsbnValido_ActualizaYRetornaLibroResponseDto() {

        Long id = 1L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.existsByIsbnAndIdNot(libroRequestDto.getIsbn(), id)).thenReturn(false);
        when(objectMapper.convertValue(libroRequestDto, LibroEntity.class)).thenReturn(libroEntity);
        when(iLibroRepository.save(libroEntity)).thenReturn(libroEntity);
        when(objectMapper.convertValue(libroEntity, LibroResponseDto.class)).thenReturn(libroResponseDto);

        LibroResponseDto resultado = libroService.actualizarLibro(id, libroRequestDto);

        assertNotNull(resultado);
        assertEquals(id, libroEntity.getId());
        assertEquals(libroResponseDto, resultado);

        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, times(1)).existsByIsbnAndIdNot(libroRequestDto.getIsbn(), id);
        verify(iLibroRepository, times(1)).save(libroEntity);
    }

    @Test
    void actualizarLibro_CuandoNoExiste_LanzaNotFound() {

        Long id = 99L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.actualizarLibro(id, libroRequestDto)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("No se puede actualizar. Libro no encontrado con ID: " + id, exception.getReason());
        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void actualizarLibro_CuandoIsbnPerteneceAOtroLibro_LanzaConflict() {

        Long id = 1L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.existsByIsbnAndIdNot(libroRequestDto.getIsbn(), id)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.actualizarLibro(id, libroRequestDto)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("El ISBN pertenece a otro libro: " + libroRequestDto.getIsbn(), exception.getReason());
        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, times(1)).existsByIsbnAndIdNot(libroRequestDto.getIsbn(), id);
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void eliminarLibro_CuandoExiste_EliminaCorrectamente() {

        Long id = 1L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.of(libroEntity));
        doNothing().when(iLibroRepository).delete(libroEntity);

        libroService.eliminarLibro(id);

        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, times(1)).delete(libroEntity);
    }

    @Test
    void eliminarLibro_CuandoNoExiste_LanzaNotFound() {

        Long id = 99L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.eliminarLibro(id)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Libro no encontrado con ID: " + id, exception.getReason());
        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, never()).delete(any());
    }

    @Test
    void reservarLibro_CuandoStockSuficiente_DescuentaStockYRetornaLibroResponseDto() {

        Long id = 1L;
        LibroResponseDto responseConStockActualizado = LibroResponseDto.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(7L)
                .build();

        when(iLibroRepository.findById(id)).thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.save(libroEntity)).thenReturn(libroEntity);
        when(objectMapper.convertValue(libroEntity, LibroResponseDto.class)).thenReturn(responseConStockActualizado);

        LibroResponseDto resultado = libroService.reservarLibro(id, reservaRequestDto);

        assertNotNull(resultado);
        assertEquals(7, libroEntity.getStock());
        assertEquals(7, resultado.getStock());

        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, times(1)).save(libroEntity);
        verify(objectMapper, times(1)).convertValue(libroEntity, LibroResponseDto.class);
    }

    @Test
    void reservarLibro_CuandoNoExiste_LanzaNotFound() {

        Long id = 99L;
        when(iLibroRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.reservarLibro(id, reservaRequestDto)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Libro no encontrado con ID: " + id, exception.getReason());
        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void reservarLibro_CuandoStockEsCero_LanzaConflict() {

        Long id = 1L;
        libroEntity.setStock(0L);
        when(iLibroRepository.findById(id)).thenReturn(Optional.of(libroEntity));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.reservarLibro(id, reservaRequestDto)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("No existe stock disponible para el libro con ID: " + id, exception.getReason());
        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, never()).save(any());
    }

    @Test
    void reservarLibro_CuandoStockInsuficiente_LanzaUnprocessableContent() {

        Long id = 1L;
        reservaRequestDto.setCantidad(100L);
        when(iLibroRepository.findById(id)).thenReturn(Optional.of(libroEntity));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.reservarLibro(id, reservaRequestDto)
        );

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, exception.getStatusCode());
        assertEquals(
                "Stock insuficiente para la reserva. Disponible: 10, Solicitado: 100",
                exception.getReason()
        );
        verify(iLibroRepository, times(1)).findById(id);
        verify(iLibroRepository, never()).save(any());
    }
}