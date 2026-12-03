package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.repository;

import com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.entity.LibroEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ILibroRepository extends JpaRepository<LibroEntity, Long> {

    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Long id);

}