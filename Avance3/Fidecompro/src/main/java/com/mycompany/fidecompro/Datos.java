package com.mycompany.fidecompro;
//Estudiante: Luis Fernando Amador Ríos

import java.time.LocalDate;

// mantiene  en memoria todo lo del sistema mientras el programa esta abierto
// en el servidor es la copia principal que se lee de la base de datos
// en la caja es la copia que envía el servidor cada vez que se actualiza una ventana
public class Datos {

    // son static para que todas las ventanas compartan los mismos datos
    public static RegistroUsuarios usuarios = new RegistroUsuarios();
    public static RegistroClientes clientes = new RegistroClientes();
    public static RegistroFacturas facturas = new RegistroFacturas();
    public static Inventario inventario = new Inventario();

    // datos de ejemplo simulando que el sistema ya tienda datos
    public static void cargarDatosDePrueba() {
        usuarios.agregar(new Usuario("Mario Vargas", "8888-0001", "mvargas40621@fidecompro.cr", "1-0452-0981",
                "mrodriguez", "Admin2026", Rol.ADMINISTRADOR));
        usuarios.agregar(new Usuario("Luis Amador", "8888-0002", "lamador30737@fidecompro.cr", "1-1473-0737",
                "amadluis", "Venta2026", Rol.VENDEDOR));

        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-101-456789", "Abastecedor La Esquina S.A.",
                "2222-3344", "compras@laesquina.cr", "San José, Desamparados"));
        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-102-778899", "Minisúper El Ahorro Ltda.",
                "2560-7788", "admin@elahorro.cr", "Heredia centro"));
        clientes.agregar(new Cliente(TipoIdentificacion.FISICA, "1-1234-0567", "Pulpería Doña Ana",
                "8888-1020", "ana.pulperia@gmail.com", "San José, Merced, Barrio México"));
        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-101-334455", "Supermercado La Económica S.A.",
                "2440-1122", "proveeduria@laeconomica.cr", "Alajuela centro"));
        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-102-556677", "Abastecedor Los Hermanos Ltda.",
                "2551-9087", "loshermanos@gmail.com", "Cartago, Paraíso"));
        clientes.agregar(new Cliente(TipoIdentificacion.FISICA, "2-0567-0891", "Pulpería El Carmen",
                "8712-3344", "pulpe.elcarmen@gmail.com", "Alajuela, Grecia"));
        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-101-889900", "Minisúper San Rafael S.A.",
                "2268-4455", "compras@msanrafael.cr", "Heredia, San Rafael"));
        clientes.agregar(new Cliente(TipoIdentificacion.FISICA, "1-0987-0654", "Soda y Pulpería Don Beto",
                "8350-6677", "donbeto.soda@gmail.com", "San José, Tibás"));
        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-102-112233", "Distribuidora El Volcán Ltda.",
                "2479-1010", "ventas@elvolcan.cr", "Alajuela, La Fortuna"));
        clientes.agregar(new Cliente(TipoIdentificacion.FISICA, "5-0321-0456", "Abastecedor Doña Mery",
                "8890-2211", "mery.abastecedor@gmail.com", "Guanacaste, Liberia"));
        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-101-667788", "Minisúper Playa Azul S.A.",
                "2653-3030", "playaazul.compras@gmail.com", "Guanacaste, Tamarindo"));
        clientes.agregar(new Cliente(TipoIdentificacion.FISICA, "7-0145-0789", "Pulpería La Bendición",
                "8456-7788", "labendicion.limon@gmail.com", "Limón centro"));
        clientes.agregar(new Cliente(TipoIdentificacion.JURIDICA, "3-102-445566", "Supermercado El Pueblo Ltda.",
                "2771-5566", "elpueblo.super@gmail.com", "Puntarenas, Pérez Zeledón"));
        clientes.agregar(new Cliente(TipoIdentificacion.FISICA, "3-0456-0123", "Pulpería Los Ángeles",
                "8634-9900", "pulpe.losangeles@gmail.com", "Cartago, Tres Ríos"));
        clientes.agregar(new Cliente(TipoIdentificacion.FISICA, "4-0210-0345", "Abastecedor San Francisco",
                "8299-4433", "abast.sanfrancisco@gmail.com", "Heredia, San Francisco"));

        Categoria abarrotes = new Categoria("Abarrotes", "Granos, aceites, café y alimentos secos");
        Categoria bebidas = new Categoria("Bebidas", "Aguas, refrescos y jugos");
        Categoria limpieza = new Categoria("Limpieza", "Detergentes y productos de limpieza");
        Categoria higiene = new Categoria("Higiene", "Papel higiénico y cuidado personal");
        Categoria lacteos = new Categoria("Lácteos", "Leche, quesos y natillas");
        Categoria snacks = new Categoria("Snacks y confitería", "Galletas, papitas y confites");
        inventario.agregarCategoria(abarrotes);
        inventario.agregarCategoria(bebidas);
        inventario.agregarCategoria(limpieza);
        inventario.agregarCategoria(higiene);
        inventario.agregarCategoria(lacteos);
        inventario.agregarCategoria(snacks);

        LocalDate vence = LocalDate.now().plusMonths(6);
        inventario.agregarProducto(new Abarrote("ABR-0012", "Arroz 99% grano entero 2 kg", abarrotes, 1500, 1950, 18, 25, vence, true));
        inventario.agregarProducto(new Abarrote("ABR-0020", "Aceite vegetal 1 L", abarrotes, 1400, 1890, 12, 15, vence, true));
        inventario.agregarProducto(new Abarrote("ABR-0031", "Café molido 500 g", abarrotes, 2600, 3350, 40, 10, vence, false));
        inventario.agregarProducto(new Bebida("BEB-0110", "Agua 600 ml (caja 24)", bebidas, 5200, 6900, 50, 10, 600, false));
        inventario.agregarProducto(new Bebida("BEB-0101", "Refresco cola 3 L (caja 6)", bebidas, 7400, 9300, 64, 12, 3000, true));
        inventario.agregarProducto(new ArticuloHogar("LIM-0230", "Detergente en polvo 3 kg", limpieza, 4100, 5400, 9, 10, "Ariel", "Bolsa 3 kg"));
        inventario.agregarProducto(new ArticuloHogar("HIG-0045", "Papel higiénico 24 rollos", higiene, 6900, 8750, 120, 20, "Nevax", "Paquete 24"));
        inventario.agregarProducto(new Abarrote("ABR-0040", "Frijoles negros 900 g", abarrotes, 1100, 1450, 60, 20, vence, true));
        inventario.agregarProducto(new Abarrote("ABR-0041", "Azúcar blanca 2 kg", abarrotes, 1300, 1700, 75, 20, vence, true));
        inventario.agregarProducto(new Abarrote("ABR-0042", "Sal 1 kg", abarrotes, 300, 450, 90, 15, vence, true));
        inventario.agregarProducto(new Abarrote("ABR-0043", "Atún en agua 140 g (paquete 3)", abarrotes, 1800, 2350, 45, 15, vence, false));
        inventario.agregarProducto(new Abarrote("ABR-0044", "Espagueti 250 g", abarrotes, 400, 590, 110, 30, vence, false));
        inventario.agregarProducto(new Abarrote("ABR-0045", "Harina de trigo 1 kg", abarrotes, 700, 950, 8, 12, vence, true));
        inventario.agregarProducto(new Bebida("BEB-0120", "Jugo de naranja 1 L (caja 12)", bebidas, 9800, 12500, 30, 8, 1000, false));
        inventario.agregarProducto(new Bebida("BEB-0121", "Bebida energética 473 ml (caja 24)", bebidas, 18500, 23900, 20, 6, 473, false));
        inventario.agregarProducto(new Bebida("BEB-0122", "Té frío limón 500 ml (caja 12)", bebidas, 6100, 7900, 35, 10, 500, false));
        inventario.agregarProducto(new Bebida("BEB-0123", "Refresco naranja 2 L (caja 6)", bebidas, 6800, 8600, 5, 8, 2000, true));
        inventario.agregarProducto(new ArticuloHogar("LIM-0231", "Cloro 1 galón", limpieza, 1700, 2250, 40, 10, "Clorox", "Botella 3.8 L"));
        inventario.agregarProducto(new ArticuloHogar("LIM-0232", "Lavaplatos en crema 900 g", limpieza, 1500, 1990, 55, 15, "Axion", "Tarro 900 g"));
        inventario.agregarProducto(new ArticuloHogar("LIM-0233", "Desinfectante lavanda 1 L", limpieza, 1200, 1650, 32, 10, "Fabuloso", "Botella 1 L"));
        inventario.agregarProducto(new ArticuloHogar("HIG-0046", "Jabón de baño (paquete 3)", higiene, 1100, 1490, 70, 20, "Protex", "Paquete 3"));
        inventario.agregarProducto(new ArticuloHogar("HIG-0047", "Pasta dental 100 ml", higiene, 900, 1290, 60, 15, "Colgate", "Tubo 100 ml"));
        inventario.agregarProducto(new ArticuloHogar("HIG-0048", "Shampoo 400 ml", higiene, 2100, 2790, 25, 10, "Sedal", "Botella 400 ml"));
        inventario.agregarProducto(new Abarrote("LAC-0010", "Leche entera 1 L (caja 12)", lacteos, 9000, 11400, 40, 10, LocalDate.now().plusDays(20), true));
        inventario.agregarProducto(new Abarrote("LAC-0011", "Queso tierno 500 g", lacteos, 2300, 2950, 18, 8, LocalDate.now().plusDays(15), false));
        inventario.agregarProducto(new Abarrote("LAC-0012", "Natilla 500 ml", lacteos, 1100, 1450, 22, 10, LocalDate.now().plusDays(25), false));
        inventario.agregarProducto(new Abarrote("SNK-0001", "Galletas de soda (paquete 12)", snacks, 2400, 3150, 50, 15, vence, false));
        inventario.agregarProducto(new Abarrote("SNK-0002", "Papitas tostadas 150 g (caja 12)", snacks, 7200, 9300, 26, 8, vence, false));
        inventario.agregarProducto(new Abarrote("SNK-0003", "Chocolates surtidos (bolsa 50)", snacks, 4800, 6200, 6, 10, vence, false));
    }
}
