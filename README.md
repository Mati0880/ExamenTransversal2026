# SmartPhone Store — Gestión de Inventario y Ventas

Aplicación de escritorio desarrollada en **Java** y **JavaFX** con persistencia en **MySQL** para gestionar el catálogo, disponibilidad y estados de smartphones nuevos (gama baja, media y alta) de la tienda ficticia **SmartPhone Store**[span_1](start_span)[span_1](end_span)[span_2](start_span)[span_2](end_span).

---

## Tecnologías y arquitectura

* **Lenguaje y UI:** Java 25, JavaFX 21 (FXML + CSS)[span_3](start_span)[span_3](end_span)[span_4](start_span)[span_4](end_span)
* **Base de datos:** MySQL (XAMPP) mediante JDBC (`mysql-connector-j`)[span_5](start_span)[span_5](end_span)[span_6](start_span)[span_6](end_span)[span_7](start_span)[span_7](end_span)
* **Gestor de dependencias:** Maven[span_8](start_span)[span_8](end_span)
* **Arquitectura:** MVC + Patrón DAO / Repository con inyección de dependencias[span_9](start_span)[span_9](end_span)[span_10](start_span)[span_10](end_span)[span_11](start_span)[span_11](end_span)

---

## Funcionalidades principales

* **Gestión de smartphones (CRUD):** Registro, consulta, edición y eliminación previa confirmación[span_12](start_span)[span_12](end_span)[span_13](start_span)[span_13](end_span).
* **Clasificación por gama y marca:** Soporte para gama **Baja**, **Media** y **Alta** (con atributos específicos y cálculo polimórfico de precio de venta) asociadas a una **Marca**[span_14](start_span)[span_14](end_span)[span_15](start_span)[span_15](end_span)[span_16](start_span)[span_16](end_span).
* **Búsqueda y filtrado en tiempo real:** Filtro combinado por código o marca y por gama (`Todos`, `Baja`, `Media`, `Alta`)[span_17](start_span)[span_17](end_span)[span_18](start_span)[span_18](end_span).
* **Control de estados (Variante R1):** Flujo secuencial `Disponible → Reservado → Vendido`, bloqueando edición y eliminación en equipos vendidos[span_19](start_span)[span_19](end_span)[span_20](start_span)[span_20](end_span).
* **Indicadores en pantalla:** Total de equipos filtrados y suma de precios de venta[span_21](start_span)[span_21](end_span)[span_22](start_span)[span_22](end_span).

---

## Estructura del proyecto

* `src/main/java/.../app`: Arranque (`MainApp`), navegación entre vistas (`AppNavigator`) y contexto compartido (`AppContext`)[span_23](start_span)[span_23](end_span)[span_24](start_span)[span_24](end_span).
* `src/main/java/.../controller`: Controladores JavaFX (`ListaController`, `FormController`)[span_25](start_span)[span_25](end_span).
* `src/main/java/.../model`: Jerarquía de clases (`Smartphone`, `GamaBaja`, `GamaMedia`, `GamaAlta`), `Marca`, interfaz `Garantizable` y `enums`[span_26](start_span)[span_26](end_span).
* `src/main/java/.../dao`: Interfaces DAO e implementaciones JDBC con transacciones[span_27](start_span)[span_27](end_span)[span_28](start_span)[span_28](end_span).
* `src/main/java/.../repository`: Sincronización entre memoria (`ObservableList`), base de datos y reglas de negocio[span_29](start_span)[span_29](end_span)[span_30](start_span)[span_30](end_span).
* `src/main/java/.../util` y `exception`: Conexión a MySQL (`ConexionBD`), validaciones y excepciones personalizadas[span_31](start_span)[span_31](end_span).
* `src/main/resources/view`: Vistas `.fxml` y hoja de estilos `styles.css`[span_32](start_span)[span_32](end_span)[span_33](start_span)[span_33](end_span).
* `sql/` y `docs/`: Script SQL (`smartphone_store.sql`) y Modelo Entidad-Relación (`mer.md`)[span_34](start_span)[span_34](end_span).

---

## Requisitos y ejecución

1. Iniciar **Apache** y **MySQL** en **XAMPP**[span_35](start_span)[span_35](end_span)[span_36](start_span)[span_36](end_span).
2. Importar el script `sql/smartphone_store.sql` desde phpMyAdmin para crear la base `smartphone_store` y sus datos iniciales[span_37](start_span)[span_37](end_span)[span_38](start_span)[span_38](end_span).
3. Verificar los parámetros de conexión en `ConexionBD.java` (`localhost:3306`, usuario `root`, sin contraseña por defecto)[span_39](start_span)[span_39](end_span).
4. Ejecutar el proyecto con Maven:
   ```bash
   mvn clean javafx:run
