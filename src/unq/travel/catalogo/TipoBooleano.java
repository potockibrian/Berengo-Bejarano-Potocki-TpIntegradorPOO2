package unq.travel.catalogo;

public class TipoBooleano implements TipoAtributo {

	@Override
	public boolean esValido(String valor) {

		return valor.equals("true") || valor.equals("false");

	}

}
