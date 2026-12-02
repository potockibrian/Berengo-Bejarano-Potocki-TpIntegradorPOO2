package unq.travel.catalogo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TipoNumericoTest {

	private TipoAtributo tipo = new TipoNumerico();

	@Test
	void testAceptaNumerosEnteros() {

		assertTrue(tipo.esValido("4"));

	}

	@Test
	void testAceptaNumerosConDecimales() {

		assertTrue(tipo.esValido("4.5"));

	}

	@Test
	void testNoAceptaUnTextoQueNoEsUnNumero() {

		assertFalse(tipo.esValido("cuatro"));

	}

	@Test
	void testNoAceptaUnBooleano() {

		assertFalse(tipo.esValido("true"));

	}

}
