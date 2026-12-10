package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

import main.Conexion;
import main.GestorUsuarios;

public class VentanaEstadisticas extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel mainPanel;
    private int idUsuario;

    private JLabel lblAlquileres;
    private JLabel lblDevoluciones;
    private JLabel lblPendientes;
    private JLabel lblIngresos;

    private JTable tablaPeliculas;
    private DefaultTableModel modeloPeliculas;

    private JTable tablaAgotadas;
    private DefaultTableModel modeloAgotadas;

    private JLabel lblInfoPeliculas;
    private JLabel lblInfoAgotadas;

    public VentanaEstadisticas(int idUsuario) {

        this.idUsuario = idUsuario;

        setTitle("Videoclub - Estadísticas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.BLACK);

        cargarComponentes();

        add(mainPanel);
        setSize(900, 750);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void cargarComponentes() {

        // Panel superior: logo, titulo y periodo
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setBackground(Color.BLACK);

        JPanel panelCabecera = new JPanel(new BorderLayout());
        panelCabecera.setBackground(Color.BLACK);

        // Parte de la izquierda
        JPanel panelIzquierda = new JPanel();
        panelIzquierda.setBackground(Color.BLACK);

        JLabel lblLogo = new JLabel();

        ImageIcon logo = new ImageIcon(
                "resources/images/logo_videoclub.png");

        if (logo.getIconWidth() > 0) {

            Image imagen = logo.getImage().getScaledInstance(
                    60, 60, Image.SCALE_SMOOTH);

            lblLogo.setIcon(new ImageIcon(imagen));
        }

        GestorUsuarios gestor = new GestorUsuarios();
        String nombre = gestor.obtenerNombreUsuario(idUsuario);

        JLabel lblSaludo = new JLabel("Hola, " + nombre);
        lblSaludo.setForeground(Color.WHITE);

        panelIzquierda.add(lblLogo);
        panelIzquierda.add(lblSaludo);

        panelCabecera.add(panelIzquierda, BorderLayout.WEST);

        // Parte de la derecha
        JPanel panelDerecha = new JPanel();
        panelDerecha.setBackground(Color.BLACK);

        // Boton de menu
        JButton btnInicio = new JButton("Menú");
        btnInicio.setBackground(new Color(255, 195, 40));
        btnInicio.setForeground(Color.BLACK);

        btnInicio.addActionListener(e -> {
            new VentanaMenuAdmin(idUsuario);
            dispose();
        });

        // Boton de gestion de clientes
        JButton btnClientes = new JButton("Clientes");
        btnClientes.setBackground(new Color(255, 195, 40));
        btnClientes.setForeground(Color.BLACK);

        btnClientes.addActionListener(e -> {
            new VentanaClientes(idUsuario);
            dispose();
        });

        // Boton de gestion de peliculas
        JButton btnPeliculas = new JButton("Películas");
        btnPeliculas.setBackground(new Color(255, 195, 40));
        btnPeliculas.setForeground(Color.BLACK);

        btnPeliculas.addActionListener(e -> {
            new VentanaPeliculas(true, idUsuario);
            dispose();
        });

        // Boton de gestion de alquileres
        JButton btnAlquileres = new JButton("Alquileres");
        btnAlquileres.setBackground(new Color(220, 35, 40));
        btnAlquileres.setForeground(Color.WHITE);

        btnAlquileres.addActionListener(e -> {
            new VentanaAlquileres(idUsuario);
            dispose();
        });

        // Boton de gestion de devoluciones
        JButton btnDevoluciones = new JButton("Devoluciones");
        btnDevoluciones.setBackground(new Color(220, 35, 40));
        btnDevoluciones.setForeground(Color.WHITE);

        btnDevoluciones.addActionListener(e -> {
            new VentanaDevoluciones(idUsuario);
            dispose();
        });

        // Boton de estadisticas
        JButton btnEstadisticas = new JButton("Estadísticas");
        btnEstadisticas.setBackground(new Color(255, 195, 40));
        btnEstadisticas.setForeground(Color.BLACK);
        btnEstadisticas.setEnabled(false);

        panelDerecha.add(btnInicio);
        panelDerecha.add(btnClientes);
        panelDerecha.add(btnPeliculas);
        panelDerecha.add(btnAlquileres);
        panelDerecha.add(btnDevoluciones);
        panelDerecha.add(btnEstadisticas);

        JButton btnCerrarSesion = new JButton("Cerrar sesión");
        btnCerrarSesion.setBackground(new Color(220, 35, 40));
        btnCerrarSesion.setForeground(Color.WHITE);

        btnCerrarSesion.addActionListener(e -> {
            new VentanaLogin();
            dispose();
        });

        panelDerecha.add(btnCerrarSesion);

        panelCabecera.add(panelDerecha, BorderLayout.EAST);
        panelSuperior.add(panelCabecera, BorderLayout.NORTH);

        JLabel lblTitulo = new JLabel(
                "ESTADÍSTICAS DEL VIDEOCLUB",
                SwingConstants.CENTER);

        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));

        panelSuperior.add(lblTitulo, BorderLayout.CENTER);

        // Selector de periodo
        JPanel panelPeriodo = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        panelPeriodo.setBackground(Color.BLACK);

        JLabel lblPeriodo = new JLabel("Periodo:");
        lblPeriodo.setForeground(Color.WHITE);

        JComboBox<String> cmbPeriodo = new JComboBox<>(
                new String[] {"Este mes", "Total"});

        // Boton para actualizar las estadisticas
        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setBackground(new Color(255, 195, 40));
        btnActualizar.setForeground(Color.BLACK);

        panelPeriodo.add(lblPeriodo);
        panelPeriodo.add(cmbPeriodo);
        panelPeriodo.add(btnActualizar);

        panelSuperior.add(panelPeriodo, BorderLayout.SOUTH);
        mainPanel.add(panelSuperior, BorderLayout.NORTH);

        // Panel central
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        panelCentral.setBackground(Color.BLACK);

        // Los cuatro recuadros de estadisticas
        JPanel panelIndicadores = new JPanel(
                new GridLayout(2, 2, 15, 15));

        panelIndicadores.setBackground(Color.BLACK);

        lblAlquileres = crearIndicador();
        lblDevoluciones = crearIndicador();
        lblPendientes = crearIndicador();
        lblIngresos = crearIndicador();

        panelIndicadores.add(crearRecuadro(
                "Alquileres realizados", lblAlquileres));

        panelIndicadores.add(crearRecuadro(
                "Devoluciones realizadas", lblDevoluciones));

        panelIndicadores.add(crearRecuadro(
                "Pendientes actualmente", lblPendientes));

        panelIndicadores.add(crearRecuadro(
                "Ingresos por alquileres", lblIngresos));

        panelCentral.add(panelIndicadores, BorderLayout.NORTH);

        // Panel para las dos tablas
        JPanel panelTablas = new JPanel(
                new GridLayout(2, 1, 10, 15));

        panelTablas.setBackground(Color.BLACK);

        // Tabla de peliculas mas alquiladas
        JPanel panelTabla = new JPanel(new BorderLayout(10, 10));
        panelTabla.setBackground(Color.BLACK);

        JLabel lblTabla = new JLabel(
                "Top 5 películas más alquiladas");

        lblTabla.setForeground(Color.WHITE);
        lblTabla.setFont(new Font("Arial", Font.BOLD, 15));

        panelTabla.add(lblTabla, BorderLayout.NORTH);

        String[] columnas = {
                "Película", "Número de alquileres", "Ingresos"
        };

        modeloPeliculas = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaPeliculas = new JTable(modeloPeliculas);
        tablaPeliculas.setRowHeight(25);

        // Centrar los valores numericos
        DefaultTableCellRenderer centrado =
                new DefaultTableCellRenderer();

        centrado.setHorizontalAlignment(SwingConstants.CENTER);

        tablaPeliculas.getColumnModel().getColumn(1)
                .setCellRenderer(centrado);

        tablaPeliculas.getColumnModel().getColumn(2)
                .setCellRenderer(centrado);

        JScrollPane scrollTabla = new JScrollPane(tablaPeliculas);
        panelTabla.add(scrollTabla, BorderLayout.CENTER);

        lblInfoPeliculas = new JLabel();
        lblInfoPeliculas.setForeground(Color.WHITE);

        panelTabla.add(lblInfoPeliculas, BorderLayout.SOUTH);

        panelTablas.add(panelTabla);

        // Tabla de peliculas agotadas
        JPanel panelAgotadas = new JPanel(
                new BorderLayout(10, 10));

        panelAgotadas.setBackground(Color.BLACK);

        JLabel lblAgotadas = new JLabel(
                "Películas sin copias disponibles actualmente");

        lblAgotadas.setForeground(Color.WHITE);
        lblAgotadas.setFont(new Font("Arial", Font.BOLD, 15));

        panelAgotadas.add(lblAgotadas, BorderLayout.NORTH);

        String[] columnasAgotadas = {
                "Película", "Copias totales", "Disponibles"
        };

        modeloAgotadas = new DefaultTableModel(columnasAgotadas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaAgotadas = new JTable(modeloAgotadas);
        tablaAgotadas.setRowHeight(25);

        tablaAgotadas.getColumnModel().getColumn(1)
                .setCellRenderer(centrado);

        tablaAgotadas.getColumnModel().getColumn(2)
                .setCellRenderer(centrado);

        JScrollPane scrollAgotadas = new JScrollPane(tablaAgotadas);

        panelAgotadas.add(scrollAgotadas, BorderLayout.CENTER);

        lblInfoAgotadas = new JLabel();
        lblInfoAgotadas.setForeground(Color.WHITE);

        panelAgotadas.add(lblInfoAgotadas, BorderLayout.SOUTH);

        panelTablas.add(panelAgotadas);

        panelCentral.add(panelTablas, BorderLayout.CENTER);
        mainPanel.add(panelCentral, BorderLayout.CENTER);

        // Actualizar las estadisticas al cambiar el periodo
        cmbPeriodo.addActionListener(e ->
                actualizarEstadisticas(cmbPeriodo.getSelectedIndex()));

        // Actualizar las estadisticas al pulsar el boton
        btnActualizar.addActionListener(e ->
                actualizarEstadisticas(cmbPeriodo.getSelectedIndex()));

        // Cargamos las estadisticas iniciales
        actualizarEstadisticas(0);
    }

    // Numero que aparecera en cada recuadro
    private JLabel crearIndicador() {

        JLabel indicador = new JLabel("0", SwingConstants.CENTER);

        indicador.setForeground(new Color(255, 195, 40));
        indicador.setFont(new Font("Arial", Font.BOLD, 28));

        return indicador;
    }

    private JPanel crearRecuadro(String titulo, JLabel indicador) {

        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBackground(new Color(35, 35, 35));

        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setForeground(Color.WHITE);

        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(indicador, BorderLayout.CENTER);

        return panel;
    }

    // Actualiza los numeros y las tablas segun el periodo
    private void actualizarEstadisticas(int periodo) {

        modeloPeliculas.setRowCount(0);
        modeloAgotadas.setRowCount(0);

        lblInfoPeliculas.setText("");
        lblInfoAgotadas.setText("");

        String filtroFecha = "%";

        if (periodo == 0) {

            // Obtener el año y el mes actuales
            filtroFecha = LocalDate.now().toString().substring(0, 7)
                    + "%";
        }

        try (Connection conexion = Conexion.conectar()) {

            cargarIndicadores(conexion, filtroFecha);

            cargarPeliculasMasAlquiladas(conexion, filtroFecha);

            cargarPeliculasAgotadas(conexion);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Error al cargar las estadísticas.");

            e.printStackTrace();
        }
    }

    // Cargar los datos de los cuatro recuadros
    private void cargarIndicadores(Connection conexion,
            String filtroFecha) throws SQLException {

        // Contar alquileres y calcular ingresos
        String sqlAlquileres = "SELECT COUNT(*) AS total, "
                + "SUM(precio) AS ingresos "
                + "FROM alquileres WHERE fecha_alquiler LIKE ?";

        try (PreparedStatement consulta =
                     conexion.prepareStatement(sqlAlquileres)) {

            consulta.setString(1, filtroFecha);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    lblAlquileres.setText(
                            String.valueOf(resultado.getInt("total")));

                    lblIngresos.setText(
                            String.format("%.2f €",
                                    resultado.getDouble("ingresos")));
                }
            }
        }

        // Contar las devoluciones realizadas
        String sqlDevoluciones = "SELECT COUNT(*) AS total "
                + "FROM alquileres WHERE fecha_devolucion LIKE ?";

        try (PreparedStatement consulta =
                     conexion.prepareStatement(sqlDevoluciones)) {

            consulta.setString(1, filtroFecha);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    lblDevoluciones.setText(
                            String.valueOf(resultado.getInt("total")));
                }
            }
        }

        // Contar los alquileres pendientes actualmente
        String sqlPendientes = "SELECT COUNT(*) AS total "
                + "FROM alquileres WHERE fecha_devolucion IS NULL";

        try (PreparedStatement consulta =
                     conexion.prepareStatement(sqlPendientes);
             ResultSet resultado = consulta.executeQuery()) {

            if (resultado.next()) {

                lblPendientes.setText(
                        String.valueOf(resultado.getInt("total")));
            }
        }
    }

    // Cargar las cinco peliculas mas alquiladas
    private void cargarPeliculasMasAlquiladas(Connection conexion,
            String filtroFecha) throws SQLException {

        String sql = "SELECT p.titulo, COUNT(*) AS total, "
                + "SUM(a.precio) AS ingresos "
                + "FROM alquileres a "
                + "JOIN peliculas p ON a.id_pelicula = p.id_pelicula "
                + "WHERE a.fecha_alquiler LIKE ? "
                + "GROUP BY p.id_pelicula, p.titulo "
                + "ORDER BY total DESC, p.titulo "
                + "LIMIT 5";

        try (PreparedStatement consulta =
                     conexion.prepareStatement(sql)) {

            consulta.setString(1, filtroFecha);

            try (ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    modeloPeliculas.addRow(new Object[] {
                        resultado.getString("titulo"),
                        resultado.getInt("total"),
                        String.format("%.2f €",
                                resultado.getDouble("ingresos"))
                    });
                }
            }
        }

        if (modeloPeliculas.getRowCount() == 0) {

            lblInfoPeliculas.setText(
                    "No hay alquileres registrados en este periodo.");
        }
    }

    // Cargar las peliculas que no tienen copias disponibles
    private void cargarPeliculasAgotadas(Connection conexion)
            throws SQLException {

        String sql = "SELECT p.titulo, p.stock_total "
                + "FROM peliculas p "
                + "WHERE p.stock_total <= "
                + "(SELECT COUNT(*) FROM alquileres a "
                + "WHERE a.id_pelicula = p.id_pelicula "
                + "AND a.fecha_devolucion IS NULL) "
                + "ORDER BY p.titulo";

        try (PreparedStatement consulta =
                     conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {

                modeloAgotadas.addRow(new Object[] {
                    resultado.getString("titulo"),
                    resultado.getInt("stock_total"),
                    0
                });
            }
        }

        if (modeloAgotadas.getRowCount() == 0) {

            lblInfoAgotadas.setText(
                    "No hay películas agotadas.");
        }
    }

}