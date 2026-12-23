package com.vita.cita.soap;

import com.vita.cita.ServicioCita;
import jakarta.annotation.PreDestroy;
import jakarta.xml.ws.Endpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Publica el servicio SOAP de citas cuando Spring termina de arrancar y lo detiene al cerrar. */
@Component
public class PublicadorSoapCitas {

    private static final Logger log = LoggerFactory.getLogger(PublicadorSoapCitas.class);

    private final ServicioCita servicio;
    private final String url;
    private Endpoint endpoint;
    private ExecutorService hilos;

    public PublicadorSoapCitas(ServicioCita servicio, @Value("${vita.soap.citas.url}") String url) {
        this.servicio = servicio;
        this.url = url;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void publicar() {
        // Los hilos del SOAP usan el cargador de clases de la aplicación para encontrar JAXB dentro del jar;
        // sin esto los SOAP Fault llegan vacíos.
        hilos = Executors.newFixedThreadPool(2, tarea -> {
            Thread hilo = new Thread(tarea, "soap-citas");
            hilo.setContextClassLoader(PublicadorSoapCitas.class.getClassLoader());
            hilo.setDaemon(true);
            return hilo;
        });
        endpoint = Endpoint.create(new ServicioSoapCitas(servicio));
        endpoint.setExecutor(hilos);
        endpoint.publish(url);
        log.info("[VITA] SOAP de citas publicado. WSDL: {}?wsdl", url);
    }

    @PreDestroy
    public void detener() {
        if (endpoint != null) endpoint.stop();
        if (hilos != null) hilos.shutdown();
    }
}
