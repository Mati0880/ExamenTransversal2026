# Modelo entidad-relación - SmartPhone Store

```mermaid
erDiagram
    MARCA ||--o{ SMARTPHONE : "tiene"
    SMARTPHONE ||--o| GAMA_BAJA : "es de gama"
    SMARTPHONE ||--o| GAMA_MEDIA : "es de gama"
    SMARTPHONE ||--o| GAMA_ALTA : "es de gama"

    MARCA {
        int id_marca PK
        varchar nombre UK
        varchar pais_origen
    }
    SMARTPHONE {
        char codigo PK
        varchar modelo
        int precio_base
        smallint almacenamiento_gb
        enum gama
        enum estado
        int id_marca FK
    }
    GAMA_BAJA {
        char codigo PK, FK
        int bateria_mah
        decimal pantalla_pulgadas
    }
    GAMA_MEDIA {
        char codigo PK, FK
        tinyint ram_gb
        smallint camara_mp
    }
    GAMA_ALTA {
        char codigo PK, FK
        tinyint ram_gb
        enum tipo_pantalla
    }
```

## Relaciones
- **MARCA 1 a N SMARTPHONE:** una marca tiene muchos smartphones; cada smartphone pertenece a una sola marca (`smartphone.id_marca`).
- **SMARTPHONE 1 a 0..1 GAMA_x:** cada smartphone tiene exactamente una fila en la tabla de su gama. La clave primaria de la tabla de gama es también clave foránea hacia `smartphone`.

## Correspondencia con el modelo de clases
| Clase Java | Tabla |
|---|---|
| `Marca` | `marca` |
| `Smartphone` (abstracta) | `smartphone` |
| `GamaBaja` | `gama_baja` |
| `GamaMedia` | `gama_media` |
| `GamaAlta` | `gama_alta` |

## Normalización (hasta 3FN)
- **1FN:** todos los atributos son atómicos y no hay grupos repetidos.
- **2FN:** todas las tablas tienen clave primaria simple (`codigo` o `id_marca`), así que no existen dependencias parciales.
- **3FN:** ningún atributo no clave depende de otro atributo no clave. Los datos de la marca (`nombre`, `pais_origen`) están en su propia tabla y no se repiten en cada smartphone. Los datos propios de cada gama están en su tabla, sin columnas vacías.
- **Dato derivado:** el precio de venta no se guarda. Se calcula en Java a partir del precio base y la gama, para no duplicar información.
