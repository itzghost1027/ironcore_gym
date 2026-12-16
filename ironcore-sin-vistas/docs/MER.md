# Modelo entidad-relación (3FN)

Versión en imagen para entregar: `MER.png`. Debajo, la misma información en texto (Mermaid).

```mermaid
erDiagram
    PLAN ||--o{ SOCIO : "contrata"
    SOCIO ||--o{ PAGO : "realiza"
    SOCIO ||--o{ INSCRIPCION_CLASE : "se inscribe"
    CLASE ||--o{ INSCRIPCION_CLASE : "tiene"
    ENTRENADOR ||--o{ CLASE : "dicta"

    PLAN {
        int id_plan PK
        varchar nombre
        enum tipo
        decimal precio_base
    }
    SOCIO {
        varchar rut PK
        varchar nombre
        varchar apellido
        varchar correo
        varchar telefono
        date fecha_inscripcion
        int id_plan FK
    }
    ENTRENADOR {
        varchar rut PK
        varchar nombre
        varchar apellido
        varchar correo
        varchar telefono
        varchar especialidad
        decimal sueldo_base
    }
    CLASE {
        int id_clase PK
        varchar nombre
        varchar horario
        int cupo_max
        varchar rut_entrenador FK
    }
    INSCRIPCION_CLASE {
        varchar rut_socio PK, FK
        int id_clase PK, FK
    }
    PAGO {
        int id_pago PK
        decimal monto
        date fecha
        varchar rut_socio FK
    }
```

**Por qué está en 3FN:** cada tabla tiene clave primaria, ningún campo guarda listas
(la relación muchos a muchos socio-clase se resuelve con `inscripcion_clase`) y ningún atributo
depende de otro que no sea la clave (el precio vive en `plan`, no se repite en `socio`).

> Para entregarlo como imagen: pega el bloque en https://mermaid.live y exporta PNG,
> o rehaz el diagrama en Oracle SQL Developer Data Modeler / draw.io si el profe lo pide así.
