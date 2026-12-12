package com.vita.seguridad;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/** Registra el filtro JWT sobre la API REST. */
@Configuration
public class ConfiguracionSeguridad {

    @Bean
    public FilterRegistrationBean<FiltroJwt> filtroJwt(ServicioJwt servicioJwt, ObjectMapper mapeador) {
        FilterRegistrationBean<FiltroJwt> registro = new FilterRegistrationBean<>(new FiltroJwt(servicioJwt, mapeador));
        registro.addUrlPatterns("/api/v1/*");
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registro;
    }
}
