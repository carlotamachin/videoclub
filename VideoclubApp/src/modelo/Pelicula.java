package modelo;

public class Pelicula {

    private int id;
    private String titulo;
    private String genero;
    private int anio;
    private String descripcion;
    private double precio;
    private int stock;
    private int alquiladas;
    private boolean destacada;

    // He hecho dos constructores, uno para leer la BD y otro para dar el alta que pone el id -1
    public Pelicula(int id, String titulo, String genero, int anio, String descripcion, double precio, int stock, int alquiladas) {
        this.id = id;
        this.titulo = titulo;
        this.genero = genero;
        this.anio = anio;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.alquiladas = alquiladas;
    }

    public Pelicula(String titulo, String genero, int anio, String descripcion, double precio, int stock) {
        this(-1, titulo, genero, anio, descripcion, precio, stock, 0);
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getGenero() {
        return genero;
    }

    public int getAnio() {
        return anio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public int getAlquiladas() {
        return alquiladas;
    }

    public boolean isDisponible() {
        return stock > alquiladas;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setAlquiladas(int alquiladas) {
        this.alquiladas = alquiladas;
    }

    public boolean isDestacada() {
        return destacada;
    }

    public void setDestacada(boolean destacada) {
        this.destacada = destacada;
    }
}
