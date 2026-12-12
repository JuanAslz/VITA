package com.vita.foto;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vita.foto.datos.FotoDatos.*;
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

/** Implementación que estima alimentos y porciones con la API de Claude (visión). */
@Service
@ConditionalOnProperty(name = "vita.ia.proveedor", havingValue = "claude")
public class ServicioAnalisisFotoClaude implements ServicioAnalisisFoto {

    private static final Logger log = LoggerFactory.getLogger(ServicioAnalisisFotoClaude.class);
    private static final String URL = "https://api.anthropic.com/v1/messages";

    private final String apiKey;
    private final String model;
    private final ObjectMapper mapeador;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public ServicioAnalisisFotoClaude(@Value("${vita.ia.claude.clave:}") String apiKey,
                                      @Value("${vita.ia.claude.modelo:claude-sonnet-5-5}") String model,
                                      ObjectMapper mapeador) {
        this.apiKey = apiKey;
        this.model = model;
        this.mapeador = mapeador;
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public String proveedor() {
        return "Claude (" + model + ")";
    }

    @Override
    public RespuestaAnalisis analyze(SolicitudAnalizar request) {
        if (!isConfigured()) throw new ExcepcionIaNoDisponible("El análisis por foto no está configurado (falta ANTHROPIC_API_KEY)");
        if (request.imagen() == null || request.imagen().isBlank()) throw new IllegalArgumentException("sin imagen");
        try {
            String cuerpo = buildBody(request);
            HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(URL))
                    .header("content-type", "application/json")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .timeout(Duration.ofSeconds(45))
                    .POST(HttpRequest.BodyPublishers.ofString(cuerpo))
                    .build();
            HttpResponse<String> resp = http.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                log.warn("[VITA] Anthropic respondió {}: {}", resp.statusCode(), resp.body());
                throw new ExcepcionIaNoDisponible("La IA no pudo procesar la foto");
            }
            return parse(resp.body());
        } catch (ExcepcionIaNoDisponible | IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.warn("[VITA] Error analizando foto: {}", e.getMessage());
            throw new ExcepcionIaNoDisponible("No se pudo conectar con la IA");
        }
    }

    private String buildBody(SolicitudAnalizar request) throws Exception {
        ObjectNode root = mapeador.createObjectNode();
        root.put("model", model);
        root.put("max_tokens", 1024);
        ArrayNode messages = root.putArray("messages");
        ObjectNode msg = messages.addObject();
        msg.put("role", "user");
        ArrayNode content = msg.putArray("content");
        ObjectNode imagen = content.addObject();
        imagen.put("type", "image");
        ObjectNode source = imagen.putObject("source");
        source.put("type", "base64");
        source.put("media_type", request.tipoMime() != null ? request.tipoMime() : "image/jpeg");
        source.put("data", request.imagen());
        ObjectNode text = content.addObject();
        text.put("type", "text");
        text.put("text", InterpreteEstimacion.PROMPT);
        return mapeador.writeValueAsString(root);
    }

    private RespuestaAnalisis parse(String responseBody) throws Exception {
        JsonNode root = mapeador.readTree(responseBody);
        return InterpreteEstimacion.leer(root.path("content").path(0).path("text").asText(""), mapeador);
    }
}
