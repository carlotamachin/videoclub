package gui;

import java.awt.BorderLayout;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import main.GestorUsuarios;
import main.Conexion;
import java.time.LocalDate;

public class VentanaDevoluciones extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel mainPanel;
    private JTable tablaDevoluciones;
    private DefaultTableModel modeloDevoluciones;
    private JTextField txtBuscarCliente;
    private int idUsuario;

    public VentanaDevoluciones(int idUsuario) {
        this.idUsuario = idUsuario;

        setTitle("Videoclub - Gestión de devoluciones");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(Color.BLACK);

        cargarComponentes();

        add(mainPanel);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void cargarComponentes() {

        // Panel superior: logo y titulo
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(Color.BLACK);

        JPanel panelCabecera = new JPanel(new BorderLayout());
        panelCabecera.setBackground(Color.BLACK);

        JPanel panelIzquierda = new JPanel();
        panelIzquierda.setBackground(Color.BLACK);

        JLabel lblLogo = new JLabel();
        lblLogo.setIcon(cargarImagen("resources/images/logo_videoclub.png", new Dimension(60, 60)));

        GestorUsuarios gestor = new GestorUsuarios();
        String nombre = gestor.obtenerNombreUsuario(idUsuario);

        JLabel lblSaludo = new JLabel("Hola, " + nombre);
        lblSaludo.setForeground(Color.WHITE);

        panelIzquierda.add(lblLogo);
        panelIzquierda.add(lblSaludo);

        panelCabecera.add(panelIzquierda, BorderLayout.WEST);

        JPanel panelDerecha = new JPanel();
        panelDerecha.setBackground(Color.BLACK);

        JButton btnInicio = new JButton("Menú");
        btnInicio.setBackground(new Color(255, 195, 40));
        btnInicio.setForeground(Color.BLACK);

        btnInicio.addActionListener(e -> {
            new VentanaMenuAdmin(idUsuario);
            dispose();
        });

        JButton btnClientes = new JButton("Clientes");
        btnClientes.setBackground(new Color(255, 195, 40));
        btnClientes.setForeground(Color.BLACK);

        btnClientes.addActionListener(e -> {
            new VentanaClientes(idUsuario);
            dispose();
        });

        JButton btnPeliculas = new JButton("Películas");
        btnPeliculas.setBackground(new Color(255, 195, 40));
        btnPeliculas.setForeground(Color.BLACK);

        btnPeliculas.addActionListener(e -> {
            new VentanaPeliculas(true, idUsuario);
            dispose();
        });
        
        JButton btnAlquileres = new JButton("Alquileres");
        btnAlquileres.setBackground(new Color(220, 35, 40));
        btnAlquileres.setForeground(Color.WHITE);

        btnAlquileres.addActionListener(e -> {
            new VentanaAlquileres(idUsuario);
            dispose();
        });

        JButton btnDevoluciones = new JButton("Devoluciones");
        btnDevoluciones.setBackground(new Color(220, 35, 40));
        btnDevoluciones.setForeground(Color.WHITE);
        btnDevoluciones.setEnabled(false);
        
        JButton btnEstadisticas = new JButton("Estadísticas");
        btnEstadisticas.setBackground(new Color(255, 195, 40));
        btnEstadisticas.setForeground(Color.BLACK);

        btnEstadisticas.addActionListener(e -> {
            new VentanaEstadisticas(idUsuario);
            dispose();
        });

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

        JLabel lblTitulo = new JLabel("GESTIÓN DE DEVOLUCIONES", SwingConstants.CENTER);
        lblTitulo.setForeground(Color.WHITE);

        panelSuperior.add(lblTitulo, BorderLayout.CENTER);

        // Buscador de clientes
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBusqueda.setBackground(Color.BLACK);

        JLabel lblBuscar = new JLabel("Buscar cliente:");
        lblBuscar.setForeground(Color.WHITE);

        txtBuscarCliente = new JTextField(20);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(new Color(255, 195, 40));

        btnBuscar.addActionListener(e -> buscarCliente());

        panelBusqueda.add(lblBuscar);
        panelBusqueda.add(txtBuscarCliente);
        panelBusqueda.add(btnBuscar);

        panelSuperior.add(panelBusqueda, BorderLayout.SOUTH);

        mainPanel.add(panelSuperior, BorderLayout.NORTH);

        // Tabla de alquileres pendientes
        String[] columnas = { "ID", "Cliente", "Película", "Fecha alquiler", "Fecha límite" };

        modeloDevoluciones = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaDevoluciones = new JTable(modeloDevoluciones);
        tablaDevoluciones.setRowHeight(30);
        tablaDevoluciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Cargar alquileres pendientes de la base de datos
        cargarAlquileres();

        JScrollPane scrollTabla = new JScrollPane(tablaDevoluciones);
        mainPanel.add(scrollTabla, BorderLayout.CENTER);

        // Panel inferior: boton de devolver
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.setBackground(Color.BLACK);

        JButton btnDevolver = new JButton("Registrar devolución");
        btnDevolver.setBackground(new Color(255, 195, 40));

        btnDevolver.addActionListener(e -> registrarDevolucion());

        panelBotones.add(btnDevolver);
        mainPanel.add(panelBotones, BorderLayout.SOUTH);
    }

    // Cargar los alquileres pendientes de devolución
    private void cargarAlquileres() {

        String sql = "SELECT a.id_alquiler, u.nombre, u.apellidos, "
                + "p.titulo, a.fecha_alquiler, a.fecha_limite "
                + "FROM alquileres a "
                + "JOIN usuarios u ON a.id_usuario = u.id_usuario "
                + "JOIN peliculas p ON a.id_pelicula = p.id_pelicula "
                + "WHERE a.fecha_devolucion IS NULL "
                + "ORDER BY a.id_alquiler DESC";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            modeloDevoluciones.setRowCount(0);

            while (resultado.next()) {

                modeloDevoluciones.addRow(new Object[] {
                    resultado.getInt("id_alquiler"),
                    resultado.getString("nombre") + " "
                            + resultado.getString("apellidos"),
                    resultado.getString("titulo"),
                    resultado.getString("fecha_alquiler"),
                    resultado.getString("fecha_limite")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar los alquileres pendientes.");
            e.printStackTrace();
        }
    }

    // Busca alquileres por nombre del cliente
    private void buscarCliente() {

        String nombre = txtBuscarCliente.getText().trim();

        // Primero mostramos todos los alquileres
        cargarAlquileres();

        if (nombre.isEmpty()) {
            return;
        }

        // Recorremos la tabla de abajo hacia arriba
        for (int i = modeloDevoluciones.getRowCount() - 1; i >= 0; i--) {

            String cliente = modeloDevoluciones.getValueAt(i, 1).toString();

            if (!cliente.toLowerCase().contains(nombre.toLowerCase())) {

                modeloDevoluciones.removeRow(i);
            }
        }
    }

    private void registrarDevolucion() {

        int fila = tablaDevoluciones.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un alquiler de la tabla.");
            return;
        }

        int filaModelo = tablaDevoluciones.convertRowIndexToModel(fila);

        String cliente = modeloDevoluciones.getValueAt(filaModelo, 1).toString();

        String pelicula = modeloDevoluciones.getValueAt(filaModelo, 2).toString();

        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Registrar la devolución de " + pelicula + " del cliente " + cliente + "?", "Confirmar devolución",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            // Obtener el ID del alquiler seleccionado
            int idAlquiler = (int) modeloDevoluciones.getValueAt(filaModelo, 0);

            // Obtener la fecha actual
            LocalDate hoy = LocalDate.now();

            // Registrar la devolución en la base de datos
            String sql = "UPDATE alquileres SET fecha_devolucion = ? "
                    + "WHERE id_alquiler = ? AND fecha_devolucion IS NULL";

            try (Connection conexion = Conexion.conectar();
                 PreparedStatement consulta = conexion.prepareStatement(sql)) {

                consulta.setString(1, hoy.toString());
                consulta.setInt(2, idAlquiler);

                if (consulta.executeUpdate() == 1) {

                    JOptionPane.showMessageDialog(this,
                            "Devolución registrada correctamente.");

                    // Actualizar la tabla de alquileres pendientes
                    buscarCliente();

                } else {
                    JOptionPane.showMessageDialog(this,
                            "El alquiler ya no está pendiente de devolución.");
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Error al registrar la devolución.");
                e.printStackTrace();
            }
        }
    }

    private ImageIcon cargarImagen(String imagen, Dimension dimension) {
        ImageIcon imageIcon = new ImageIcon(imagen);

        Image img = imageIcon.getImage();

        Image newimg = img.getScaledInstance((int) dimension.getWidth(), (int) dimension.getHeight(),
                Image.SCALE_SMOOTH);

        return new ImageIcon(newimg);
    }

    
}