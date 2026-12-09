# Taller Mecánico & Repuestos AutoFix

Aplicación Full Stack para la gestión integral de un taller mecánico y venta de repuestos en línea, desarrollada con **Spring Boot 3 (Java 21)**, **H2 Database** y **React (Vite + Bootstrap 5)**.

## Características Principales
- **Portada Comercial y Catálogo Público:** Visualización en tiempo real de repuestos, servicios de taller y sucursales sin necesidad de registro previo.
- **Carrito de Compras y Checkout Real:** Control de stock máximo por producto, cálculo automático de Subtotal e IVA (19%), formulario de compra, emisión de comprobante electrónico y descuento real de inventario en base de datos H2.
- **Control de Acceso por Roles (`ADMIN` / `CLIENTE`):**
  - **Administrador:** Gestión completa (CRUD) de Repuestos, Servicios, Sucursales, Mecánicos, Clientes, Vehículos y Órdenes de Trabajo.
  - **Cliente:** Navegación del catálogo, compras en el carrito y consulta en modo lectura.
- **Base de Datos Precargada (`DataSeeder`):** Al iniciar el backend se crean automáticamente las 8 tablas relacionales en H2 y se cargan datos iniciales de prueba.

## Credenciales de Prueba
| Rol | Usuario | Contraseña | Permisos |
| :--- | :--- | :--- | :--- |
| **Administrador** | `admin` | `admin123` | CRUD completo de inventario, catálogo y taller |
| **Cliente** | `cliente` | `cliente123` | Compra de repuestos y consulta de catálogo |

## Instrucciones de Ejecución

### 1. Backend (Spring Boot)
Requisitos: **JDK 21** instalado.
```bash
cd taller-autofix-backend
./mvnw spring-boot:run
