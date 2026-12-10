package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.time.LocalDate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import main.Conexion;
import main.GestorUsuarios;
import java.awt.Component;
import javax.swing.table.DefaultTableCellRenderer;

public class VentanaAlquileres extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel mainPanel;
    private int idUsuario;
    private JComboBox<String> cmbCliente;
    private JComboBox<String> cmbPelicula;
    private JTextField txtFecha;
    private JTextField txtFechaLimite;
    private JTextField txtPrecio;
    private JTextField txtDisponibilidad;
    private DefaultTableModel modelo;

    private JTextField txtBusqueda;
    private JComboBox<String> cmbEstado;
    private ArrayList<Object[]> historial = new ArrayList<>();

    private ArrayList<Integer> clientes = new ArrayList<>();
    private ArrayList<Integer> peliculas = new ArrayList<>();
    private ArrayList<Double> precios = new ArrayList<>();

    public VentanaAlquileres(int idUsuario) {

        this.idUsuario = idUsuario;

        setTitle("Videoclub - Gestión de alquileres");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(Color.BLACK);

        cargarComponentes();

        add(mainPanel);
        setSize(900, 650);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void cargarComponentes() {

        // Panel superior
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(Color.BLACK);

        // Parte de la izquierda
        JPanel panelIzquierda = new JPanel();
        panelIzquierda.setBackground(Color.BLACK);

        JLabel lblLogo = new JLabel();
        ImageIcon logo = new ImageIcon(
            "resources/images/logo_videoclub.png"
        );

        if (logo.getIconWidth() > 0) {
            lblLogo.setIcon(new ImageIcon(
                logo.getImage().getScaledInstance(
                    60, 60, Image.SCALE_SMOOTH
                )
            ));
        }

        GestorUsuarios gestor = new GestorUsuarios();
        String nombre = gestor.obtenerNombreUsuario(idUsuario);
        JLabel lblSaludo = new JLabel("Hola, " + nombre);
        lblSaludo.setForeground(Color.WHITE);

        panelIzquierda.add(lblLogo);
        panelIzquierda.add(lblSaludo);
        panelSuperior.add(panelIzquierda, BorderLayout.WEST);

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
        btnAlquileres.setEnabled(false);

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

        panelSuperior.add(panelDerecha, BorderLayout.EAST);

        JLabel lblTitulo = new JLabel(
            "GESTIÓN DE ALQUILERES",
            SwingConstants.CENTER
        );
        lblTitulo.setForeground(Color.WHITE);

        panelSuperior.add(lblTitulo, BorderLayout.SOUTH);
        mainPanel.add(panelSuperior, BorderLayout.NORTH);

        // Panel central
        JPanel panelCentral = new JPanel(new BorderLayout(10, 15));
        panelCentral.setBackground(Color.BLACK);

        // Formulario centrado
        JPanel panelContenedor = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );
        panelContenedor.setBackground(Color.BLACK);

        JPanel panelFormulario = new JPanel(
            new GridLayout(6, 2, 15, 12)
        );
        panelFormulario.setBackground(Color.BLACK);

        // Desplegables de clientes y películas
        cmbCliente = new JComboBox<>();
        cmbCliente.addItem("Selecciona un cliente");

        cmbPelicula = new JComboBox<>();
        cmbPelicula.addItem("Selecciona una película");

        // Cargar datos reales de la base de datos
        cargarClientes();
        cargarPeliculas();

        txtFecha = new JTextField(LocalDate.now().toString(), 20);
        txtFecha.setEditable(false);

        txtFechaLimite = new JTextField(
            LocalDate.now().plusDays(3).toString(), 20
        );
        txtFechaLimite.setEditable(false);

        txtPrecio = new JTextField(20);
        txtPrecio.setEditable(false);
        txtDisponibilidad = new JTextField(20);
        txtDisponibilidad.setEditable(false);

        panelFormulario.add(crearEtiqueta("Cliente:"));
        panelFormulario.add(cmbCliente);

        panelFormulario.add(crearEtiqueta("Película:"));
        panelFormulario.add(cmbPelicula);

        panelFormulario.add(crearEtiqueta("Fecha de alquiler:"));
        panelFormulario.add(txtFecha);

        panelFormulario.add(crearEtiqueta("Fecha límite:"));
        panelFormulario.add(txtFechaLimite);

        panelFormulario.add(crearEtiqueta("Precio (€):"));
        panelFormulario.add(txtPrecio);

        panelFormulario.add(crearEtiqueta("Disponibilidad:"));
        panelFormulario.add(txtDisponibilidad);

        panelContenedor.add(panelFormulario);

        // Panel para el formulario y el boton registrar
        JPanel panelRegistro = new JPanel(new BorderLayout());
        panelRegistro.setBackground(Color.BLACK);
        panelRegistro.add(panelContenedor, BorderLayout.CENTER);
        panelCentral.add(panelRegistro, BorderLayout.NORTH);

        // Mostrar el precio y disponibilidad de la película seleccionada
        cmbPelicula.addActionListener(e -> {
            actualizarPrecio();
            actualizarDisponibilidad();
        });

        // Panel del historial de alquileres
        JPanel panelHistorial = new JPanel(new BorderLayout(10, 10));
        panelHistorial.setBackground(Color.BLACK);

        JPanel panelBusqueda = new JPanel(new BorderLayout());
        panelBusqueda.setBackground(Color.BLACK);

        JLabel lblHistorial = new JLabel(
            "HISTORIAL DE ALQUILERES",
            SwingConstants.CENTER
        );
        lblHistorial.setForeground(Color.WHITE);

        panelBusqueda.add(lblHistorial, BorderLayout.NORTH);

        // Buscador y filtro de estado
        JPanel panelFiltros = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );
        panelFiltros.setBackground(Color.BLACK);

        JLabel lblBuscar = new JLabel("Buscar cliente o película:");
        lblBuscar.setForeground(Color.WHITE);

        txtBusqueda = new JTextField(20);

        JLabel lblEstado = new JLabel("Estado:");
        lblEstado.setForeground(Color.WHITE);

        String[] estados = {"Todos", "Activos", "Devueltos"};
        cmbEstado = new JComboBox<>(estados);

        panelFiltros.add(lblBuscar);
        panelFiltros.add(txtBusqueda);
        panelFiltros.add(lblEstado);
        panelFiltros.add(cmbEstado);

        panelBusqueda.add(panelFiltros, BorderLayout.CENTER);
        panelHistorial.add(panelBusqueda, BorderLayout.NORTH);

        // Tabla del historial de alquileres
        String[] columnas = {
            "ID", "Cliente", "Película",
            "Fecha alquiler", "Fecha límite",
            "Fecha devolución", "Precio (€)", "Estado"
        };

        modelo = new DefaultTableModel(columnas, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columna) {
                if (columna == 0) {
                    return Integer.class;
                } else if (columna == 6) {
                    return Double.class;
                } else {
                    return String.class;
                }
            }
        };

        JTable tablaAlquileres = new JTable(modelo);
        tablaAlquileres.setRowHeight(28);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(JTable table,
                    Object value, boolean isSelected, boolean hasFocus,
                    int row, int column) {

                super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);

                setHorizontalAlignment(SwingConstants.CENTER);

                String estado = table.getValueAt(row, 
                        table.convertColumnIndexToView(7)).toString();

                if (!isSelected) {
                	if (estado.equals("Activo")) {
                	    setBackground(Color.LIGHT_GRAY);
                	} else {
                	    setBackground(Color.WHITE);
                	}

                    setForeground(Color.BLACK);
                }

                if (value instanceof Double) {
                    setText(String.format("%.2f", value));
                }

                return this;
            }
        };

        tablaAlquileres.setDefaultRenderer(Object.class, renderer);
        tablaAlquileres.setDefaultRenderer(String.class, renderer);
        tablaAlquileres.setDefaultRenderer(Integer.class, renderer);
        tablaAlquileres.setDefaultRenderer(Double.class, renderer);

        tablaAlquileres.setAutoCreateRowSorter(true);
        tablaAlquileres.getColumnModel().getColumn(0).setPreferredWidth(30);
        tablaAlquileres.getColumnModel().getColumn(1).setPreferredWidth(180);
        tablaAlquileres.getColumnModel().getColumn(2).setPreferredWidth(150);
        cargarAlquileres();


        JScrollPane scrollTabla = new JScrollPane(tablaAlquileres);
        panelHistorial.add(scrollTabla, BorderLayout.CENTER);
        panelCentral.add(panelHistorial, BorderLayout.CENTER);

        // Buscar mientras se escribe
        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarAlquileres();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarAlquileres();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarAlquileres();
            }
        });

        // Filtrar al cambiar el estado seleccionado
        cmbEstado.addActionListener(e -> filtrarAlquileres());

        mainPanel.add(panelCentral, BorderLayout.CENTER);

        // Panel inferior: botón registrar
        JPanel panelBotones = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );
        panelBotones.setBackground(Color.BLACK);

        JButton btnRegistrar = new JButton("Registrar alquiler");
        btnRegistrar.setBackground(new Color(255, 195, 40));

        btnRegistrar.addActionListener(e -> registrarAlquiler());

        panelBotones.add(btnRegistrar);
        panelRegistro.add(panelBotones, BorderLayout.SOUTH);
    }

    private JLabel crearEtiqueta(String texto) {

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setHorizontalAlignment(SwingConstants.RIGHT);

        return etiqueta;
    }

    // Cargar los clientes registrados en la base de datos
    private void cargarClientes() {

        String sql = "SELECT id_usuario, nombre, apellidos "
                   + "FROM usuarios "
                   + "WHERE tipo_usuario = 'cliente'";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {

                int id = resultado.getInt("id_usuario");

                String nombre = resultado.getString("nombre")
                        + " " + resultado.getString("apellidos");

                cmbCliente.addItem(nombre);
                clientes.add(id);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "Error al cargar los clientes."
            );
            e.printStackTrace();
        }
    }

    // Cargar las películas y sus precios de la base de datos
    private void cargarPeliculas() {

        String sql = "SELECT id_pelicula, titulo, precio_alquiler "
                   + "FROM peliculas";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {

                int id = resultado.getInt("id_pelicula");

                String titulo = resultado.getString("titulo");

                double precio = resultado.getDouble("precio_alquiler");

                cmbPelicula.addItem(titulo);
                peliculas.add(id);
                precios.add(precio);

            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this, "Error al cargar las películas."
            );
            e.printStackTrace();
        }
    }

    // Mostrar el precio real de la película seleccionada
    private void actualizarPrecio() {

        int indice = cmbPelicula.getSelectedIndex() - 1;

        txtPrecio.setText("");

        if (indice >= 0 && indice < precios.size()) {
            txtPrecio.setText(
                String.format("%.2f", precios.get(indice))
            );
        }
    }

    // Mostrar las copias disponibles de la película seleccionada
    private void actualizarDisponibilidad() {

        int indice = cmbPelicula.getSelectedIndex() - 1;

        txtDisponibilidad.setText("");

        if (indice < 0 || indice >= peliculas.size()) {
            return;
        }

        int idPelicula = peliculas.get(indice);

        String sql = "SELECT p.stock_total - "
                + "(SELECT COUNT(*) FROM alquileres a "
                + "WHERE a.id_pelicula = p.id_pelicula "
                + "AND a.fecha_devolucion IS NULL) AS disponibles "
                + "FROM peliculas p WHERE p.id_pelicula = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setInt(1, idPelicula);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    int disponibles = resultado.getInt("disponibles");

                    if (disponibles <= 0) {
                        txtDisponibilidad.setText("Sin copias disponibles");
                    } else if (disponibles == 1) {
                        txtDisponibilidad.setText("1 copia disponible");
                    } else {
                        txtDisponibilidad.setText(
                                disponibles + " copias disponibles");
                    }
                }
            }

        } catch (SQLException e) {
            txtDisponibilidad.setText("Error al consultar");
            e.printStackTrace();
        }
    }

    private void registrarAlquiler() {

        if (cmbCliente.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un cliente.");
            return;
        }

        if (cmbPelicula.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una película.");
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Quieres registrar este alquiler?",
                "Confirmar alquiler",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        // Obtener los identificadores del cliente y la película
        int idUsuario = clientes.get(cmbCliente.getSelectedIndex() - 1);
        int idPelicula = peliculas.get(cmbPelicula.getSelectedIndex() - 1);

        // Registrar el alquiler si quedan copias disponibles
        String sql = "INSERT INTO alquileres "
                + "(id_usuario, id_pelicula, fecha_alquiler, fecha_limite, precio) "
                + "SELECT ?, p.id_pelicula, ?, ?, p.precio_alquiler "
                + "FROM peliculas p WHERE p.id_pelicula = ? "
                + "AND p.stock_total > (SELECT COUNT(*) FROM alquileres a "
                + "WHERE a.id_pelicula = p.id_pelicula "
                + "AND a.fecha_devolucion IS NULL) "
                + "AND EXISTS (SELECT 1 FROM usuarios u "
                + "WHERE u.id_usuario = ? AND u.tipo_usuario = 'cliente')";

        LocalDate hoy = LocalDate.now();

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setInt(1, idUsuario);
            consulta.setString(2, hoy.toString());
            consulta.setString(3, hoy.plusDays(3).toString());
            consulta.setInt(4, idPelicula);
            consulta.setInt(5, idUsuario);

            if (consulta.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(this,
                        "No hay copias disponibles o el cliente o película ya no existe.");
                return;
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al registrar el alquiler.");
            e.printStackTrace();
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Alquiler registrado correctamente.");

        // Actualizar la tabla
        cargarAlquileres();

        // Restablecer los campos
        cmbCliente.setSelectedIndex(0);
        cmbPelicula.setSelectedIndex(0);
        txtFecha.setText(hoy.toString());
        txtFechaLimite.setText(hoy.plusDays(3).toString());
    }

    // Cargar todos los alquileres del historial
    private void cargarAlquileres() {

        String sql = "SELECT a.id_alquiler, u.nombre, u.apellidos, p.titulo, "
                + "a.fecha_alquiler, a.fecha_limite, a.fecha_devolucion, a.precio "
                + "FROM alquileres a "
                + "JOIN usuarios u ON a.id_usuario = u.id_usuario "
                + "JOIN peliculas p ON a.id_pelicula = p.id_pelicula "
                + "ORDER BY a.id_alquiler DESC";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            historial.clear();

            while (resultado.next()) {

                String fechaDevolucion = resultado.getString("fecha_devolucion");
                String estado;

                if (fechaDevolucion == null) {
                    fechaDevolucion = "-";
                    estado = "Activo";
                } else {
                    estado = "Devuelto";
                }

                Object[] fila = {
                    resultado.getInt("id_alquiler"),
                    resultado.getString("nombre") + " "
                            + resultado.getString("apellidos"),
                    resultado.getString("titulo"),
                    resultado.getString("fecha_alquiler"),
                    resultado.getString("fecha_limite"),
                    fechaDevolucion,
                    resultado.getDouble("precio"),
                    estado
                };

                historial.add(fila);
            }

            filtrarAlquileres();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar los alquileres.");
            e.printStackTrace();
        }
    }

    // Filtrar alquileres por cliente, película y estado
    private void filtrarAlquileres() {

        String texto = txtBusqueda.getText().trim().toLowerCase();
        String estadoSeleccionado = (String) cmbEstado.getSelectedItem();

        modelo.setRowCount(0);

        for (Object[] fila : historial) {

            String cliente = fila[1].toString().toLowerCase();
            String pelicula = fila[2].toString().toLowerCase();
            String estado = fila[7].toString();

            boolean coincideBusqueda = false;
            boolean coincideEstado = false;

            if (cliente.contains(texto) || pelicula.contains(texto)) {
                coincideBusqueda = true;
            }

            if (estadoSeleccionado.equals("Todos")) {
                coincideEstado = true;
            } else if (estadoSeleccionado.equals("Activos") && estado.equals("Activo")) {
                coincideEstado = true;
            } else if (estadoSeleccionado.equals("Devueltos") && estado.equals("Devuelto")) {
                coincideEstado = true;
            }

            if (coincideBusqueda && coincideEstado) {
                modelo.addRow(fila);
            }
        }
    }


   }