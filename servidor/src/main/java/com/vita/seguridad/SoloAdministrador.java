package com.vita.seguridad;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marca un método de un controlador que solo puede usar el rol ADMIN. Lo hace cumplir {@link InterceptorRol}. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SoloAdministrador { }
