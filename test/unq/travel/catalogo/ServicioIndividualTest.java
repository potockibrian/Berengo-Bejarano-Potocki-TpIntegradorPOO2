package unq.travel.catalogo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import unq.travel.cupos.CalendarioDeCupos;
import unq.travel.cupos.Cupo;
import unq.travel.cupos.RangoDeFechas;

class ServicioIndividualTest {

	private LocalDate fecha1 = LocalDate.of(2026, 1, 1);
	private LocalDate fecha2 = LocalDate.of(2026, 1, 2);
	private LocalDate fecha3 = LocalDate.of(2026, 1, 3);
	private LocalDate fecha4 = LocalDate.of(2026, 1, 4);
	
	private RangoDeFechas periodo1 = new RangoDeFechas(fecha2, fecha3);
	private RangoDeFechas periodo2 = new RangoDeFechas(fecha1, fecha4);

	private ServicioIndividual hotelSinDescuento;
	private ServicioIndividual hotelConDescuento;
	private ServicioIndividual hotelConOtraCategoria;
	private RangoDeFechas periodo;
	private CalendarioDeCupos calendario;
	private AtributoDinamico obligatorio;
	private AtributoDinamico opcional;
	private int valor;
	private TipoAtributo tipo;
	private Cupo cupo1;
	private Cupo cupo2;
	
	@BeforeEach
	void setUp() {

		valor = 10;
		tipo = new TipoNumerico();
		periodo = mock(RangoDeFechas.class);
		calendario = mock(CalendarioDeCupos.class);
		
		obligatorio = new AtributoDinamico("CapacidadMaxima", true, tipo, valor);
		opcional = new AtributoDinamico("RatingEstrellas", false, tipo, valor);
		
		hotelSinDescuento = new ServicioIndividual("Noche de Hotel Central", "Habitación doble con desayuno",
				"HTL-001", "Hoteles Centro SA", Categoria.ALOJAMIENTO, 15000f, 0f, calendario);

		hotelConDescuento = new ServicioIndividual("Noche de Hotel Central", "Habitación doble con desayuno",
				"HTL-001", "Hoteles Centro SA", Categoria.ALOJAMIENTO, 15000f, 0.20f, calendario);
		
		hotelConOtraCategoria = new ServicioIndividual("Noche de Hotel Central", "Habitación doble con desayuno",
				"HTL-001", "Hoteles Centro SA", Categoria.TRASLADO, 15000f, 0f, calendario);
	
	}

	@Test
	void testCuposEnPeriodoDeCategoria() {
		
		when(calendario.cuposEnPeriodo(periodo1)).thenReturn(cupo1);
		
		assertEquals(cupo1, hotelConDescuento.cuposEnPeriodoDeCategoria(periodo1, Categoria.ALOJAMIENTO));
		
		assertEquals(0, hotelConOtraCategoria.cuposEnPeriodoDeCategoria(periodo1, Categoria.ALOJAMIENTO).getTopeMaximo());
		
	}
	
	@Test
	void testCantidadYTotalCobradoDeVentasEnPeriodo() {
		
		hotelConDescuento.agregarCupoEnPeriodo(periodo1, 1);
		
		hotelConDescuento.reservar(periodo1);
		
		assertEquals(1, hotelConDescuento.cantidadYTotalCobradoDeVentasEnPeriodo(periodo1).cantidadVentas());
		assertEquals(hotelConDescuento.getPrecioFinal(), hotelConDescuento.cantidadYTotalCobradoDeVentasEnPeriodo(periodo1).precioPagado());
		assertEquals(periodo1.fechas(), hotelConDescuento.cantidadYTotalCobradoDeVentasEnPeriodo(periodo1).periodo().fechas());
		
	}
	
	@Test
	void testElPrecioFinalSinDescuentoEsIgualAlPrecioBase() {

		assertEquals(15000f, hotelSinDescuento.getPrecioBase(), 0.01f);
		assertEquals(15000f, hotelSinDescuento.getPrecioFinal(), 0.01f);

	}

	@Test
	void testElPrecioFinalConDescuentoAplicaElPorcentaje() {

		assertEquals(12000f, hotelConDescuento.getPrecioFinal(), 0.01f);

	}

	@Test
	void testElDescuentoNoModificaElPrecioBase() {

		assertEquals(15000f, hotelConDescuento.getPrecioBase(), 0.01f);

	}

	@Test
	void testEsDeLaCategoriaQueTieneAsignada() {

		assertTrue(hotelSinDescuento.esDeCategoria(Categoria.ALOJAMIENTO));

	}

	@Test
	void testNoEsDeUnaCategoriaDistinta() {

		assertFalse(hotelSinDescuento.esDeCategoria(Categoria.EXCURSION));

	}

	@Test
	void testTieneDisponibilidadCuandoSuCalendarioTieneCupoEnElPeriodo() {

		when(calendario.tieneDisponibilidad(periodo)).thenReturn(true);

		assertTrue(hotelSinDescuento.tieneDisponibilidad(periodo));

	}

	@Test
	void testNoTieneDisponibilidadCuandoSuCalendarioNoTieneCupo() {

		when(calendario.tieneDisponibilidad()).thenReturn(false);

		assertFalse(hotelSinDescuento.tieneDisponibilidad());

	}

	@Test
	void testAlReservarDelegaEnSuCalendario() {

		hotelSinDescuento.reservar(periodo);

		verify(calendario).reservar(periodo);

	}

	@Test
	void testAlLiberarDelegaEnSuCalendario() {

		hotelSinDescuento.liberar(periodo);

		verify(calendario).liberar(periodo);

	}

	@Test
	void testNoSePuedeCrearConDescuentoMayorAUno() {

		assertThrows(IllegalArgumentException.class, () -> new ServicioIndividual("Noche de Hotel Central",
				"Habitación doble con desayuno", "HTL-001", "Hoteles Centro SA", Categoria.ALOJAMIENTO, 15000f, 20f, calendario));

	}

	@Test
	void testNoSePuedeCrearConDescuentoNegativo() {

		assertThrows(IllegalArgumentException.class, () -> new ServicioIndividual("Noche de Hotel Central",
				"Habitación doble con desayuno", "HTL-001", "Hoteles Centro SA", Categoria.ALOJAMIENTO, 15000f, -0.10f, calendario));

	}

	@Test
	void testNoSePuedeDefinirDosVecesElMismoAtributo() {

		hotelSinDescuento.definirAtributo("CapacidadMaxima", true, new TipoNumerico(), 1);

		assertThrows(IllegalArgumentException.class,
				() -> hotelSinDescuento.definirAtributo("CapacidadMaxima", false, new TipoTexto(), "a"));

	}

	@Test
	void testNoSePuedeCrearConPrecioBaseNegativo() {

		assertThrows(IllegalArgumentException.class, () -> new ServicioIndividual("Noche de Hotel Central",
				"Habitación doble con desayuno", "HTL-001", "Hoteles Centro SA", Categoria.ALOJAMIENTO, -500f, 0f, calendario));

	}

	@Test
	void testNoSePuedeDefinirUnAtributoSinNombre() {

		assertThrows(IllegalArgumentException.class,
				() -> hotelSinDescuento.definirAtributo(null, false, new TipoTexto(), "a"));

	}

	@Test
	void testDevuelveSuNombreYSuDescripcion() {

		assertEquals("Noche de Hotel Central", hotelSinDescuento.getNombre());
		assertEquals("Habitación doble con desayuno", hotelSinDescuento.getDescripcion());

	}

	@Test
	void testDevuelveSuProveedor() {

		assertEquals("Hoteles Centro SA", hotelSinDescuento.getProveedor());

	}

	@Test
	void testDevuelveElValorDeUnAtributoQueNoEsElPrimeroDefinido() {

		hotelSinDescuento.definirAtributo("PoliticaMascotas", false, new TipoBooleano(), true);
		hotelSinDescuento.definirAtributo("CapacidadMaxima", true, new TipoNumerico(), 1);

		hotelSinDescuento.asignarValor("CapacidadMaxima", 4);

		assertEquals(4, hotelSinDescuento.getValor("CapacidadMaxima"));

	}

	@Test
	void testDevuelveElValorAsignadoAUnAtributoDinamico() {

		hotelSinDescuento.definirAtributo("CapacidadMaxima", true, new TipoNumerico(), 1);

		hotelSinDescuento.asignarValor("CapacidadMaxima", 4);

		assertEquals(4, hotelSinDescuento.getValor("CapacidadMaxima"));

	}

	@Test
	void testAsignarValorAUnAtributoNoDefinidoLanzaExcepcion() {

		assertThrows(AtributoInexistenteException.class, () -> hotelSinDescuento.asignarValor("PoliticaMascotas", true));

	}

	@Test
	void testConsultarUnAtributoNoDefinidoLanzaExcepcion() {

		assertThrows(AtributoInexistenteException.class, () -> hotelSinDescuento.getValor("PoliticaMascotas"));

	}

	@Test
	void testNoCumpleConLaValidacionSinNombre() {

		assertThrows(AtributoSinValorException.class, () -> new ServicioIndividual(null, "Habitación doble con desayuno",
				"HTL-001", "Hoteles Centro SA", Categoria.ALOJAMIENTO, 15000f, 0f, calendario));

	}

	@Test
	void testNoCumpleConLaValidacionSinCodigo() {

		assertThrows(AtributoSinValorException.class, () -> new ServicioIndividual("Noche de Hotel Central", "Habitación doble con desayuno",
				null, "Hoteles Centro SA", Categoria.ALOJAMIENTO, 15000f, 0f, calendario));

	}

	@Test
	void testCategoria() {
		
		assertEquals(Categoria.ALOJAMIENTO, hotelConDescuento.getCategoria());
		
	}
	
	@Test
	void testCategorias() {
		
		assertEquals(hotelConDescuento.categorias(), Set.of(Categoria.ALOJAMIENTO));
		
	}
	
	@Test
	void testProveedores() {

		assertEquals(1, hotelConDescuento.proveedores().proveedores().size());
		assertEquals(1, hotelConDescuento.proveedores().cantidadDeProveedores());
		assertEquals(List.of("Hoteles Centro SA"), hotelConDescuento.proveedores().proveedores());
		assertEquals(1, hotelConDescuento.proveedores().ocurrenciasDeProveedor("Hoteles Centro SA"));

	}

	// Tests de integración: el servicio usa un CalendarioDeCupos real, sin mocks

	@Test
	void testUnServicioRecienCreadoNoTieneDisponibilidad() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);

		assertFalse(hotel.tieneDisponibilidad(periodo1));

	}

	@Test
	void testConCuposParaElPeriodoTieneDisponibilidad() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);

		hotel.agregarCupoEnPeriodo(periodo1, 2);

		assertTrue(hotel.tieneDisponibilidad(periodo1));

	}

	@Test
	void testConCuposSoloParaParteDelPeriodoNoTieneDisponibilidad() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);

		hotel.agregarCupoEnPeriodo(periodo1, 2);

		assertFalse(hotel.tieneDisponibilidad(periodo2));

	}

	@Test
	void testReservarSinCuposLanzaExcepcion() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);

		assertThrows(SinStockException.class, () -> hotel.reservar(periodo1));

	}

	@Test
	void testConUnSoloCupoLaPrimeraReservaFuncionaYLaSegundaNo() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);
		hotel.agregarCupoEnPeriodo(periodo1, 1);

		hotel.reservar(periodo1);

		assertFalse(hotel.tieneDisponibilidad(periodo1));
		assertThrows(SinStockException.class, () -> hotel.reservar(periodo1));

	}

	@Test
	void testSiSeLeAgreganCuposDespuesDeAgotarseVuelveATenerDisponibilidad() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);
		hotel.agregarCupoEnPeriodo(periodo1, 1);
		hotel.reservar(periodo1);

		assertFalse(hotel.tieneDisponibilidad(periodo1));

		hotel.agregarCupoEnPeriodo(periodo1, 1);

		assertTrue(hotel.tieneDisponibilidad(periodo1));

	}

	@Test
	void testLiberarUnaReservaDevuelveElCupo() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);
		hotel.agregarCupoEnPeriodo(periodo1, 1);
		hotel.reservar(periodo1);

		hotel.liberar(periodo1);

		assertTrue(hotel.tieneDisponibilidad(periodo1));

	}

	@Test
	void testLiberarDosVecesLaMismaReservaNoGeneraCuposDeMas() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);
		hotel.agregarCupoEnPeriodo(periodo1, 1);
		hotel.reservar(periodo1);

		hotel.liberar(periodo1);
		hotel.liberar(periodo1);

		hotel.reservar(periodo1);
		assertThrows(SinStockException.class, () -> hotel.reservar(periodo1));

	}

	@Test
	void testCadaReservaQuedaRegistradaComoVenta() {

		ServicioIndividual hotel = this.crearServicioConCalendarioReal("Hotel Central", Categoria.ALOJAMIENTO, 15000f);
		hotel.agregarCupoEnPeriodo(periodo1, 2);

		hotel.reservar(periodo1);
		hotel.reservar(periodo1);

		assertEquals(2, hotel.cantidadYTotalCobradoDeVentasEnPeriodo(periodo1).cantidadVentas());
		assertEquals(30000f, hotel.cantidadYTotalCobradoDeVentasEnPeriodo(periodo1).precioPagado());

	}

	private ServicioIndividual crearServicioConCalendarioReal(String nombre, Categoria categoria, float precio) {

		return new ServicioIndividual(nombre, "Descripcion de " + nombre, "COD-" + nombre,
				"Operador SA", categoria, precio, 0f, new CalendarioDeCupos());

	}

	private static void setCampo(Object objeto, String nombre, Object valor) throws Exception {
		
		Field campo;
		try { campo = objeto.getClass().getDeclaredField(nombre); }
		catch (Exception e) { campo = objeto.getClass().getSuperclass().getDeclaredField(nombre); }
		campo.setAccessible(true);
		campo.set(objeto, valor);
		
	}
	
}
