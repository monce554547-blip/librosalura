package com.desafio.librosalura.repository;

import com.desafio.librosalura.model.Libros;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

    public interface LibRepository extends JpaRepository<Libros, Long> {
    Optional<Libros> findByTituloIgnoreCase(String titulo);
}