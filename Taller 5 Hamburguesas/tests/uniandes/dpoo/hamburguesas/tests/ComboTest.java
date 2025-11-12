package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ComboTest {

	private Combo combo1;
	private ArrayList <ProductoMenu> items;
	private double descuento;
	private String nombre;
	
	
	
	@BeforeEach
	
	void setUp () {
		
		nombre = "Travis Scott meal";
		descuento = 0.1;
		
		items =  new ArrayList<> (); // debo inicar items aca  para que antes de cada tests este vacio
		
		ProductoMenu h = new ProductoMenu ("Hamburgesa", 35000);
		
		items.add(h);
		
		ProductoMenu p = new ProductoMenu ("papas fritas", 10000);
		
		items.add(p);
		
		ProductoMenu g = new ProductoMenu ("gaseosa", 5000);
		
		items.add(g);
		
		combo1 = new Combo(nombre,descuento,items);
		
	}
		
	@Test 
	void testGetNombre () {
		
		assertEquals ("Travis Scott meal", combo1.getNombre(), "el nombre no coincide");
		
	}
	
	@Test
	void testGetPrecio () {
		
		assertEquals (45000, combo1.getPrecio(), "el precio no coincide");
		
	}
	
	@Test 
	
	void testGenerarFactura () {
		
		String factura = combo1.generarTextoFactura();
		
		assertTrue (factura.contains("Travis Scott meal"));
		
		assertTrue (factura.contains("0.1"));
		
		assertTrue (factura.contains("45000"));
		
	}
	
}
