# SmartPhone Store — Gestión de Inventario y Ventas

Aplicación de escritorio desarrollada en **Java** y **JavaFX** con persistencia en **MySQL** para gestionar el catálogo, disponibilidad y estados de smartphones nuevos (gama baja, media y alta) de la tienda ficticia **SmartPhone Store**.

---

## Tecnologías y arquitectura

* **Lenguaje y UI:** Java 25, JavaFX 21 (FXML + CSS)
* **Base de datos:** MySQL (XAMPP) mediante JDBC (`mysql-connector-j`)
* **Gestor de dependencias:** Maven
* **Arquitectura:** MVC + Patrón DAO / Repository con inyección de dependencias

---

## Funcionalidades principales

* **Gestión de smartphones (CRUD):** Registro, consulta, edición y eliminación previa confirmación.
* **Clasificación por gama y marca:** Soporte para gama **Baja**, **Media** y **Alta** (con atributos específicos y cálculo polimórfico de precio de venta) asociadas a una **Marca**.
* **Búsqueda y filtrado en tiempo real:** Filtro combinado por código o marca y por gama (`Todos`, `Baja`, `Media`, `Alta`).
* **Control de estados (Variante R1):** Flujo secuencial `Disponible → Reservado → Vendido`, bloqueando edición y eliminación en equipos vendidos.
* **Indicadores en pantalla:** Total de equipos filtrados y suma de precios de venta.

---

## Estructura del proyecto

* `src/main/java/.../app`: Arranque (`MainApp`), navegación entre vistas (`AppNavigator`) y contexto compartido (`AppContext`).
* `src/main/java/.../controller`: Controladores JavaFX (`ListaController`, `FormController`).
* `src/main/java/.../model`: Jerarquía de clases (`Smartphone`, `GamaBaja`, `GamaMedia`, `GamaAlta`), `Marca`, interfaz `Garantizable` y `enums`.
* `src/main/java/.../dao`: Interfaces DAO e implementaciones JDBC con transacciones.
* `src/main/java/.../repository`: Sincronización entre memoria (`ObservableList`), base de datos y reglas de negocio.
* `src/main/java/.../util` y `exception`: Conexión a MySQL (`ConexionBD`), validaciones y excepciones personalizadas.
* `src/main/resources/view`: Vistas `.fxml` y hoja de estilos `styles.css`.
* `sql/` y `docs/`: Script SQL (`smartphone_store.sql`) y Modelo Entidad-Relación (`mer.md`).

---

## Requisitos y ejecución

1. Iniciar **Apache** y **MySQL** en **XAMPP**.
2. Importar el script `sql/smartphone_store.sql` desde phpMyAdmin para crear la base `smartphone_store` y sus datos iniciales.
3. Verificar los parámetros de conexión en `ConexionBD.java` (`localhost:3306`, usuario `root`, sin contraseña por defecto).
4. Ejecutar el proyecto con Maven:
   ```bash
   mvn clean javafx:run
