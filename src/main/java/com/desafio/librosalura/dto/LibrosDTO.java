package com.desafio.librosalura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LibrosDTO(
        String title,
        List<DatosAutor> authors,
        List<String> languages,
        Integer download_count
) {}