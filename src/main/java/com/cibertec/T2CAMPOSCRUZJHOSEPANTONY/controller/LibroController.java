package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.controller;

import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroResponseDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.ReservaRequestDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.service.ILibroService;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final ILibroService iLibroService;

    @GetMapping
    public ResponseEntity<List<LibroResponseDto>> listarLibros() {
        return ResponseEntity.ok(iLibroService.listarLibros());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroResponseDto> buscarLibro(@PathVariable Long id) {
        return ResponseEntity.ok(iLibroService.buscarLibro(id));
    }

    @PostMapping
    public ResponseEntity<LibroResponseDto> crearLibro(@RequestBody @Valid LibroRequestDto libroRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(iLibroService.crearLibro(libroRequestDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroResponseDto> actualizarLibro(@PathVariable Long id, @RequestBody @Valid LibroRequestDto libroRequestDto) {
        return ResponseEntity.ok(iLibroService.actualizarLibro(id, libroRequestDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(@PathVariable Long id) {
        iLibroService.eliminarLibro(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroResponseDto> reservarLibro(@PathVariable Long id, @RequestBody @Valid ReservaRequestDto reservaRequestDto) {
        return ResponseEntity.ok(iLibroService.reservarLibro(id, reservaRequestDto));
    }

}