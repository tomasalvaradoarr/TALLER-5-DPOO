package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoAjustadoTest {
	

	private ProductoMenu base;
	private ProductoAjustado productoAjustado1;
	
	
	@BeforeEach 

	void setUp() {
		
		base = new ProductoMenu ("Hamburgesa", 50000);
		productoAjustado1 = new ProductoAjustado(base);
		
	}
	
	@Test
	
	void testGetNombreBase () {
		
		assertEquals ("Hamburgesa", productoAjustado1.getNombre(), "el nombre del producto base no coincide");

	}
	
	@Test
	void testGetPreciosinCambios () {
		
		assertEquals (50000, productoAjustado1.getPrecio(), "el precio no coincide");
		
	}
	
	@Test
	void testGetPrecioAjustado () {
		
		Ingrediente a = new Ingrediente ("carne", 15000);
		
		productoAjustado1.agregarIngrediente(a);
		
		Ingrediente e = new Ingrediente ("cebolla", 500);
		
		productoAjustado1.eliminarIngrediente(e);
		
		assertEquals (65000,productoAjustado1.getPrecio(), "el precio no coincide");
		
		
		
	}
	
	@Test 
	
	// se implementa con assertionTrue para verificar si aparecen los componentes 
	// y no verificar los espacios y eso 
	
	void testGenerarTextoFactura () {
		
		Ingrediente a = new Ingrediente ("carne", 15000);
		
		productoAjustado1.agregarIngrediente(a);
		
		Ingrediente e = new Ingrediente ("cebolla", 500);
		
		productoAjustado1.eliminarIngrediente(e);
		
		String factura = productoAjustado1.generarTextoFactura();
		
		assertTrue(factura.contains("-cebolla"), "no incluye el elemento eliminado");
		
		assertTrue (factura.contains("+carne"), "no incluye el elemento agredado");
		
		assertTrue (factura.contains("15000"), "no inclue el precio del elemento agregado");
		

	}
	
	
}


	
	
	
	

