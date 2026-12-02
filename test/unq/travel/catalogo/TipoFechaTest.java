package unq.travel.catalogo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TipoFechaTest {

	private TipoAtributo tipo = new TipoFecha();

	@Test
	void testAceptaUnaFecha() {

		assertTrue(tipo.esValido("2026-11-12"));

	}

	@Test
	void testNoAceptaUnaFechaConOtroFormato() {

		assertFalse(tipo.esValido("12/11/2026"));

	}

	@Test
	void testNoAceptaUnTextoQueNoEsUnaFecha() {

		assertFalse(tipo.esValido("mañana"));

	}

}
