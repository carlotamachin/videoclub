package modelo;

import java.time.LocalDate;

public class Promocion {

	private int id;
	private int idPelicula;
	private String tituloPelicula;
	private String nombre;
	private double descuento;
	private LocalDate fechaInicio;
	private LocalDate fechaFin;

	public Promocion(int id, int idPelicula, String tituloPelicula, String nombre, double descuento,
			LocalDate fechaInicio, LocalDate fechaFin) {
		this.id = id;
		this.idPelicula = idPelicula;
		this.tituloPelicula = tituloPelicula;
		this.nombre = nombre;
		this.descuento = descuento;
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
	}

	public Promocion(int idPelicula, String nombre, double descuento, LocalDate fechaInicio, LocalDate fechaFin) {
		this(-1, idPelicula, null, nombre, descuento, fechaInicio, fechaFin);
	}

	public String getEstado() {
		LocalDate hoy = LocalDate.now();
		if (hoy.isBefore(fechaInicio)) {
			return "Próxima";
		} else if (hoy.isAfter(fechaFin)) {
			return "Caducada";
		} else {
			return "Activa";
		}
	}

	public int getId() {
		return id;
	}

	public int getIdPelicula() {
		return idPelicula;
	}

	public String getTituloPelicula() {
		return tituloPelicula;
	}

	public String getNombre() {
		return nombre;
	}

	public double getDescuento() {
		return descuento;
	}

	public LocalDate getFechaInicio() {
		return fechaInicio;
	}

	public LocalDate getFechaFin() {
		return fechaFin;
	}

	public void setId(int id) {
		this.id = id;
	}

	public void setIdPelicula(int idPelicula) {
		this.idPelicula = idPelicula;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public void setDescuento(double descuento) {
		this.descuento = descuento;
	}

	public void setFechaInicio(LocalDate fechaInicio) {
		this.fechaInicio = fechaInicio;
	}

	public void setFechaFin(LocalDate fechaFin) {
		this.fechaFin = fechaFin;
	}
}
