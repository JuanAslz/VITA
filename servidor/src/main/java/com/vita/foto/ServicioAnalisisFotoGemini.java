package com.vita.foto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vita.foto.datos.FotoDatos.RespuestaAnalisis;
import com.vita.foto.datos.FotoDatos.SolicitudAnalizar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Estima alimentos y porciones con la API de Google Gemini (plan gratuito de Google AI Studio).
 * Se activa con IA_PROVEEDOR=gemini (valor por defecto).
 */
@Service
@ConditionalOnProperty(name = "vita.ia.proveedor", havingValue = "gemini", matchIfMissing = true)
public class ServicioAnalisisFotoGemini implements ServicioAnalisisFoto {

    private static final Logger log = LoggerFactory.getLogger(ServicioAnalisisFotoGemini.class);
    private static final String URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final String clave;
    private final List<String> modelos;
    private final ObjectMapper mapeador;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public ServicioAnalisisFotoGemini(@Value("${vita.ia.gemini.clave:}") String clave,
                                      @Value("${vita.ia.gemini.modelo:gemini-flash-lite-latest,gemini-flash-latest}") String modelos,
                                      ObjectMapper mapeador) {
        this.clave = clave;
        this.modelos = Arrays.stream(modelos.split(",")).map(String::trim).filter(m -> !m.isEmpty()).toList();
        this.mapeador = mapeador;
    }

    @Override
    public boolean isConfigured() {
        return clave != null && !clave.isBlank();
    }

    @Override
    public String proveedor() {
        return "Gemini (" + String.join(", ", modelos) + ")";
    }

    @Override
    public RespuestaAnalisis analyze(SolicitudAnalizar solicitud) {
        if (!isConfigured()) throw new ExcepcionIaNoDisponible("El análisis por foto no está configurado (falta GEMINI_API_KEY)");
        if (solicitud.imagen() == null || solicitud.imagen().isBlank()) throw new IllegalArgumentException("No llegó ninguna imagen");
        try {
            String cuerpo = cuerpo(solicitud);
            int ultimoEstado = 0;
            // Si un modelo está saturado (503/500) o sin cupo gratuito (429), se prueba el siguiente.
            for (String modelo : modelos) {
                HttpRequest peticion = HttpRequest.newBuilder(URI.create(URL.formatted(modelo)))
                        .header("Content-Type", "application/json")
                        .header("x-goog-api-key", clave)
                        .timeout(Duration.ofSeconds(60))
                        .POST(HttpRequest.BodyPublishers.ofString(cuerpo))
                        .build();
                HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
                ultimoEstado = respuesta.statusCode();
                if (ultimoEstado / 100 == 2) {
                    log.info("[VITA] Foto analizada con {}", modelo);
                    return InterpreteEstimacion.leer(texto(respuesta.body()), mapeador);
                }
                log.warn("[VITA] Gemini {} respondió {}: {}", modelo, ultimoEstado, respuesta.body());
                if (ultimoEstado != 429 && ultimoEstado != 500 && ultimoEstado != 503) break;
            }
            if (ultimoEstado == 429) {
                throw new ExcepcionIaNoDisponible("Se alcanzó el límite gratuito de Gemini; espera un minuto e inténtalo de nuevo");
            }
            if (ultimoEstado == 500 || ultimoEstado == 503) {
                throw new ExcepcionIaNoDisponible("Gemini está saturado en este momento; inténtalo de nuevo en unos segundos");
            }
            throw new ExcepcionIaNoDisponible("La IA no pudo procesar la foto");
        } catch (ExcepcionIaNoDisponible | IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.warn("[VITA] Error analizando foto con Gemini: {}", e.getMessage());
            throw new ExcepcionIaNoDisponible("No se pudo conectar con la IA");
        }
    }

    private String cuerpo(SolicitudAnalizar solicitud) throws Exception {
        ObjectNode raiz = mapeador.createObjectNode();
        ArrayNode partes = raiz.putArray("contents").addObject().putArray("parts");
        ObjectNode imagen = partes.addObject().putObject("inline_data");
        imagen.put("mime_type", solicitud.tipoMime() != null ? solicitud.tipoMime() : "image/jpeg");
        imagen.put("data", solicitud.imagen());
        partes.addObject().put("text", InterpreteEstimacion.PROMPT);
        ObjectNode configuracion = raiz.putObject("generationConfig");
        configuracion.put("responseMimeType", "application/json");
        configuracion.put("temperature", 0.2);
        return mapeador.writeValueAsString(raiz);
    }

    /** Une el texto de todas las partes de la primera respuesta candidata. */
    private String texto(String cuerpoRespuesta) throws Exception {
        JsonNode raiz = mapeador.readTree(cuerpoRespuesta);
        StringBuilder texto = new StringBuilder();
        for (JsonNode parte : raiz.path("candidates").path(0).path("content").path("parts")) {
            texto.append(parte.path("text").asText(""));
        }
        return texto.toString();
    }
}
