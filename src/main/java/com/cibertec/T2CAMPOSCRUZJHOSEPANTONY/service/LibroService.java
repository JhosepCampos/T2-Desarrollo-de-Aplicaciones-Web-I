package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.service;

import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroResponseDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.ReservaRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.entity.LibroEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.repository.ILibroRepository;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService implements ILibroService {

    private final ILibroRepository iLibroRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponseDto> listarLibros() {
        return iLibroRepository.findAll()
                .stream()
                .map(c -> objectMapper.convertValue(c, LibroResponseDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponseDto buscarLibro(Long id) {
        LibroEntity libro = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con ID: " + id));
        return objectMapper.convertValue(libro, LibroResponseDto.class);
    }

    @Override
    @Transactional
    public LibroResponseDto crearLibro(LibroRequestDto libroRequestDto) {
        if (iLibroRepository.existsByIsbn(libroRequestDto.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN ya existe: " + libroRequestDto.getIsbn());
        }

        LibroEntity libroEntity = objectMapper.convertValue(libroRequestDto, LibroEntity.class);
        libroEntity.setId(null);

        return objectMapper.convertValue(iLibroRepository.save(libroEntity), LibroResponseDto.class);
    }

    @Override
    @Transactional
    public LibroResponseDto actualizarLibro(Long id, LibroRequestDto libroRequestDto) {
        LibroEntity libroExistente = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se puede actualizar. Libro no encontrado con ID: " + id));

        if (iLibroRepository.existsByIsbnAndIdNot(libroRequestDto.getIsbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN pertenece a otro libro: " + libroRequestDto.getIsbn());
        }

        LibroEntity libroEntity = objectMapper.convertValue(libroRequestDto, LibroEntity.class);
        libroEntity.setId(libroExistente.getId());

        return objectMapper.convertValue(iLibroRepository.save(libroEntity), LibroResponseDto.class);
    }

    @Override
    @Transactional
    public void eliminarLibro(Long id) {
        LibroEntity libroExistente = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con ID: " + id));

        iLibroRepository.delete(libroExistente);
    }

    @Override
    @Transactional
    public LibroResponseDto reservarLibro(Long id, ReservaRequestDto reservaRequestDto) {
        LibroEntity libro = iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado con ID: " + id));

        if (libro.getStock() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No existe stock disponible para el libro con ID: " + id);
        }

        if (reservaRequestDto.getCantidad() > libro.getStock()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "Stock insuficiente para la reserva. Disponible: " + libro.getStock() + ", Solicitado: " + reservaRequestDto.getCantidad());
        }

        libro.setStock(libro.getStock() - reservaRequestDto.getCantidad());

        return objectMapper.convertValue(iLibroRepository.save(libro), LibroResponseDto.class);
    }
}