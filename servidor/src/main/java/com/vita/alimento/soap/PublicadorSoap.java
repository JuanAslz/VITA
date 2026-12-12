package com.vita.alimento.soap;

import com.vita.alimento.servicio.ServicioAlimento;
import jakarta.xml.ws.Endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Publica el servicio SOAP con Endpoint.publish en su propio puerto (8081) cuando Spring termina de arrancar.
 * El WSDL queda en {vita.soap.url}?wsdl
 */
@Component
public class PublicadorSoap {

    private static final Logger log = LoggerFactory.getLogger(PublicadorSoap.class);

    private final ServicioAlimento servicio;
    private final String url;
    private Endpoint endpoint;
    private ExecutorService ejecutor;

    public PublicadorSoap(ServicioAlimento servicio, @Value("${vita.soap.url}") String url) {
        this.servicio = servicio;
        this.url = url;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void publicar() {
        // Dentro del jar de Spring Boot las librerías (JAXB) solo las ve el cargador de la aplicación.
        // Por eso los hilos que atienden el SOAP usan ese cargador; si no, los SOAP Fault no se pueden serializar.
        ClassLoader cargador = PublicadorSoap.class.getClassLoader();
        AtomicInteger contador = new AtomicInteger();
        ejecutor = Executors.newFixedThreadPool(4, tarea -> {
            Thread hilo = new Thread(tarea, "soap-" + contador.incrementAndGet());
            hilo.setContextClassLoader(cargador);
            hilo.setDaemon(true);
            return hilo;
        });
        endpoint = Endpoint.create(new ServicioSoapAlimentos(servicio));
        endpoint.setExecutor(ejecutor);
        endpoint.publish(url);
        log.info("[VITA] Servicio SOAP publicado. WSDL: {}?wsdl", url);
    }

    @PreDestroy
    public void detener() {
        if (endpoint != null) endpoint.stop();
        if (ejecutor != null) ejecutor.shutdown();
    }
}
