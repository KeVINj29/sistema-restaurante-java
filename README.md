# Sistema Integral de Gestión para Restaurante (Java SE + MySQL)

Aplicación de escritorio multiusuario construida en **Java SE (Swing)** y **MySQL** bajo arquitectura orientada a objetos y **patrón DAO**.

## Funcionalidades principales
- **Control de acceso RBAC:** Autenticación y gestión de privilegios por rol (administración, cajero, mesero, cocina).
- **Salas, mesas y comandas:** Flujo operativo entre meseros, cocina y caja en tiempo real.
- **Inventario y productos:** Catálogo y control de existencias conectado a MySQL.
- **Caja y nómina:** Registro de ingresos/cortes y cálculo de sueldos por horarios de empleados.

## Estructura (`src/`)
- `Main/` — Punto de entrada (`Principal.java`)
- `Interfaz/` — Vistas Swing (`Login.java`, `Sistema.java`)
- `Modelo/` — Entidades y DAOs (`Conexion.java`, `OrderDao.java`, `CookDao.java`, `CashDao.java`, `RolDao.java`, `EmpleadoDao.java`, etc.)

## Configuración de base de datos
Configura las variables de entorno antes de ejecutar (o usa MySQL local en el puerto `3306` con la base `proyecto`):
- `RESTAURANT_DB_URL` (default: `jdbc:mysql://localhost:3306/proyecto`)
- `RESTAURANT_DB_USER` (default: `root`)
- `RESTAURANT_DB_PASSWORD`
