-- Base de datos del sistema Fidecompro
-- el servidor corre este script al iniciar si la base de datos todavía no existe

CREATE DATABASE IF NOT EXISTS fidecompro CHARACTER SET utf8mb4;
USE fidecompro;

-- usuarios que pueden iniciar sesión, la contraseña va cifrada con SHA-256
CREATE TABLE usuarios (
    nombre_usuario VARCHAR(30) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    identificacion VARCHAR(20) NOT NULL UNIQUE,
    telefono VARCHAR(20),
    correo VARCHAR(100),
    contrasena VARCHAR(64) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    activo BOOLEAN NOT NULL
);

CREATE TABLE clientes (
    id INT PRIMARY KEY,
    tipo_identificacion VARCHAR(10) NOT NULL,
    identificacion VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    correo VARCHAR(100),
    direccion VARCHAR(200),
    activo BOOLEAN NOT NULL,
    fecha_registro DATE NOT NULL
);

CREATE TABLE categorias (
    nombre VARCHAR(50) PRIMARY KEY,
    descripcion VARCHAR(200)
);

-- una sola tabla para los tres tipos de producto
-- las columnas que no son del tipo quedan en NULL
CREATE TABLE productos (
    codigo VARCHAR(20) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    valor_compra DECIMAL(12,2) NOT NULL,
    valor_venta DECIMAL(12,2) NOT NULL,
    existencias INT NOT NULL,
    stock_minimo INT NOT NULL,
    activo BOOLEAN NOT NULL,
    fecha_vencimiento DATE NULL,
    canasta_basica BOOLEAN NULL,
    volumen_ml INT NULL,
    retornable BOOLEAN NULL,
    marca VARCHAR(50) NULL,
    presentacion VARCHAR(50) NULL,
    FOREIGN KEY (categoria) REFERENCES categorias(nombre)
);

CREATE TABLE facturas (
    numero INT PRIMARY KEY,
    fecha DATETIME NOT NULL,
    id_cliente INT NOT NULL,
    vendedor VARCHAR(30) NOT NULL,
    metodo_pago VARCHAR(20) NOT NULL,
    estado VARCHAR(10) NOT NULL,
    porcentaje_descuento DECIMAL(5,2) NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id),
    FOREIGN KEY (vendedor) REFERENCES usuarios(nombre_usuario)
);

-- cada línea de la factura, guarda el precio del momento de la venta
CREATE TABLE detalles_factura (
    numero_factura INT NOT NULL,
    codigo_producto VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (numero_factura, codigo_producto),
    FOREIGN KEY (numero_factura) REFERENCES facturas(numero),
    FOREIGN KEY (codigo_producto) REFERENCES productos(codigo)
);

-- historial de las entradas y ajustes de inventario con su motivo
CREATE TABLE ajustes_stock (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_producto VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    motivo VARCHAR(50) NOT NULL,
    fecha DATETIME NOT NULL,
    usuario VARCHAR(30) NOT NULL
);
