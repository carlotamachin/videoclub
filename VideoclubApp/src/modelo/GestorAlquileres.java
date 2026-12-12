
package modelo;

import java.time.LocalDate;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import main.Conexion;

public class GestorAlquileres {


    public boolean registrarDevolucion(int idAlquiler) throws SQLException {
        String sql = "UPDATE alquileres SET fecha_devolucion = ? WHERE id_alquiler = ? AND fecha_devolucion IS NULL";
        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, LocalDate.now().toString());
            consulta.setInt(2, idAlquiler);
            return consulta.executeUpdate() == 1;
        }
    
    }

    public int obtenerDisponibilidad(int idPelicula) throws SQLException {
        String sql = "SELECT p.stock_total - (SELECT COUNT(*) FROM alquileres a WHERE a.id_pelicula = p.id_pelicula"
        		+ " AND a.fecha_devolucion IS NULL) AS disponibles FROM peliculas p WHERE p.id_pelicula = ?";
        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idPelicula);
            try (ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("disponibles");
                }
            }
        }
        return 0;
    }
    public boolean registrarAlquiler(int idUsuario, int idPelicula, LocalDate fechaAlquiler, LocalDate fechaLimite) throws SQLException {
        String sql = "INSERT INTO alquileres (id_usuario, id_pelicula, fecha_alquiler, fecha_limite, precio) "
                + "SELECT ?, p.id_pelicula, ?, ?, p.precio_alquiler FROM peliculas p WHERE p.id_pelicula = ? "
                + "AND p.stock_total > (SELECT COUNT(*) FROM alquileres a WHERE a.id_pelicula = p.id_pelicula AND a.fecha_devolucion IS NULL) "
                + "AND EXISTS (SELECT 1 FROM usuarios u WHERE u.id_usuario = ? AND u.tipo_usuario = 'cliente')";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idUsuario);
            consulta.setString(2, fechaAlquiler.toString());
            consulta.setString(3, fechaLimite.toString());
            consulta.setInt(4, idPelicula);
            consulta.setInt(5, idUsuario);
            return consulta.executeUpdate() == 1;
        }
    }
        public ArrayList<Object[]> obtenerHistorial() throws SQLException {
            ArrayList<Object[]> historial = new ArrayList<>();
            String sql = "SELECT a.id_alquiler, u.nombre, u.apellidos, p.titulo, a.fecha_alquiler, a.fecha_limite, a.fecha_devolucion, a.precio "
                    + "FROM alquileres a JOIN usuarios u ON a.id_usuario = u.id_usuario "
                    + "JOIN peliculas p ON a.id_pelicula = p.id_pelicula ORDER BY a.id_alquiler DESC";

            try (Connection conexion = Conexion.conectar();
                 PreparedStatement consulta = conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {
                    String fechaDevolucion = resultado.getString("fecha_devolucion");
                    String estado;
                    if (fechaDevolucion == null) {
                        fechaDevolucion = "-";
                        estado = "Activo";
                    } else {
                        estado = "Devuelto";
                    }

                    Object[] fila = {resultado.getInt("id_alquiler"), resultado.getString("nombre") + " " + resultado.getString("apellidos"),
                            resultado.getString("titulo"), resultado.getString("fecha_alquiler"), resultado.getString("fecha_limite"),
                            fechaDevolucion, resultado.getDouble("precio"), estado};

                    historial.add(fila);
                }
            }
            return historial;
        }
        public ArrayList<Object[]> obtenerAlquileresPendientes() throws SQLException {
            ArrayList<Object[]> pendientes = new ArrayList<>();
            String sql = "SELECT a.id_alquiler, u.nombre, u.apellidos, p.titulo, a.fecha_alquiler, a.fecha_limite "
                    + "FROM alquileres a JOIN usuarios u ON a.id_usuario = u.id_usuario JOIN peliculas p ON a.id_pelicula = p.id_pelicula "
                    + "WHERE a.fecha_devolucion IS NULL ORDER BY a.id_alquiler DESC";
            try (Connection conexion = Conexion.conectar();
                 PreparedStatement consulta = conexion.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    Object[] fila = {resultado.getInt("id_alquiler"), resultado.getString("nombre") + " " 
                + resultado.getString("apellidos"), resultado.getString("titulo"), resultado.getString("fecha_alquiler"), resultado.getString("fecha_limite")};
                    pendientes.add(fila);
                }
            }
            return pendientes;
        }
    }

