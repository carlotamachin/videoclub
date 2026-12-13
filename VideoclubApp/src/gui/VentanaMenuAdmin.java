package gui;

import javax.swing.JFrame;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;

import javax.swing.*;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import main.GestorNotas;
import main.GestorUsuarios;
import modelo.NotaPersonal;

public class VentanaMenuAdmin extends JFrame {

	private static final long serialVersionUID = 1L;
	JPanel mainPanel;
	private int idUsuario;
	private JTextField txtNota;
	private JTable tablaNotas;
	private DefaultTableModel modeloNotas;

	public VentanaMenuAdmin(int idUsuario) {
		this.idUsuario = idUsuario;
		setTitle("Videoclub - Menú de administrador");
		this.setSize(900, 600);
		this.setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		mainPanel = new JPanel(new BorderLayout());
		mainPanel.setBackground(Color.BLACK);

		cargarComponentes();

		add(mainPanel);

		setVisible(true);
	}

	private void cargarComponentes() {

		// panel superior
		JPanel panelSuperior = new JPanel();
		panelSuperior.setLayout(new BorderLayout());
		panelSuperior.setBackground(Color.BLACK);

		// parte de la izquierda
		JPanel panelIzquierda = new JPanel();
		panelIzquierda.setBackground(Color.BLACK);

		JLabel lblLogo = new JLabel();
		ImageIcon logo = cargarImagen("resources/images/logo_videoclub.png", new Dimension(60, 60));
		lblLogo.setIcon(logo);

		GestorUsuarios gestor = new GestorUsuarios();
		String nombre = gestor.obtenerNombreUsuario(idUsuario);
		JLabel lblSaludo = new JLabel("Hola, " + nombre);
		lblSaludo.setForeground(Color.WHITE);

		panelIzquierda.add(lblLogo);
		panelIzquierda.add(lblSaludo);

		panelSuperior.add(panelIzquierda, BorderLayout.WEST);

		// parte de la derecha
		JPanel panelDerecha = new JPanel();
		panelDerecha.setBackground(Color.BLACK);

		// boton de menu
		JButton btnInicio = new JButton("Menú");
		btnInicio.setBackground(new Color(255, 195, 40));
		btnInicio.setForeground(Color.BLACK);
		btnInicio.setEnabled(false);

		// boton de gestion de clientes
		JButton btnClientes = new JButton("Clientes");
		btnClientes.setBackground(new Color(255, 195, 40));
		btnClientes.setForeground(Color.BLACK);

		btnClientes.addActionListener(e -> {
			new VentanaClientes(idUsuario);
			dispose();
		});

		// boton de gestion de peliculas
		JButton btnPeliculas = new JButton("Películas");
		btnPeliculas.setBackground(new Color(255, 195, 40));
		btnPeliculas.setForeground(Color.BLACK);

		btnPeliculas.addActionListener(e -> {
			new VentanaPeliculas(true, idUsuario);
			dispose();
		});

		// boton de gestion de alquileres
		JButton btnAlquileres = new JButton("Alquileres");
		btnAlquileres.setBackground(new Color(220, 35, 40));
		btnAlquileres.setForeground(Color.WHITE);

		btnAlquileres.addActionListener(e -> {
			new VentanaAlquileres(idUsuario);
			dispose();
		});

		// boton de gestion de devoluciones
		JButton btnDevoluciones = new JButton("Devoluciones");
		btnDevoluciones.setBackground(new Color(220, 35, 40));
		btnDevoluciones.setForeground(Color.WHITE);

		btnDevoluciones.addActionListener(e -> {
			new VentanaDevoluciones(idUsuario);
			dispose();
		});

		// boton de estadisticas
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

		mainPanel.add(panelSuperior, BorderLayout.NORTH);

		// notas
		JPanel panelNotas = new JPanel(new BorderLayout(10, 10));
		panelNotas.setBackground(Color.BLACK);
		panelNotas.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		JPanel panelEntrada = new JPanel(new BorderLayout(10, 10));
		panelEntrada.setBackground(Color.BLACK);

		JLabel lblTitulo = new JLabel("Notas del personal");
		lblTitulo.setForeground(Color.WHITE);

		txtNota = new JTextField();

		JButton btnAnadir = new JButton("Añadir nota");
		btnAnadir.setBackground(new Color(255, 195, 40));

		panelEntrada.add(lblTitulo, BorderLayout.NORTH);
		panelEntrada.add(txtNota, BorderLayout.CENTER);
		panelEntrada.add(btnAnadir, BorderLayout.EAST);

		panelNotas.add(panelEntrada, BorderLayout.NORTH);

		String[] columnas = { "ID", "Nota", "Autor", "Estado" };

		modeloNotas = new DefaultTableModel(columnas, 0) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tablaNotas = new JTable(modeloNotas);
		tablaNotas.setRowHeight(30);
		tablaNotas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaNotas.setDefaultRenderer(Object.class, new FilaRenderer());

		tablaNotas.getColumnModel().getColumn(1).setPreferredWidth(400);

		JScrollPane scroll = new JScrollPane(tablaNotas);
		scroll.getViewport().setBackground(Color.BLACK);
		panelNotas.add(scroll, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel();
		panelBotones.setBackground(Color.BLACK);

		JButton btnEditar = new JButton("Editar nota");
		btnEditar.setBackground(new Color(255, 195, 40));

		JButton btnCompletar = new JButton("Marcar como hecha");
		btnCompletar.setBackground(new Color(255, 195, 40));

		JButton btnEliminar = new JButton("Eliminar nota");
		btnEliminar.setBackground(new Color(220, 35, 40));
		btnEliminar.setForeground(Color.WHITE);

		panelBotones.add(btnEditar);
		panelBotones.add(btnCompletar);
		panelBotones.add(btnEliminar);

		panelNotas.add(panelBotones, BorderLayout.SOUTH);
		mainPanel.add(panelNotas, BorderLayout.CENTER);

		btnAnadir.addActionListener(e -> {
			String texto = txtNota.getText().trim();

			if (texto.isEmpty()) {
				JOptionPane.showMessageDialog(this, "Escribe una nota.");
				return;
			}

			GestorNotas gestorNotas = new GestorNotas();

			if (gestorNotas.anadirNota(texto, idUsuario)) {
				txtNota.setText("");
				cargarNotas();
			} else {
				JOptionPane.showMessageDialog(this, "No se ha podido añadir la nota.");
			}
		});

		btnEditar.addActionListener(e -> {
			int fila = tablaNotas.getSelectedRow();

			if (fila == -1) {
				JOptionPane.showMessageDialog(this, "Selecciona una nota.");
				return;
			}

			int filaModelo = tablaNotas.convertRowIndexToModel(fila);
			int idNota = (Integer) modeloNotas.getValueAt(filaModelo, 0);
			String textoActual = modeloNotas.getValueAt(filaModelo, 1).toString();

			String nuevoTexto = JOptionPane.showInputDialog(this, "Modifica el texto de la nota:", textoActual);

			if (nuevoTexto == null) {
				return;
			}

			if (nuevoTexto.trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "La nota no puede estar vacía.");
				return;
			}

			GestorNotas gestorNotas = new GestorNotas();

			if (gestorNotas.modificarNota(idNota, nuevoTexto)) {
				cargarNotas();
			} else {
				JOptionPane.showMessageDialog(this, "No se ha podido modificar la nota.");
			}
		});

		btnCompletar.addActionListener(e -> {
			int fila = tablaNotas.getSelectedRow();

			if (fila == -1) {
				JOptionPane.showMessageDialog(this, "Selecciona una nota.");
				return;
			}

			int filaModelo = tablaNotas.convertRowIndexToModel(fila);
			int idNota = (Integer) modeloNotas.getValueAt(filaModelo, 0);

			GestorNotas gestorNotas = new GestorNotas();

			if (gestorNotas.completarNota(idNota)) {
				cargarNotas();
			} else {
				JOptionPane.showMessageDialog(this, "No se ha podido completar la nota.");
			}
		});

		btnEliminar.addActionListener(e -> {
			int fila = tablaNotas.getSelectedRow();

			if (fila == -1) {
				JOptionPane.showMessageDialog(this, "Selecciona una nota.");
				return;
			}

			int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres eliminar la nota seleccionada?",
					"Eliminar nota", JOptionPane.YES_NO_OPTION);

			if (respuesta == JOptionPane.YES_OPTION) {
				int filaModelo = tablaNotas.convertRowIndexToModel(fila);
				int idNota = (Integer) modeloNotas.getValueAt(filaModelo, 0);

				GestorNotas gestorNotas = new GestorNotas();

				if (gestorNotas.eliminarNota(idNota)) {
					cargarNotas();
				} else {
					JOptionPane.showMessageDialog(this, "No se ha podido eliminar la nota.");
				}
			}
		});

		cargarNotas();

	}

	private ImageIcon cargarImagen(String imagen, Dimension dimension) {
		ImageIcon imageIcon = new ImageIcon(imagen);

		Image img = imageIcon.getImage();

		Image newimg = img.getScaledInstance((int) dimension.getWidth(), (int) dimension.getHeight(),
				Image.SCALE_SMOOTH);

		return new ImageIcon(newimg);
	}

	private void cargarNotas() {
		modeloNotas.setRowCount(0);

		GestorNotas gestorNotas = new GestorNotas();

		for (NotaPersonal nota : gestorNotas.obtenerNotas()) {
			String estado;

			if (nota.isCompletada()) {
				estado = "Hecha";
			} else {
				estado = "Pendiente";
			}

			Object[] fila = { nota.getIdNota(), nota.getTexto(), nota.getAutor(), estado };

			modeloNotas.addRow(fila);
		}
	}

}
