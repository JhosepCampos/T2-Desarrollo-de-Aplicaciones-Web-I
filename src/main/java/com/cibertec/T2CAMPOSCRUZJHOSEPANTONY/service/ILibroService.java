package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.service;

import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroRequestDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.LibroResponseDto;
import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.dto.ReservaRequestDto;

import java.util.List;

public interface ILibroService {

    List<LibroResponseDto> listarLibros();
    LibroResponseDto buscarLibro(Long id);
    LibroResponseDto crearLibro(LibroRequestDto libroRequestDto);
    LibroResponseDto actualizarLibro(Long id, LibroRequestDto libroRequestDto);
    void eliminarLibro(Long id);
    LibroResponseDto reservarLibro(Long id, ReservaRequestDto reservaRequestDto);

}