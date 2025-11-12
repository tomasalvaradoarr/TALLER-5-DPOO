package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.hamburguesas.excepciones.HamburguesaException;
import uniandes.dpoo.hamburguesas.excepciones.NoHayPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.excepciones.YaHayUnPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import uniandes.dpoo.hamburguesas.mundo.Restaurante;

public class RestauranteTest {

    private Restaurante rest;

    @TempDir
    Path dataDir; // para crear archivos de ingredientes/menu/combos

    @BeforeEach
    void setUp() {
        rest = new Restaurante();
    }

    // Helper para escribir archivos de datos
    private File writeFile(Path dir, String name, String content) throws Exception {
        Path p = dir.resolve(name);
        Files.writeString(p, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return p.toFile();
    }

    @Test
    void gettersIniciales() {
        assertNotNull(rest.getIngredientes());
        assertNotNull(rest.getMenuBase());
        assertNotNull(rest.getMenuCombos());
        // ¡Esto ejecuta la línea roja de return pedidos;
        assertNotNull(rest.getPedidos());
        assertTrue(rest.getPedidos().isEmpty()); // aunque la implementación no agrega al histórico
    }


    @Test
    void iniciarPedidoOk() throws Exception {
        rest.iniciarPedido("Tomas", "Calle 123");
        assertNotNull(rest.getPedidoEnCurso());
        assertEquals("Tomas", rest.getPedidoEnCurso().getNombreCliente());
    }

    @Test
    void iniciarPedidoDuplicado() throws Exception {
        rest.iniciarPedido("A", "Dir A");
        assertThrows(YaHayUnPedidoEnCursoException.class, () -> rest.iniciarPedido("B", "Dir B"));
    }

    @Test
    void cerrarSinPedido() {
        assertThrows(NoHayPedidoEnCursoException.class, () -> rest.cerrarYGuardarPedido());
    }

    @Test
    void cerrarYGuardarPedidoOk() throws Exception {
        // Asegura ./facturas para el camino feliz
        Files.createDirectories(Path.of("./facturas"));

        rest.iniciarPedido("Tomas", "Calle 123");
        Pedido p = rest.getPedidoEnCurso();
        p.agregarProducto(new ProductoMenu("Hamburguesa", 12000));
        p.agregarProducto(new ProductoMenu("Papas", 5000));
        int id = p.getIdPedido();

        rest.cerrarYGuardarPedido();

        assertNull(rest.getPedidoEnCurso(), "Después de cerrar debe quedar null");

        Path ruta = Path.of("./facturas", "factura_" + id + ".txt");
        assertTrue(Files.exists(ruta));
        assertTrue(Files.size(ruta) > 0);

        String contenido = Files.readString(ruta);
        int neto = 12000 + 5000;
        int iva = (int) (neto * 0.19);
        int total = neto + iva;
        assertTrue(contenido.contains("Cliente: Tomas"));
        assertTrue(contenido.contains("Precio Total: " + total));
    }

    @Test
    void cerrarYGuardarPedidoSinCarpeta() throws Exception {
        // Asegura que ./facturas NO exista
        Path facturas = Path.of("./facturas");
        if (Files.exists(facturas)) {
            try (var s = Files.list(facturas)) {
                s.forEach(pp -> { try { Files.deleteIfExists(pp); } catch (Exception ignored) {} });
            } catch (Exception ignored) {}
            try { Files.deleteIfExists(facturas); } catch (Exception ignored) {}
        }

        rest.iniciarPedido("X", "Y");
        rest.getPedidoEnCurso().agregarProducto(new ProductoMenu("Papas", 5000));

        // FileNotFound/IOException según SO; con Exception cubrimos ambos
        assertThrows(Exception.class, () -> rest.cerrarYGuardarPedido());
    }

    @Test
    void cargarArchivosVacios() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "");
        File menu  = writeFile(dataDir, "menu.txt", "");
        File combos= writeFile(dataDir, "combos.txt", "");

        rest.cargarInformacionRestaurante(ing, menu, combos);

        assertTrue(rest.getIngredientes().isEmpty());
        assertTrue(rest.getMenuBase().isEmpty());
        assertTrue(rest.getMenuCombos().isEmpty());
    }

    @Test
    void cargarIgnoraLineasVacias() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "\nQueso;1000\n\nPapas;500\n");
        File menu  = writeFile(dataDir, "menu.txt", "\nHamburguesa;12000\n\nGaseosa;3000\n");
        File combos= writeFile(dataDir, "combos.txt", "\nCombito;10%;Hamburguesa;Gaseosa\n");

        rest.cargarInformacionRestaurante(ing, menu, combos);

        assertEquals(2, rest.getIngredientes().size());
        assertEquals(2, rest.getMenuBase().size());
        assertEquals(1, rest.getMenuCombos().size());
    }

    @Test
    
    void ingredienteRepetido() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "Queso;1000\nQueso;1500\n"); // duplicado
        File menu  = writeFile(dataDir, "menu.txt", "");
        File combos= writeFile(dataDir, "combos.txt", "");

        assertThrows(HamburguesaException.class,
                () -> rest.cargarInformacionRestaurante(ing, menu, combos));
    }

    @Test
   
    void productoBaseRepetido() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "Queso;1000\n");
        File menu  = writeFile(dataDir, "menu.txt", "Hamburguesa;12000\nHamburguesa;13000\n"); // duplicado
        File combos= writeFile(dataDir, "combos.txt", "");

        assertThrows(HamburguesaException.class,
                () -> rest.cargarInformacionRestaurante(ing, menu, combos));
    }

    @Test
   
    void comboProductoFaltante() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "");
        File menu  = writeFile(dataDir, "menu.txt", "Hamburguesa;12000\n");
        File combos= writeFile(dataDir, "combos.txt", "C1;10%;Hamburguesa;Papas\n"); // Papas no está en menú

        assertThrows(HamburguesaException.class,
                () -> rest.cargarInformacionRestaurante(ing, menu, combos));
    }

    @Test
    
    void comboRepetido() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "");
        File menu  = writeFile(dataDir, "menu.txt", "Hamburguesa;12000\nPapas;5000\n");
        File combos= writeFile(dataDir, "combos.txt",
                "C1;10%;Hamburguesa;Papas\nC1;15%;Hamburguesa\n"); // nombre repetido

        assertThrows(HamburguesaException.class,
                () -> rest.cargarInformacionRestaurante(ing, menu, combos));
    }

    @Test
    void comboSinItems() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "");
        File menu  = writeFile(dataDir, "menu.txt", "");
        File combos= writeFile(dataDir, "combos.txt", "SoloNombre;5%\n"); // sin productos

        rest.cargarInformacionRestaurante(ing, menu, combos);

        assertEquals(1, rest.getMenuCombos().size());
        Combo c = rest.getMenuCombos().get(0);
        assertEquals("SoloNombre", c.getNombre());
        assertEquals(0, c.getPrecio());
    }

    @Test
    void descuentoDecimal() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "");
        File menu  = writeFile(dataDir, "menu.txt", "Hamburguesa;12000\nPapas;5000\n");
        File combos= writeFile(dataDir, "combos.txt", "ComboDecimal;12.5%;Hamburguesa;Papas\n");

        rest.cargarInformacionRestaurante(ing, menu, combos);

        Combo c = rest.getMenuCombos().get(0);
        int suma = 12000 + 5000;             // 17000
        int esperado = (int) (suma * (1.0 - 0.125)); // 14875 truncado
        assertEquals(esperado, c.getPrecio());
    }


    @Test
    void gettersDespuesDeCargar() throws Exception {
        File ing   = writeFile(dataDir, "ingredientes.txt", "Queso;1000\n");
        File menu  = writeFile(dataDir, "menu.txt", "Hamburguesa;12000\n");
        File combos= writeFile(dataDir, "combos.txt", "C;10%;Hamburguesa\n");

        rest.cargarInformacionRestaurante(ing, menu, combos);

        assertFalse(rest.getIngredientes().isEmpty());
        assertFalse(rest.getMenuBase().isEmpty());
        assertFalse(rest.getMenuCombos().isEmpty());

        assertTrue(rest.getPedidos().isEmpty());
    }
}
