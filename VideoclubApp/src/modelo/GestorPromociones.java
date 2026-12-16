package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GestorPromociones {

	protected static final String DATABASE_FILE = "resources/database/videoclub.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	public List<Promocion> obtenerPromociones() {
		List<Promocion> promociones = new ArrayList<>();
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT pr.id_promocion, pr.id_pelicula, p.titulo, pr.nombre, pr.descuento, pr.fecha_inicio, pr.fecha_fin "
					+ "FROM promociones pr JOIN peliculas p ON pr.id_pelicula = p.id_pelicula "
					+ "ORDER BY pr.fecha_inicio DESC, pr.id_promocion DESC";
			PreparedStatement pstmt = con.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Promocion promocion = new Promocion(rs.getInt("id_promocion"), rs.getInt("id_pelicula"),
						rs.getString("titulo"), rs.getString("nombre"), rs.getDouble("descuento"),
						LocalDate.parse(rs.getString("fecha_inicio")), LocalDate.parse(rs.getString("fecha_fin")));
				promociones.add(promocion);
			}
			rs.close();
			pstmt.close();
		} catch (Exception e) {
			System.err.println("Error al cargar las promociones: " + e.getMessage());
			e.printStackTrace();
		}
		return promociones;
	}

	public boolean anadirPromocion(Promocion promocion) {
		boolean anadida = false;
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "INSERT INTO promociones (id_pelicula, nombre, descuento, fecha_inicio, fecha_fin) VALUES (?, ?, ?, ?, ?)";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, promocion.getIdPelicula());
			pstmt.setString(2, promocion.getNombre());
			pstmt.setDouble(3, promocion.getDescuento());
			pstmt.setString(4, promocion.getFechaInicio().toString());
			pstmt.setString(5, promocion.getFechaFin().toString());
			if (pstmt.executeUpdate() == 1) { //Si devuelve 1, la operación ha ido bien y el método devuelve true. En la ventana sale "Promoción guardada correctamente".
				anadida = true;
			}
			pstmt.close();
		} catch (Exception e) {
			System.err.println("Error al añadir la promoción: " + e.getMessage());
			e.printStackTrace();
		}
		return anadida;
	}

	public boolean modificarPromocion(Promocion promocion) {
		boolean modificada = false;
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "UPDATE promociones SET id_pelicula = ?, nombre = ?, descuento = ?, fecha_inicio = ?, fecha_fin = ? WHERE id_promocion = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, promocion.getIdPelicula());
			pstmt.setString(2, promocion.getNombre());
			pstmt.setDouble(3, promocion.getDescuento());
			pstmt.setString(4, promocion.getFechaInicio().toString());
			pstmt.setString(5, promocion.getFechaFin().toString());
			pstmt.setInt(6, promocion.getId());
			if (pstmt.executeUpdate() == 1) {
				modificada = true;
			}
			pstmt.close();
		} catch (Exception e) {
			System.err.println("Error al modificar la promoción: " + e.getMessage());
			e.printStackTrace();
		}
		return modificada;
	}

	public boolean eliminarPromocion(int idPromocion) {
		boolean eliminada = false;
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "DELETE FROM promociones WHERE id_promocion = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, idPromocion);
			if (pstmt.executeUpdate() == 1) {
				eliminada = true;
			}
			pstmt.close();
		} catch (Exception e) {
			System.err.println("Error al eliminar la promoción: " + e.getMessage());
			e.printStackTrace();
		}
		return eliminada;
	}
}
