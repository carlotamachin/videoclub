package gui;

import java.awt.BorderLayout;


import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;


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
import java.time.LocalDate;
import modelo.GestorAlquileres;

public class VentanaDevoluciones extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel mainPanel;
    private JTable tablaDevoluciones;
    private DefaultTableModel modeloDevoluciones;
    private JTextField txtBuscarCliente;
    private int idUsuario;
    private GestorAlquileres gestorAlquileres = new GestorAlquileres();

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
        try {
            modeloDevoluciones.setRowCount(0);
            for (Object[] fila : gestorAlquileres.obtenerAlquileresPendientes()) {
                modeloDevoluciones.addRow(fila);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar los alquileres pendientes.");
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

        int respuesta = JOptionPane.showConfirmDialog(this, "¿Registrar la devolución de " + pelicula + " del cliente " + cliente + "?", "Confirmar devolución", JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {
            int idAlquiler = (int) modeloDevoluciones.getValueAt(filaModelo, 0);
            try {
                if (gestorAlquileres.registrarDevolucion(idAlquiler)) {
                    JOptionPane.showMessageDialog(this, "Devolución registrada correctamente.");
                    buscarCliente();
                } else {
                    JOptionPane.showMessageDialog(this, "El alquiler ya no está pendiente de devolución.");
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error al registrar la devolución.");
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