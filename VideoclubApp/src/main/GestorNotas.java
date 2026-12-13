package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import modelo.NotaPersonal;

public class GestorNotas {

	protected static final String DATABASE_FILE = "resources/database/videoclub.db";

	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;

	public List<NotaPersonal> obtenerNotas() {
		List<NotaPersonal> notas = new ArrayList<>();

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "SELECT n.id_nota, n.texto, u.nombre, n.completada FROM notas_personal n JOIN usuarios u ON n.id_autor = u.id_usuario ORDER BY n.completada, n.id_nota DESC";

			PreparedStatement pstmt = con.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				NotaPersonal nota = new NotaPersonal(rs.getInt("id_nota"), rs.getString("texto"),
						rs.getString("nombre"), rs.getInt("completada") == 1);

				notas.add(nota);
			}

			rs.close();
			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al cargar las notas: " + e.getMessage());
			e.printStackTrace();
		}

		return notas;
	}

	public boolean anadirNota(String texto, int idAutor) {
		boolean anadida = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "INSERT INTO notas_personal (texto, id_autor, completada) VALUES (?, ?, ?)";

			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setString(1, texto.trim());
			pstmt.setInt(2, idAutor);
			pstmt.setInt(3, 0);

			if (pstmt.executeUpdate() == 1) {
				anadida = true;
			}

			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al añadir la nota: " + e.getMessage());
			e.printStackTrace();
		}

		return anadida;
	}

	public boolean completarNota(int idNota) {
		boolean completada = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "UPDATE notas_personal SET completada = ? WHERE id_nota = ?";

			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setInt(1, 1);
			pstmt.setInt(2, idNota);

			if (pstmt.executeUpdate() == 1) {
				completada = true;
			}

			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al completar la nota: " + e.getMessage());
			e.printStackTrace();
		}

		return completada;
	}

	public boolean modificarNota(int idNota, String texto) {
		boolean modificada = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "UPDATE notas_personal SET texto = ? WHERE id_nota = ?";

			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setString(1, texto.trim());
			pstmt.setInt(2, idNota);

			if (pstmt.executeUpdate() == 1) {
				modificada = true;
			}

			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al modificar la nota: " + e.getMessage());
			e.printStackTrace();
		}

		return modificada;
	}

	public boolean eliminarNota(int idNota) {
		boolean eliminada = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "DELETE FROM notas_personal WHERE id_nota = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setInt(1, idNota);

			if (pstmt.executeUpdate() == 1) {
				eliminada = true;
			}

			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al eliminar la nota: " + e.getMessage());
			e.printStackTrace();
		}

		return eliminada;
	}
}