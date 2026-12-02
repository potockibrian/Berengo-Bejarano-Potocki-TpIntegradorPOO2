package unq.travel.catalogo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TipoFecha implements TipoAtributo {

	@Override
	public boolean esValido(String valor) {

		try {
			LocalDate.parse(valor);
			return true;
		} catch (DateTimeParseException e) {
			return false;
		}

	}

}
