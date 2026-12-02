package unq.travel.catalogo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TipoTextoTest {

	private TipoAtributo tipo = new TipoTexto();

	@Test
	void testAceptaUnTexto() {

		assertTrue(tipo.esValido("Se permiten mascotas"));

	}

	@Test
	void testAceptaCualquierValorPorqueTodoSePuedeEscribirComoTexto() {

		assertTrue(tipo.esValido("4"));

	}

}
