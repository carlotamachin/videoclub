package gui;

import java.awt.Color;
import java.awt.Component;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class FilaRenderer extends DefaultTableCellRenderer {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
			int row, int column) {
		// TODO Auto-generated method stub
		Component componente = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

		if (isSelected) {
			componente.setBackground(new Color(255, 195, 40));
			componente.setForeground(Color.BLACK);
		} else {
			if (row % 2 == 0) {
			    componente.setBackground(Color.BLACK);
			} else {
			    componente.setBackground(new Color(65, 65, 65));
			}

			componente.setForeground(Color.WHITE);
		}

		return componente;
	}
}
