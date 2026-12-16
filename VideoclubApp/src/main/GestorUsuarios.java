package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import modelo.Usuario;

public class GestorUsuarios {

	protected static final String DATABASE_FILE = "resources/database/videoclub.db";

	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;

	public boolean existeCorreo(String correo) {
		boolean existe = true;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "SELECT id_usuario FROM usuarios WHERE LOWER(email) = LOWER(?)";
			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setString(1, correo.trim());

			ResultSet rs = pstmt.executeQuery();

			existe = rs.next();

			rs.close();
			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al comprobar el correo: " + e.getMessage());
			e.printStackTrace();
		}

		return existe;
	}

	public boolean registrarUsuario(String nombre, String apellidos, String correo, String usuario, String password) {

		boolean registrado = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "INSERT INTO usuarios (nombre, apellidos, email, usuario, password_hash, tipo_usuario) VALUES (?, ?, ?, ?, ?, ?)";

			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setString(1, nombre.trim());
			pstmt.setString(2, apellidos.trim());
			pstmt.setString(3, correo.trim());
			pstmt.setString(4, usuario.trim());
			pstmt.setString(5, password);
			pstmt.setString(6, "cliente");

			if (pstmt.executeUpdate() == 1) {
				registrado = true;
			}

			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al registrar el usuario: " + e.getMessage());
			e.printStackTrace();
		}

		return registrado;
	}

	public int iniciarSesion(String correo, String password) {
		int idUsuario = -1;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "SELECT id_usuario FROM usuarios WHERE LOWER(email) = LOWER(?) AND password_hash = ?";

			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setString(1, correo.trim());
			pstmt.setString(2, password);

			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				idUsuario = rs.getInt("id_usuario");
			}

			rs.close();
			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al iniciar sesión: " + e.getMessage());
			e.printStackTrace();
		}

		return idUsuario;
	}

	public String obtenerTipoUsuario(int idUsuario) {
		String tipo = null;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "SELECT tipo_usuario FROM usuarios WHERE id_usuario = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setInt(1, idUsuario);

			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				tipo = rs.getString("tipo_usuario");
			}

			rs.close();
			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al consultar el tipo de usuario: " + e.getMessage());
			e.printStackTrace();
		}

		return tipo;
	}

	public String obtenerNombreUsuario(int idUsuario) {
		String nombre = null;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "SELECT nombre FROM usuarios WHERE id_usuario = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setInt(1, idUsuario);

			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				nombre = rs.getString("nombre");
			}

			rs.close();
			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al consultar el nombre: " + e.getMessage());
			e.printStackTrace();
		}

		return nombre;
	}

	public List<Usuario> obtenerClientes() {
		List<Usuario> clientes = new ArrayList<>();

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "SELECT id_usuario, nombre, apellidos, email, usuario FROM usuarios WHERE tipo_usuario = ? ORDER BY id_usuario";

			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, "cliente");

			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				Usuario cliente = new Usuario(rs.getInt("id_usuario"), rs.getString("nombre"),
						rs.getString("apellidos"), rs.getString("email"), rs.getString("usuario"));

				clientes.add(cliente);
			}

			rs.close();
			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al cargar los clientes: " + e.getMessage());
			e.printStackTrace();
		}

		return clientes;
	}

	public boolean modificarCliente(int idUsuario, String nombre, String apellidos, String correo, String usuario) {
		boolean modificado = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "UPDATE usuarios SET nombre = ?, apellidos = ?, email = ?, usuario = ? WHERE id_usuario = ? AND tipo_usuario = ?";

			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setString(1, nombre.trim());
			pstmt.setString(2, apellidos.trim());
			pstmt.setString(3, correo.trim());
			pstmt.setString(4, usuario.trim());
			pstmt.setInt(5, idUsuario);
			pstmt.setString(6, "cliente");

			if (pstmt.executeUpdate() == 1) {
				modificado = true;
			}

			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al modificar el cliente: " + e.getMessage());
			e.printStackTrace();
		}

		return modificado;

	}

	public boolean eliminarCliente(int idUsuario) {
		boolean eliminado = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			// mirar a ver si el cliente tiene alquileres pendientes
			String sql = "SELECT COUNT(*) FROM alquileres WHERE id_usuario = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setInt(1, idUsuario);

			ResultSet rs = pstmt.executeQuery();

			boolean tieneAlquileres = false;

			if (rs.next()) {
				tieneAlquileres = rs.getInt(1) > 0;
			}

			rs.close();
			pstmt.close();

			// si no tiene alquileres se puede eliminar el cliente
			if (!tieneAlquileres) {
				sql = "DELETE FROM usuarios WHERE id_usuario = ? AND tipo_usuario = ?";

				pstmt = con.prepareStatement(sql);

				pstmt.setInt(1, idUsuario);
				pstmt.setString(2, "cliente");

				if (pstmt.executeUpdate() == 1) {
					eliminado = true;
				}

				pstmt.close();
			}

		} catch (Exception e) {
			System.err.println("Error al eliminar el cliente: " + e.getMessage());
			e.printStackTrace();
		}

		return eliminado;
	}

	public boolean convertirEnAdministrador(int idUsuario) {
		boolean modificado = false;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {

			String sql = "UPDATE usuarios SET tipo_usuario = ? WHERE id_usuario = ?";

			PreparedStatement pstmt = con.prepareStatement(sql);

			pstmt.setString(1, "administrador");
			pstmt.setInt(2, idUsuario);

			if (pstmt.executeUpdate() == 1) {
				modificado = true;
			}

			pstmt.close();

		} catch (Exception e) {
			System.err.println("Error al cambiar el tipo de usuario: " + e.getMessage());
			e.printStackTrace();
		}

		return modificado;
	}
}