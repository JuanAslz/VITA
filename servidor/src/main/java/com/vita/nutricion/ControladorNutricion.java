package com.vita.nutricion;

import org.springframework.http.HttpStatus;
import com.vita.seguridad.FiltroJwt;
import com.vita.nutricion.datos.ComidaDatos.*;
import com.vita.nutricion.datos.RecetaDto;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** Capa MVC de nutrición: recetas y registro de comidas. (El catálogo de alimentos está en com.vita.alimento.) */
@RestController
@RequestMapping("/api/v1")
public class ControladorNutricion {

    private final ServicioRecetas servicioRecetas;
    private final ServicioComidas servicioComidas;

    public ControladorNutricion(ServicioRecetas servicioRecetas, ServicioComidas servicioComidas) {
        this.servicioRecetas = servicioRecetas;
        this.servicioComidas = servicioComidas;
    }

    @GetMapping("/recetas")
    public List<RecetaDto> recipes() {
        return servicioRecetas.all();
    }

    @GetMapping("/comidas/ranuras")
    public List<RanuraComidaDto> ranuras(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo) {
        return servicioComidas.getSlots(codigo);
    }

    @PutMapping("/comidas/ranuras")
    public List<RanuraComidaDto> updateSlots(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                                         @Valid @RequestBody SolicitudActualizarRanuras request) {
        return servicioComidas.updateSlots(codigo, request);
    }

    @GetMapping("/comidas")
    public List<RegistroComidaDto> meals(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicioComidas.getLogs(codigo, fecha);
    }

    @PostMapping("/comidas")
    public RegistroComidaDto addMeal(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                              @Valid @RequestBody SolicitudCrearComida request) {
        return servicioComidas.add(codigo, request);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/comidas/{id}")
    public void deleteMeal(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                           @PathVariable Long id) {
        servicioComidas.delete(codigo, id);
    }

    @GetMapping("/comidas/resumen")
    public ResumenNutricionDto summary(@RequestAttribute(FiltroJwt.CODIGO_USUARIO) String codigo,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return servicioComidas.summary(codigo, fecha);
    }
}
