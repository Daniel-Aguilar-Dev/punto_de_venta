# Punto de venta — Frontend

Aplicación React + Vite para operar el sistema de punto de venta conectado al backend Spring Boot de `../back_punto_venta`.

## Requisitos

- Node.js 20.19+ (o 22.12+)
- API Spring Boot en `http://localhost:8080`
- MySQL configurado para la API

## Inicio

```bash
npm install
npm run dev
```

El frontend abre en `http://localhost:5173`. La URL de la API se puede cambiar en `.env.local`:

```env
VITE_API_URL=http://localhost:8080/api
```

## Módulos

- Acceso JWT con renovación automática mediante refresh token
- Resumen de operación y acciones rápidas
- Punto de venta con búsqueda, carrito, métodos de pago y apertura de caja
- Ventas, detalle y registro de pagos adicionales
- Caja, apertura, movimientos y cortes
- Catálogo de productos y categorías
- Existencias, movimientos, ajustes y entradas de mercancía
- Reportes de ventas, productos más vendidos e inventario
- Usuarios y estados de acceso
- Tipos de envase, préstamos y devoluciones

El backend asigna el rol predeterminado al crear usuarios. Algunas secciones requieren rol de administrador según `SecurityConfig`.
