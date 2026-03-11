-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 15-06-2025 a las 05:04:57
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12
--
-- Base de datos: `elktire`
-- Sistema de gestión para la pizzería "El Ktire"
--

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `elktire`
--

CREATE DATABASE IF NOT EXISTS `elktire` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `elktire`;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `clientes`
--

CREATE TABLE `clientes` (
  `cedula` varchar(10) NOT NULL COMMENT 'Cédula del cliente',
  `nombre` varchar(15) NOT NULL COMMENT 'Nombre del cliente',
  `apellido` varchar(15) NOT NULL COMMENT 'Apellido del cliente',
  `telefono` varchar(15) NOT NULL COMMENT 'Número Telefónico del cliente',
  `direccion` varchar(100) NOT NULL COMMENT 'Dirección del domicilio del cliente'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `contproducto`
-- Control de inventario de ingredientes para pizzas
--

CREATE TABLE `contproducto` (
  `nomIngrediente` varchar(20) NOT NULL COMMENT 'Nombre del ingrediente',
  `stockDisponible` float NOT NULL COMMENT 'Cantidad disponible en inventario'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `detalles`
-- Detalles de los productos en cada factura
--

CREATE TABLE `detalles` (
  `codFactura` varchar(15) NOT NULL COMMENT 'Código de la factura',
  `codProducto` varchar(10) NOT NULL COMMENT 'Código del producto (pizza, bebida, etc.)',
  `cantidad` varchar(50) NOT NULL COMMENT 'Cantidad a llevar',
  `precio` decimal(10,2) NOT NULL COMMENT 'Precio total',
  PRIMARY KEY (`codFactura`,`codProducto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `empleado`
-- Empleados de la pizzería (cajeros y administradores)
--

CREATE TABLE `empleado` (
  `emp_codigo` varchar(10) NOT NULL COMMENT 'Código del empleado',
  `emp_cedula` varchar(10) NOT NULL COMMENT 'Cédula del empleado',
  `usuario` varchar(20) NOT NULL COMMENT 'Nombre de usuario para login',
  `contrasenia` varchar(255) NOT NULL COMMENT 'Contraseña del empleado',
  `emp_nombre1` varchar(15) NOT NULL COMMENT 'Nombre del empleado',
  `emp_nombre2` varchar(15) NOT NULL COMMENT '2do Nombre del empleado',
  `emp_apellido1` varchar(15) NOT NULL COMMENT 'Apellido del empleado',
  `emp_apellido2` varchar(15) NOT NULL COMMENT '2do Apellido del empleado',
  `emp_telefono` varchar(15) NOT NULL COMMENT 'Número telefónico del empleado',
  `emp_direccion` varchar(100) NOT NULL COMMENT 'Dirección del domicilio del empleado',
  `emp_rol` varchar(20) DEFAULT 'cajero' COMMENT 'Rol del empleado: cajero o administrador'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `factura`
-- Facturas de pedidos de la pizzería
--

CREATE TABLE `factura` (
  `codFactura` varchar(10) NOT NULL COMMENT 'Código de la factura',
  `cl_cedula` varchar(10) NOT NULL COMMENT 'Cédula del cliente',
  `emp_codigo` varchar(10) NOT NULL COMMENT 'Código del empleado (cajero)',
  `detalles` text NOT NULL COMMENT 'Detalles de la factura',
  `precioTotal` float NOT NULL COMMENT 'Precio final de la factura',
  `fecha` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha y hora de la factura'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `productos`
-- Productos de la pizzería (pizzas, bebidas, complementos)
--

CREATE TABLE `productos` (
  `codProducto` varchar(10) NOT NULL COMMENT 'Código del producto',
  `nomProducto` varchar(20) NOT NULL COMMENT 'Nombre del producto',
  `precioProducto` decimal(10,2) NOT NULL COMMENT 'Precio del producto',
  `tipoProducto` varchar(10) NOT NULL COMMENT 'Tipo de producto (pizza, bebida, complemento)',
  `nomIngrediente` varchar(20) NOT NULL COMMENT 'Nombre del ingrediente principal'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Índices para tablas volcadas
--

-- 
-- Indices de la tabla `clientes`
--
ALTER TABLE `clientes`
  ADD PRIMARY KEY (`cedula`);

--
-- Indices de la tabla `contproducto`
--
ALTER TABLE `contproducto`
  ADD PRIMARY KEY (`nomIngrediente`);

--
-- Indices de la tabla `detalles`
--
ALTER TABLE `detalles`
  ADD KEY `codProducto` (`codProducto`);

--
-- Indices de la tabla `empleado`
--
ALTER TABLE `empleado`
  ADD PRIMARY KEY (`emp_codigo`),
  ADD UNIQUE KEY `emp_cedula` (`emp_cedula`),
  ADD UNIQUE KEY `usuario` (`usuario`);

--
-- Indices de la tabla `factura`
--
ALTER TABLE `factura`
  ADD PRIMARY KEY (`codFactura`),
  ADD KEY `cl_cedula` (`cl_cedula`),
  ADD KEY `emp_codigo` (`emp_codigo`);

--
-- Indices de la tabla `productos`
--
ALTER TABLE `productos`
  ADD PRIMARY KEY (`codProducto`),
  ADD KEY `codProducto` (`codProducto`),
  ADD KEY `codProducto_2` (`codProducto`),
  ADD KEY `nomIngrediente` (`nomIngrediente`);

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `detalles`
--
ALTER TABLE `detalles`
  ADD CONSTRAINT `detalles_ibfk_1` FOREIGN KEY (`codFactura`) REFERENCES `factura` (`codFactura`),
  ADD CONSTRAINT `detalles_ibfk_2` FOREIGN KEY (`codProducto`) REFERENCES `productos` (`codProducto`);

--
-- Filtros para la tabla `factura`
--
ALTER TABLE `factura`
  ADD CONSTRAINT `factura_ibfk_1` FOREIGN KEY (`cl_cedula`) REFERENCES `clientes` (`cedula`),
  ADD CONSTRAINT `factura_ibfk_2` FOREIGN KEY (`emp_codigo`) REFERENCES `empleado` (`emp_codigo`);

--
-- Filtros para la tabla `productos`
--
ALTER TABLE `productos`
  ADD CONSTRAINT `productos_ibfk_1` FOREIGN KEY (`nomIngrediente`) REFERENCES `contproducto` (`nomIngrediente`);

COMMIT;

-- --------------------------------------------------------
--
-- Datos de ejemplo para la tabla `empleado`
-- Usuarios de prueba para el sistema
--

INSERT INTO `empleado` 
(`emp_codigo`, `emp_cedula`, `usuario`, `contrasenia`, `emp_nombre1`, `emp_nombre2`, `emp_apellido1`, `emp_apellido2`, `emp_telefono`, `emp_direccion`, `emp_rol`) 
VALUES 
('EMP001', '1234567890', 'admin', 'admin123', 'Juan', 'Carlos', 'Pérez', 'García', '5551234567', 'Calle Principal 123', 'administrador'),
('EMP002', '0987654321', 'cajero1', 'cajero123', 'María', 'Ana', 'López', 'Martínez', '5559876543', 'Avenida Central 456', 'cajero'),
('EMP003', '1122334455', 'cajero2', 'cajero456', 'Pedro', 'Luis', 'González', 'Sánchez', '5551122334', 'Boulevard Norte 789', 'cajero');

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;


