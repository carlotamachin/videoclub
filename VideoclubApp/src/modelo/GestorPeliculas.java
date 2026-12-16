package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GestorPeliculas {
	protected static final String DATABASE_FILE = "resources/database/videoclub.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	public List<Pelicula> obtenerPeliculas() {
		List<Pelicula> peliculas = new ArrayList<>();
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT p.id_pelicula, p.titulo, p.genero, p.anio, p.descripcion, p.precio_alquiler, p.stock_total, p.destacada, "
					+ "(SELECT COUNT(*) FROM alquileres a WHERE a.id_pelicula = p.id_pelicula AND a.fecha_devolucion IS NULL) AS alquiladas "
					+ "FROM peliculas p ORDER BY p.id_pelicula";
			PreparedStatement pstmt = con.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Pelicula pelicula = new Pelicula(rs.getInt("id_pelicula"), rs.getString("titulo"), rs.getString("genero"), rs.getInt("anio"), rs.getString("descripcion"), rs.getDouble("precio_alquiler"), rs.getInt("stock_total"), rs.getInt("alquiladas"));
				pelicula.setDestacada(rs.getInt("destacada") == 1);
				peliculas.add(pelicula);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			System.err.println("Error al cargar las películas: " + e.getMessage());
			e.printStackTrace();
		}
		return peliculas;
	}

	public boolean anadirPelicula(Pelicula pelicula) {
		boolean anadida = false;
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "INSERT INTO peliculas (titulo, genero, anio, descripcion, precio_alquiler, stock_total, destacada) VALUES (?, ?, ?, ?, ?, ?, ?)";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, pelicula.getTitulo());
			pstmt.setString(2, pelicula.getGenero());
			pstmt.setInt(3, pelicula.getAnio());
			pstmt.setString(4, pelicula.getDescripcion());
			pstmt.setDouble(5, pelicula.getPrecio());
			pstmt.setInt(6, pelicula.getStock());
			pstmt.setInt(7, pelicula.isDestacada() ? 1 : 0); //como el SQLite no tiene boolean: guarda 1 si es destacada y 0 si no
			if (pstmt.executeUpdate() == 1) {
				anadida = true;
			}
			pstmt.close();
			if (anadida) {
				PreparedStatement pstmtId = con.prepareStatement("SELECT last_insert_rowid() AS id");  //Recupero el id que genera SQLite para la pelicula nueva
				ResultSet rs = pstmtId.executeQuery();
				if (rs.next()) {
					pelicula.setId(rs.getInt("id"));
				}
				rs.close();
				pstmtId.close();
			}
		} catch (Exception e) {
			System.err.println("Error al añadir la película: " + e.getMessage());
			e.printStackTrace();
		}
		return anadida;
	}

	public boolean modificarPelicula(Pelicula pelicula) {
		boolean modificada = false;
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "UPDATE peliculas SET titulo = ?, genero = ?, anio = ?, descripcion = ?, precio_alquiler = ?, stock_total = ?, destacada = ? WHERE id_pelicula = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, pelicula.getTitulo());
			pstmt.setString(2, pelicula.getGenero());
			pstmt.setInt(3, pelicula.getAnio());
			pstmt.setString(4, pelicula.getDescripcion());
			pstmt.setDouble(5, pelicula.getPrecio());
			pstmt.setInt(6, pelicula.getStock());
			pstmt.setInt(7, pelicula.isDestacada() ? 1 : 0);
			pstmt.setInt(8, pelicula.getId());
			if (pstmt.executeUpdate() == 1) {
				modificada = true;
			}
			pstmt.close();
		} catch (Exception e) {
			System.err.println("Error al modificar la película: " + e.getMessage());
			e.printStackTrace();
		}
		return modificada;
	}

	public boolean tieneAlquileres(int idPelicula) {
		boolean tiene = false;
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT COUNT(*) AS total FROM alquileres WHERE id_pelicula = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, idPelicula);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next() && rs.getInt("total") > 0) {
				tiene = true;
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			System.err.println("Error al comprobar los alquileres de la película: " + e.getMessage());
			e.printStackTrace();
		}
		return tiene;
	}

	public boolean eliminarPelicula(int idPelicula) {
		boolean eliminada = false;
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			con.setAutoCommit(false);
			try (PreparedStatement pstmtPromociones = con.prepareStatement("DELETE FROM promociones WHERE id_pelicula = ?");
					PreparedStatement pstmtPelicula = con.prepareStatement("DELETE FROM peliculas WHERE id_pelicula = ?")) {
				pstmtPromociones.setInt(1, idPelicula);
				pstmtPromociones.executeUpdate();
				pstmtPelicula.setInt(1, idPelicula);
				if (pstmtPelicula.executeUpdate() == 1) {
					con.commit();
					eliminada = true;
				} else {
					con.rollback();
				}
			} catch (SQLException e) {
				con.rollback();
				throw e; // Ayuda de la IA, Deshace los cambios y relanza el error al catch exterior
			}
		} catch (Exception e) {
			System.err.println("Error al eliminar la película: " + e.getMessage());
			e.printStackTrace();
		}
		return eliminada;
	}

	public int contarDisponiblesRec(List<Pelicula> peliculas, int indice) { //Aqui es donde hago el metodo recursivo. Caso base al final de la lista, si no suma 1 si está disponible y sigue con la siguiente
		if (indice >= peliculas.size()) {
			return 0;
		} else {
			int cuenta = 0;
			if (peliculas.get(indice).isDisponible()) {
				cuenta = 1;
			}
			return cuenta + contarDisponiblesRec(peliculas, indice + 1);
		}
	}
}
