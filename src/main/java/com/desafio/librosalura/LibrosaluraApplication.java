package com.desafio.librosalura;
import com.desafio.librosalura.principal.Principal;
import com.desafio.librosalura.repository.AutorRepository;
import com.desafio.librosalura.repository.LibRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LibrosaluraApplication implements CommandLineRunner {

    private final LibRepository libRepository;
    private final AutorRepository autorRepository;

    public LibrosaluraApplication(LibRepository libRepository, AutorRepository autorRepository) {
        this.libRepository = libRepository;
        this.autorRepository = autorRepository;
    }

    public static void main(String[] args) {
        SpringApplication.run(LibrosaluraApplication.class, args);
    }

    @Override
    public void run(String... args) {
        Principal principal = new Principal(libRepository, autorRepository);
        principal.muestraElMenu();
    }
}
