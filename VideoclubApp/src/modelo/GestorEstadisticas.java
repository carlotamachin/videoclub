package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import main.Conexion;

public class GestorEstadisticas {

    public Object[] obtenerIndicadores(String filtroFecha) throws SQLException {
        int alquileres = 0;
        int devoluciones = 0;
        int pendientes = 0;
        double ingresos = 0;

        try (Connection conexion = Conexion.conectar()) {

            // Contar alquileres y calcular ingresos
            String sqlAlquileres = "SELECT COUNT(*) AS total, SUM(precio) AS ingresos FROM alquileres WHERE fecha_alquiler LIKE ?";
            try (PreparedStatement consulta = conexion.prepareStatement(sqlAlquileres)) {
                consulta.setString(1, filtroFecha);
                try (ResultSet resultado = consulta.executeQuery()) {
                    if (resultado.next()) {
                        alquileres = resultado.getInt("total");
                        ingresos = resultado.getDouble("ingresos");
                    }
                }
            }

            // Contar las devoluciones realizadas
            String sqlDevoluciones = "SELECT COUNT(*) AS total FROM alquileres WHERE fecha_devolucion LIKE ?";
            try (PreparedStatement consulta = conexion.prepareStatement(sqlDevoluciones)) {
                consulta.setString(1, filtroFecha);
                try (ResultSet resultado = consulta.executeQuery()) {
                    if (resultado.next()) {
                        devoluciones = resultado.getInt("total");
                    }
                }
            }

            // Contar los alquileres pendientes actualmente
            String sqlPendientes = "SELECT COUNT(*) AS total FROM alquileres WHERE fecha_devolucion IS NULL";
            try (PreparedStatement consulta = conexion.prepareStatement(sqlPendientes);
                 ResultSet resultado = consulta.executeQuery()) {
                if (resultado.next()) {
                    pendientes = resultado.getInt("total");
                }
            }
        }
        return new Object[] {alquileres, devoluciones, pendientes, ingresos};
    }
 // Cargar las cinco peliculas mas alquiladas
    public ArrayList<Object[]> obtenerPeliculasMasAlquiladas(String filtroFecha) throws SQLException {
        ArrayList<Object[]> peliculas = new ArrayList<>();
        String sql = "SELECT p.titulo, COUNT(*) AS total, SUM(a.precio) AS ingresos FROM alquileres a "
                + "JOIN peliculas p ON a.id_pelicula = p.id_pelicula WHERE a.fecha_alquiler LIKE ? "
                + "GROUP BY p.id_pelicula, p.titulo ORDER BY total DESC, p.titulo LIMIT 5";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, filtroFecha);
            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    Object[] fila = {resultado.getString("titulo"), resultado.getInt("total"), resultado.getDouble("ingresos")};
                    peliculas.add(fila);
                }
            }
        }
        return peliculas;
    }
 // Cargar las peliculas que no tienen copias disponibles
    public ArrayList<Object[]> obtenerPeliculasAgotadas() throws SQLException {
        ArrayList<Object[]> agotadas = new ArrayList<>();
        String sql = "SELECT p.titulo, p.stock_total FROM peliculas p "
                + "WHERE p.stock_total <= (SELECT COUNT(*) FROM alquileres a "
                + "WHERE a.id_pelicula = p.id_pelicula AND a.fecha_devolucion IS NULL)";
        
        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {
            while (resultado.next()) {
                Object[] fila = {resultado.getString("titulo"), resultado.getInt("stock_total"), 0};
                agotadas.add(fila);
            }
        }
        return agotadas;
    }
}
