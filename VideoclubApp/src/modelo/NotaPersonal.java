package modelo;

public class NotaPersonal {
	private int idNota;
	private String texto;
	private String autor;
	private boolean completada;

	public NotaPersonal(int idNota, String texto, String autor, boolean completada) {
		this.idNota = idNota;
		this.texto = texto;
		this.autor = autor;
		this.completada = completada;
	}

	public int getIdNota() {
		return idNota;
	}

	public String getTexto() {
		return texto;
	}

	public String getAutor() {
		return autor;
	}

	public boolean isCompletada() {
		return completada;
	}
}
