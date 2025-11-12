package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

class ProductoMenuTest {

    private ProductoMenu producto1;

    @BeforeEach
    void setUp() {
        producto1 = new ProductoMenu("papas fritas", 5000);
    }

    @Test
    void testGetNombre() {
        assertEquals("papas fritas", producto1.getNombre(), "el nombre no es el esperado");
    }

	@Test 
	void testGetPrecio() {
		assertEquals(5000, producto1.getPrecio(), "el precio no es el esperado");
	}
	
	@Test
	void testGenerarFactura () {
		
		assertEquals ("papas fritas" + "\n" +
				"            " + "5000" + "\n"  , producto1.generarTextoFactura(), "la factura no coincide");
		
		
		
	}
}