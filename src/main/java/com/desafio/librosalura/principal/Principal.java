package com.desafio.librosalura.principal;

import com.desafio.librosalura.dto.DatosAutor;
import com.desafio.librosalura.dto.DatosRespuesta;
import com.desafio.librosalura.dto.LibrosDTO;
import com.desafio.librosalura.model.Autor;
import com.desafio.librosalura.model.Libros;
import com.desafio.librosalura.repository.AutorRepository;
import com.desafio.librosalura.repository.LibRepository;
import com.desafio.librosalura.service.ConsumoAPI;
import com.desafio.librosalura.service.ConvierteDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {

    private final LibRepository libRepository;
    private final AutorRepository autorRepository;

    private final Scanner teclado = new Scanner(System.in);
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();

    private final String URL_BASE = "https://gutendex.com/books/?search=";

    public Principal(LibRepository libRepository, AutorRepository autorRepository) {
        this.libRepository = libRepository;
        this.autorRepository = autorRepository;
    }

    public void muestraElMenu() {
        int opcion = -1;

        while (opcion != 0) {
            String menu = """
                    1 - Buscar libros por titulo 
                    2 - Listar libros registrados 
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año 
                    5 - Listar libros por idioma 
                    0 - Salir
                    """;

            System.out.println(menu);
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1 -> buscarLibrosPorTitulo();
                case 2 -> listarLibrosRegistrados();
                case 3 -> listarAutoresRegistrados();
                case 4 -> listarAutoresVivos();
                case 5 -> listarLibrosPorIdioma();
                case 0 -> System.out.println("Cerrando la aplicacion...");
                default -> System.out.println("Opcion invalida");
            }
        }
    }

    private void buscarLibrosPorTitulo() {
        System.out.println("Ingrese el nombre del libro que desea buscar: ");
        String tituloBuscado = teclado.nextLine();

        String json = consumoAPI.obtenerDatos(URL_BASE + tituloBuscado.replace(" ", "%20"));
        DatosRespuesta respuesta = conversor.obtenerDatos(json, DatosRespuesta.class);

        if (respuesta.results() == null || respuesta.results().isEmpty()) {
            System.out.println("Libro no encontrado");
            return;
        }

        System.out.println("Resultados encontrados:");
        for (int i = 0; i < respuesta.results().size(); i++) {
            LibrosDTO l = respuesta.results().get(i);
            String autorNombre = "N/A";
            if (l.authors() != null && !l.authors().isEmpty()) {
                autorNombre = l.authors().get(0).name();
            }
            System.out.println((i + 1) + ") " + l.title() + " - " + autorNombre);
        }

        System.out.println("Elija el número del libro a guardar:");
        int opcion = teclado.nextInt();
        teclado.nextLine();

        if (opcion < 1 || opcion > respuesta.results().size()) {
            System.out.println("Opción inválida");
            return;
        }

        LibrosDTO datosLibro = respuesta.results().get(opcion - 1);

        Optional<Libros> libroExistente = libRepository.findByTituloIgnoreCase(datosLibro.title());
        if (libroExistente.isPresent()) {
            System.out.println("El libro ya está registrado:");
            imprimirLibro(libroExistente.get());
            return;
        }

        DatosAutor datosAutor = (datosLibro.authors() != null && !datosLibro.authors().isEmpty())
                ? datosLibro.authors().get(0)
                : null;

        Autor autor = null;
        if (datosAutor != null) {
            autor = autorRepository.findByNombreIgnoreCase(datosAutor.name())
                    .orElseGet(() -> autorRepository.save(new Autor(
                            datosAutor.name(),
                            datosAutor.birth_year(),
                            datosAutor.death_year()
                    )));
        }


        String idioma = (datosLibro.languages() != null && !datosLibro.languages().isEmpty())
                ? datosLibro.languages().get(0)
                : "desconocido";

        Double descargas = (datosLibro.download_count() != null)
                ? datosLibro.download_count().doubleValue()
                : 0.0;

        Libros libro = new Libros(datosLibro.title(), idioma, descargas, autor);

        if (autor != null) {
            autor.getLibros().add(libro);
        }

        libRepository.save(libro);

        System.out.println("Libro guardado correctamente:");
        imprimirLibro(libro);
    }

    private void imprimirLibro(Libros libro) {
        System.out.println("-------- LIBRO --------");
        System.out.println("Título: " + libro.getTitulo());
        System.out.println("Autor: " + (libro.getAutor() != null ? libro.getAutor().getNombre() : "N/A"));
        System.out.println("Idioma: " + (libro.getIdioma() != null ? libro.getIdioma() : "N/A"));
        System.out.println("Número de descargas: " + (libro.getNumeroDeDescargas() != null ? libro.getNumeroDeDescargas() : 0));
        System.out.println("-----------------------");
    }

    private void listarLibrosRegistrados() {
        List<Libros> libros = libRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
            return;
        }

        System.out.println("----- LIBROS REGISTRADOS -----");

        for (Libros l : libros) {
            System.out.println("Título: " + l.getTitulo());
            System.out.println("Autor: " + (l.getAutor() != null ? l.getAutor().getNombre() : "N/A"));
            System.out.println("Idioma: " + l.getIdioma());
            System.out.println("Descargas: " + l.getNumeroDeDescargas());
            System.out.println("----------------------------");
        }
    }

    private void listarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }

        System.out.println("----- AUTORES REGISTRADOS -----");


        List<Autor> autors = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("No hay autores registrados.");
            return;
        }


        for (Autor a : autores) {
            System.out.println("Autor: " + a.getNombre());
            System.out.println("Nacimiento: " + a.getFechaNacimiento());
            System.out.println("Fallecimiento: " + a.getFechaFallecimiento());

            System.out.print("Libros: [");
            for (int i = 0; i < a.getLibros().size(); i++) {
                System.out.print(a.getLibros().get(i).getTitulo());
                if (i < a.getLibros().size() - 1) System.out.print(", ");
            }
            System.out.println("]");
            System.out.println();
        }

    }

    private void listarAutoresVivos() {
        System.out.println("Ingrese el año:");
        int ano = teclado.nextInt();
        teclado.nextLine();

        List<Autor> autores = autorRepository.findAll();

        System.out.println("Autores vivos en el año " + ano + ":");

        boolean encontro = false;

        for (Autor a : autores) {
            if (a.getFechaNacimiento() != null && a.getFechaFallecimiento() != null) {

                if (a.getFechaNacimiento() <= ano && a.getFechaFallecimiento() >= ano) {
                    encontro = true;

                    System.out.println("Autor: " + a.getNombre());
                    System.out.println("Nacimiento: " + a.getFechaNacimiento());
                    System.out.println("Fallecimiento: " + a.getFechaFallecimiento());

                    System.out.print("Libros: [");
                    for (int i = 0; i < a.getLibros().size(); i++) {
                        System.out.print(a.getLibros().get(i).getTitulo());
                        if (i < a.getLibros().size() - 1) System.out.print(", ");
                    }
                    System.out.println("]");
                    System.out.println();
                }
            }
        }

        if (!encontro) {
            System.out.println("No se encontraron autores vivos en ese año.");
        }
    }


    private void listarLibrosPorIdioma() {
        System.out.println(""" 
                Ingrese el idioma: 
                en - Ingles  
                es - Español
                fr - Frances
                sp - Portugues """);

        String idioma = teclado.nextLine();

        List<Libros> libros = libRepository.findAll();

        System.out.println("Libros en idioma: " + idioma);
        System.out.println("----------------------------");

        boolean encontrado = false;

        for (Libros l : libros) {

            if (l.getIdioma() != null && l.getIdioma().equalsIgnoreCase(idioma)) {

                encontrado = true;

                System.out.println("LIBRO");
                System.out.println("Título: " + l.getTitulo());
                System.out.println("Autor: " +
                        (l.getAutor() != null ? l.getAutor().getNombre() : "N/A"));
                System.out.println("Idioma: " + l.getIdioma());
                System.out.println("Número de descargas: " + l.getNumeroDeDescargas());
                System.out.println("----------------------------");

            }
        }

        if (!encontrado) {
            System.out.println("No se encontraron libros en ese idioma.");
        }
    }

}


