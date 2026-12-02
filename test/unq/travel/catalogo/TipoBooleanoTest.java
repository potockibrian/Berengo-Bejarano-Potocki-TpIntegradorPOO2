package unq.travel.catalogo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TipoBooleanoTest {

	private TipoAtributo tipo = new TipoBooleano();

	@Test
	void testAceptaVerdaderoYFalso() {

		assertTrue(tipo.esValido("true"));
		assertTrue(tipo.esValido("false"));

	}

	@Test
	void testNoAceptaUnTextoAunqueParezcaBooleano() {

		assertFalse(tipo.esValido("si"));

	}

}
