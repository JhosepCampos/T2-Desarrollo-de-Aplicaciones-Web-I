package com.cibertec.T2CAMPOSCRUZJHOSEPANTONY.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Table(name = "libro")
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LibroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(nullable = false, length = 13, unique = true)
    private String isbn;

    @Column(nullable = false)
    private Long stock;

}