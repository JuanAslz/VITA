package com.vita;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Punto de entrada de VITA.
 *
 * Arquitectura: modular por dominio (perfil, nutrition, training, progress,
 * water, notifications, photo), cada uno con su controller (MVC), su servicio
 * (interfaz + implementación, aplicando SOLID) y su repositorio JPA.
 */
@SpringBootApplication
@EnableScheduling
public class AplicacionVita {
    public static void main(String[] args) {
        SpringApplication.run(AplicacionVita.class, args);
    }
}
