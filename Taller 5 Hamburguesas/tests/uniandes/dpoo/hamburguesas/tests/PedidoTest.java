package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class PedidoTest {
	
		private Pedido pedido1;
		
		
		
		@BeforeEach 
		void setUp () {
			
			pedido1 = new Pedido ( "Cristiano Ronaldo", "La finca, Casa 1, Madrid");
			
			ProductoMenu h = new ProductoMenu ("Hamburgesa", 35000);
			ProductoMenu g = new ProductoMenu ("gaseosa", 5000);
			
			pedido1.agregarProducto(h);
			pedido1.agregarProducto(g);
		}
		
		@Test 
		void testGetPedidoId () {
			
			// dos pedidos consecutivos el id del segudo debe ser 
			// el primero + 1
			
			Pedido x = new Pedido ("abc", "dfg");
			
			Pedido y = new Pedido ("hij", "mlk");
			
			assertEquals (x.getIdPedido()+1, y.getIdPedido(), "el id del primer pedido debe ser el pasado + 1");

		}
		
		@Test 
		void testGetNombreCliente () {
			
			assertEquals ("Cristiano Ronaldo", pedido1.getNombreCliente(), "el nombre del cliente no coincide");

		}
		
		@Test
		
		void testAgregrarProducto () {
			
			ProductoMenu h2 = new ProductoMenu ("Hamburguesa doble", 50000);
			
			pedido1.agregarProducto(h2);
			
			assertTrue(pedido1.getProductos().contains(h2), "el pedido no incluye el producto agregado");

		}
		
		@Test
		
		void testGetPrecioTotalPedido () {
			
			assertEquals (47600, pedido1.getPrecioTotalPedido(), "el precio no coincide");

		}
		
		@Test 
		
		void testPedidoVacio () {
			
		Pedido vacio = new Pedido ("Linus", "Torvald");
		
		assertEquals (0, vacio.getProductos().size(), "un pedido vacio no debe contener elementos ");
		
		assertTrue (vacio.getProductos().isEmpty(), "un pedido vacio no debe contener elementos");
		
		assertEquals (0, vacio.getPrecioTotalPedido(), "el precio total de un pedido vacio debe ser 0");
		
		}
		
		@Test 
		
		void testGenerarTextoFactura () {
			
			
			String factura = pedido1.generarTextoFactura();
			
			assertTrue(factura.contains("Cliente: Cristiano Ronaldo"), "La factura no contiene el nombre del cliente");
			
			assertTrue(factura.contains("Dirección: La finca, Casa 1, Madrid"), "la factura no contiene la dirrecion");
			
			assertTrue(factura.contains("----------------"), "la factura no contiene los separadores");
			
			int neto = 35000 + 5000;
			
			assertTrue(factura.contains("Precio Neto:  " + neto), "La factura no contiene el neto correcto");
			
			int iva = (int) ((35000*0.19) + (5000*0.19));
			
			assertTrue (factura.contains("IVA:          " + iva), "La factura no contiene el iva correcto");
			
			int total = neto + iva;
			
			assertTrue (factura.contains("Precio Total: " + total), "La factura no contiene el total correcto");
			
		}
		
		@Test 
		
		void testGuardarFactura () throws Exception {
			
			try {
			
			// esto me crea el path (que es como la dirrecion) de un archivo tempotal;
			
			
			Path tmp = Files.createTempFile("factura-", ".txt");
			
			// QUE ES FILE ? --> es la forma antigua que tambien representa la ruta (dirrecion) del archivo 
			// Convierte la ruta moderna (Path) a la representación antigua (File) sin copiar ni crear nada extra.
			// Siguen apuntando al mismo archivo. Solo cambia el “envoltorio” (el tipo de objeto).
			// se convierte a file porque GuardarFactura espera un file 
			
			File archivo = tmp.toFile();
			
			// borra el archivo cuando termine el test
			
			archivo.deleteOnExit();
			
			// llama a guardar factura 
			// Por dentro, tu Pedido arma el texto de la factura y lo escribe en ese archivo usando PrintWriter.
			
			pedido1.guardarFactura(archivo);
			
			// verifica la existencia del archivo 
			
			assertTrue(Files.exists(tmp), "el archivo no existe");
			
			// File.size da el size en bytes del archivo 
			// createTempFile genera un archivo con 0 bytes 
			// por ende si hay mas de 0 bytes signifca que se escribio algo en el archivo 
			
			assertTrue(Files.size(tmp) > 0, "guardarFactura no escribio nada en el archivo");
			
			// Lee todo el contenido del archivo apuntado por 'tmp' (Path) y lo devuelve como un String.
			// Usa la API moderna NIO (Files.readString) y por defecto decodifica en UTF-8.
			// Requiere que el archivo exista y tenga permisos de lectura; si falla, lanza IOException.
			// Es conveniente para archivos pequeños/medianos (carga todo en memoria de una vez).
			// Alternativa con charset explícito (más robusto): Files.readString(tmp, StandardCharsets.UTF_8)
			
			String contenido = Files.readString(tmp);
			
			assertTrue (contenido.contains("Cliente: Cristiano Ronaldo"), "La factura no contiene el nombre del cliente");
			
			assertTrue(contenido.contains("Dirección: La finca, Casa 1, Madrid"), "la factura no contiene la dirrecion");
			
			assertTrue(contenido.contains("----------------"), "la factura no contiene los separadores");
			
			int neto = 35000 + 5000;
			
			assertTrue(contenido.contains("Precio Neto:  " + neto), "La factura no contiene el neto correcto");
			
			int iva = (int) ((35000*0.19) + (5000*0.19));
			
			assertTrue (contenido.contains("IVA:          " + iva), "La factura no contiene el iva correcto");
			
			int total = neto + iva;
			
			assertTrue (contenido.contains("Precio Total: " + total), "La factura no contiene el total correcto");
			
			
			} catch (Exception e) {
				
				fail ("No deberia lanzar excepciones al guardar/leer la factura" + e.getMessage());
				
			}
			
		}
			

	}
