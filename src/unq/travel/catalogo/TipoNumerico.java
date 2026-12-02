package unq.travel.catalogo;

public class TipoNumerico implements TipoAtributo {

	@Override
	public boolean esValido(String valor) {

		try {
			Double.valueOf(valor);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}

	}

}
