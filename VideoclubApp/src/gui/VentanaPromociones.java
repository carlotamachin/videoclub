package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import modelo.GestorPeliculas;
import modelo.GestorPromociones;
import modelo.Pelicula;
import modelo.Promocion;

public class VentanaPromociones extends JFrame {

	private static final long serialVersionUID = 1L;

	private JTable tablaPromociones;
	private DefaultTableModel modeloPromociones;
	private JLabel lblEstado;

	private GestorPromociones gestorPromociones = new GestorPromociones();
	private GestorPeliculas gestorPeliculas = new GestorPeliculas();
	private List<Promocion> promociones = new ArrayList<>();

	public VentanaPromociones() {
		setTitle("Videoclub - Gestión de promociones");
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
		mainPanel.setBackground(Color.BLACK);
		mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
		JLabel lblTitulo = new JLabel("Promociones", JLabel.CENTER);
		lblTitulo.setForeground(Color.WHITE);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
		mainPanel.add(lblTitulo, BorderLayout.NORTH);
		String[] columnas = { "ID", "Película", "Nombre", "Descuento (%)", "Inicio", "Fin", "Estado" };
		modeloPromociones = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tablaPromociones = new JTable(modeloPromociones);
		tablaPromociones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaPromociones.setRowHeight(30);
		tablaPromociones.setDefaultRenderer(Object.class, new FilaRenderer());
		tablaPromociones.getColumnModel().getColumn(6).setCellRenderer(new FilaRenderer() {
			private static final long serialVersionUID = 1L;
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
					boolean hasFocus, int row, int column) {
				Component componente = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
						column);
				if (!isSelected) {
					if ("Activa".equals(value)) {
						componente.setForeground(new Color(0, 140, 0));
					} else if ("Próxima".equals(value)) {
						componente.setForeground(new Color(200, 120, 0));
					} else {
						componente.setForeground(new Color(200, 0, 0));
					}
				}
				componente.setFont(componente.getFont().deriveFont(Font.BOLD));
				return componente;
			}
		});
		mainPanel.add(new JScrollPane(tablaPromociones), BorderLayout.CENTER);

		JPanel panelBotones = new JPanel();
		panelBotones.setBackground(Color.BLACK);
		lblEstado = new JLabel();
		lblEstado.setForeground(Color.WHITE);
		JButton btnAnadir = new JButton("Añadir promoción");
		JButton btnModificar = new JButton("Modificar promoción");
		JButton btnEliminar = new JButton("Eliminar promoción");
		btnAnadir.setBackground(new Color(255, 195, 40));
		btnModificar.setBackground(new Color(255, 195, 40));
		btnEliminar.setBackground(new Color(220, 35, 40));
		btnEliminar.setForeground(Color.WHITE);
		btnAnadir.addActionListener(e -> mostrarFormulario(null));
		btnModificar.addActionListener(e -> {
			Promocion promocion = promocionSeleccionada();
			if (promocion != null) {
				mostrarFormulario(promocion);
			}
		});
		btnEliminar.addActionListener(e -> eliminarPromocion());
		panelBotones.add(lblEstado);
		panelBotones.add(btnAnadir);
		panelBotones.add(btnModificar);
		panelBotones.add(btnEliminar);
		mainPanel.add(panelBotones, BorderLayout.SOUTH);
		add(mainPanel);
		setSize(950, 500);
		setLocationRelativeTo(null);
		actualizarTabla();
		setVisible(true);
	}

	private void actualizarTabla() {
		lblEstado.setText("Cargando promociones...");
		Thread hiloCarga = new Thread(() -> {
			List<Promocion> cargadas = gestorPromociones.obtenerPromociones();
			SwingUtilities.invokeLater(() -> {
				promociones = cargadas;
				modeloPromociones.setRowCount(0);
				int activas = 0;
				for (Promocion promocion : promociones) {
					Object[] fila = { promocion.getId(), promocion.getTituloPelicula(), promocion.getNombre(),
							promocion.getDescuento(), promocion.getFechaInicio().toString(),
							promocion.getFechaFin().toString(), promocion.getEstado() };
					modeloPromociones.addRow(fila);
					if (promocion.getEstado().equals("Activa")) {
						activas++;
					}
				}
				lblEstado.setText(promociones.size() + " promociones | " + activas + " activas");
			});
		});
		hiloCarga.start();
	}

	private Promocion promocionSeleccionada() {
		int fila = tablaPromociones.getSelectedRow();
		if (fila == -1) {
			JOptionPane.showMessageDialog(this, "Selecciona una promoción.");
			return null;
		}
		int filaModelo = tablaPromociones.convertRowIndexToModel(fila);
		int id = (int) modeloPromociones.getValueAt(filaModelo, 0);
		for (Promocion promocion : promociones) {
			if (promocion.getId() == id) {
				return promocion;
			}
		}
		return null;
	}

	private void mostrarFormulario(Promocion promocion) {
		List<Pelicula> peliculas = gestorPeliculas.obtenerPeliculas();
		if (peliculas.isEmpty()) {
			JOptionPane.showMessageDialog(this, "No hay películas en la base de datos.");
			return;
		}
		JComboBox<String> cbPelicula = new JComboBox<>();
		for (Pelicula pelicula : peliculas) {
			cbPelicula.addItem(pelicula.getTitulo());
		}
		
		JTextField txtNombre = new JTextField();
		JTextField txtDescuento = new JTextField();
		JTextField txtInicio = new JTextField(LocalDate.now().toString());
		JTextField txtFin = new JTextField(LocalDate.now().plusDays(7).toString());
		if (promocion != null) {
			for (int i = 0; i < peliculas.size(); i++) {
				if (peliculas.get(i).getId() == promocion.getIdPelicula()) {
					cbPelicula.setSelectedIndex(i);
				}
			}
			txtNombre.setText(promocion.getNombre());
			txtDescuento.setText(String.valueOf(promocion.getDescuento()));
			txtInicio.setText(promocion.getFechaInicio().toString());
			txtFin.setText(promocion.getFechaFin().toString());
		}

		JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
		panel.add(new JLabel("Película:"));
		panel.add(cbPelicula);
		panel.add(new JLabel("Nombre:"));
		panel.add(txtNombre);
		panel.add(new JLabel("Descuento (%):"));
		panel.add(txtDescuento);
		panel.add(new JLabel("Fecha inicio (AAAA-MM-DD):"));
		panel.add(txtInicio);
		panel.add(new JLabel("Fecha fin (AAAA-MM-DD):"));
		panel.add(txtFin);
		String tituloDialogo;
		if (promocion == null) {
			tituloDialogo = "Añadir promoción";
		} else {
			tituloDialogo = "Modificar promoción";
		}

		int respuesta = JOptionPane.showConfirmDialog(this, panel, tituloDialogo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (respuesta != JOptionPane.OK_OPTION) {
			return;
		}

		String nombre = txtNombre.getText().trim();
		if (nombre.isEmpty()) {
			JOptionPane.showMessageDialog(this, "El nombre es obligatorio.");
			return;
		}
		double descuento;
		LocalDate inicio;
		LocalDate fin;
		try {
			descuento = Double.parseDouble(txtDescuento.getText().trim().replace(',', '.'));
			inicio = LocalDate.parse(txtInicio.getText().trim());
			fin = LocalDate.parse(txtFin.getText().trim());
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "El descuento debe ser un número.");
			return;
		} catch (DateTimeParseException ex) {
			JOptionPane.showMessageDialog(this, "Las fechas deben tener el formato AAAA-MM-DD (por ejemplo 2026-12-31).");
			return;
		}

		if (descuento < 0 || descuento > 100 || !Double.isFinite(descuento)) { // Recomendacion de la IA !Double.isFinite(descuento) para no poner valores extraños
			JOptionPane.showMessageDialog(this, "El descuento debe estar entre 0 y 100.");
			return;
		}
		if (fin.isBefore(inicio)) { //Comprobar que la fecha de fin sea mas tarde que el inicio
			JOptionPane.showMessageDialog(this, "La fecha de fin no puede ser anterior a la de inicio.");
			return;
		}

		int idPelicula = peliculas.get(cbPelicula.getSelectedIndex()).getId();
		boolean guardada;
		if (promocion == null) {
			guardada = gestorPromociones.anadirPromocion(new Promocion(idPelicula, nombre, descuento, inicio, fin));
		} else {
			promocion.setIdPelicula(idPelicula);
			promocion.setNombre(nombre);
			promocion.setDescuento(descuento);
			promocion.setFechaInicio(inicio);
			promocion.setFechaFin(fin);
			guardada = gestorPromociones.modificarPromocion(promocion);
		}

		if (guardada) {
			JOptionPane.showMessageDialog(this, "Promoción guardada correctamente.");
		} else {
			JOptionPane.showMessageDialog(this, "No se ha podido guardar la promoción en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
		}
		actualizarTabla();
	}

	private void eliminarPromocion() {
		Promocion promocion = promocionSeleccionada();
		if (promocion == null) {
			return;
		}
		int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres eliminar la promoción \"" + promocion.getNombre() + "\" de " + promocion.getTituloPelicula() + "?", "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
		if (respuesta == JOptionPane.YES_OPTION) {
			if (gestorPromociones.eliminarPromocion(promocion.getId())) {
				JOptionPane.showMessageDialog(this, "Promoción eliminada correctamente.");
			} else {
				JOptionPane.showMessageDialog(this, "No se ha podido eliminar la promoción de la base de datos.",
						"Error", JOptionPane.ERROR_MESSAGE);
			}
			actualizarTabla();
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new VentanaPromociones());
	}
}
