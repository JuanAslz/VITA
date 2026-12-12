# Modelo entidad-relación de VITA

![Modelo ER](modelo-er.svg)

El esquema se crea con [`base-de-datos/bd.sql`](../base-de-datos/bd.sql). Entidad principal del CRUD: **alimento**, relacionada con **categoria_alimento** (N:1).

```mermaid
erDiagram
  usuario_app {
    bigint id PK
    varchar_30 usuario UK
    varchar_300 hash_contrasena
    varchar_20 codigo_usuario UK
    varchar_60 nombre
    varchar_10 cedula UK
    varchar_10 rol
    timestamp creado_en
  }
  perfil {
    bigint id PK
    varchar_20 codigo_usuario FK,UK
    varchar_60 nombre
    varchar_1 sexo
    varchar_12 actividad
    integer edad
    integer altura_cm
    numeric_5_1 peso_kg
    numeric_5_1 meta_kg
    integer meta_agua_ml
    boolean confirmado
  }
  configuracion_notificacion {
    bigint id PK
    varchar_20 codigo_usuario FK,UK
    text configuracion
  }
  suscripcion_push {
    bigint id PK
    varchar_20 codigo_usuario FK
    varchar_1000 endpoint UK
    varchar_500 p256dh
    varchar_500 auth
  }
  categoria_alimento {
    bigint id PK
    varchar_3 codigo UK
    varchar_40 nombre UK
  }
  alimento {
    bigint id PK
    varchar_10 codigo UK
    varchar_80 nombre
    bigint categoria_id FK
    numeric_6_1 kcal
    numeric_5_1 proteina
    numeric_5_1 carbohidratos
    numeric_5_1 grasa
    numeric_10_2 precio_referencial
    varchar_10 origen
    timestamp creado_en
    timestamp actualizado_en
  }
  receta {
    bigint id PK
    varchar_80 nombre UK
    integer porciones
  }
  receta_ingrediente {
    bigint id PK
    bigint receta_id FK
    bigint alimento_id FK
    varchar_80 nombre
    numeric_7_1 gramos
    varchar_60 nota
  }
  ranura_comida {
    bigint id PK
    varchar_20 codigo_usuario FK,UK
    varchar_2 clave_ranura UK
    varchar_30 nombre
    varchar_5 hora
    integer orden
  }
  registro_comida {
    bigint id PK
    varchar_20 codigo_usuario FK
    date fecha
    varchar_2 clave_ranura
    varchar_60 nombre
    integer kcal
    numeric_6_1 proteina
    numeric_6_1 carbohidratos
    numeric_6_1 grasa
    boolean estimado
    varchar_5 hora
    timestamp creado_en
  }
  registro_comida_item {
    bigint id PK
    bigint registro_comida_id FK
    varchar_80 nombre
    numeric_7_1 gramos
  }
  ejercicio {
    bigint id PK
    varchar_10 dia_id
    varchar_40 clave_ejercicio UK
    integer orden
    varchar_60 nombre
    varchar_60 grupo
    varchar_1000 tecnica
    varchar_10 series
    varchar_30 reps
    varchar_20 descanso
    varchar_1000 casa
  }
  ejercicio_sustitucion {
    bigint id PK
    bigint ejercicio_id FK
    varchar_300 sustitucion
  }
  sesion_entreno {
    bigint id PK
    varchar_20 codigo_usuario FK,UK
    date fecha UK
    varchar_10 dia_id
    boolean hecho
  }
  registro_serie {
    bigint id PK
    bigint sesion_id FK
    varchar_40 clave_ejercicio FK
    integer serie
    numeric_6_2 kg
    integer reps
  }
  plan_dia {
    bigint id PK
    varchar_20 codigo_usuario FK,UK
    date fecha UK
    varchar_10 dia_id
  }
  registro_peso {
    bigint id PK
    varchar_20 codigo_usuario FK,UK
    date fecha UK
    numeric_5_1 kg
  }
  registro_agua {
    bigint id PK
    varchar_20 codigo_usuario FK
    date fecha
    integer ml
    varchar_5 hora
  }
  usuario_app ||--o{ sesion_entreno : "codigo_usuario"
  usuario_app ||--o{ perfil : "codigo_usuario"
  usuario_app ||--o{ plan_dia : "codigo_usuario"
  categoria_alimento ||--o{ alimento : "categoria_id"
  receta ||--o{ receta_ingrediente : "receta_id"
  alimento ||--o{ receta_ingrediente : "alimento_id"
  usuario_app ||--o{ configuracion_notificacion : "codigo_usuario"
  usuario_app ||--o{ ranura_comida : "codigo_usuario"
  usuario_app ||--o{ registro_comida : "codigo_usuario"
  registro_comida ||--o{ registro_comida_item : "registro_comida_id"
  ejercicio ||--o{ ejercicio_sustitucion : "ejercicio_id"
  sesion_entreno ||--o{ registro_serie : "sesion_id"
  ejercicio ||--o{ registro_serie : "clave_ejercicio"
  usuario_app ||--o{ registro_peso : "codigo_usuario"
  usuario_app ||--o{ registro_agua : "codigo_usuario"
  usuario_app ||--o{ suscripcion_push : "codigo_usuario"
```
