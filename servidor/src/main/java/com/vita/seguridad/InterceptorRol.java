package com.vita.seguridad;

import com.vita.comun.ExcepcionProhibido;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Autorización por rol. Corre después de FiltroJwt (que ya autenticó y dejó el rol del token en la petición)
 * y antes del controlador: si el método tiene @SoloAdministrador y el rol no es ADMIN, responde 403.
 */
@Configuration
public class InterceptorRol implements HandlerInterceptor, WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(this).addPathPatterns("/api/v1/**");
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object manejador) {
        if (manejador instanceof HandlerMethod metodo
                && metodo.hasMethodAnnotation(SoloAdministrador.class)
                && !"ADMIN".equals(req.getAttribute(FiltroJwt.ROL))) {
            throw new ExcepcionProhibido("Solo el administrador puede realizar esta acción");
        }
        return true;
    }
}
