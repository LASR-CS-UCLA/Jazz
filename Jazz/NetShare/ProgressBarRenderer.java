package Jazz.NetShare;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * This class handles rendering a <tt>JProgressBar</tt> for improved
 * performance in tables.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public class ProgressBarRenderer extends JProgressBar
	implements TableCellRenderer {
	
	private Border _selectedBorder;
	private Border _unselectedBorder;
	
	/**
	 * Sets the font, border, and colors for the progress bar.
	 *
	 * @param table the <tt>JTable</tt> instance used to obtain the colors
	 * to use for rendering
	 */
	public ProgressBarRenderer(JTable table) {		
		setStringPainted(true);
		Font font = getFont();
		Font newFont = new Font(font.getName(), Font.BOLD, 9);
		setFont(newFont);
		Color sc = table.getSelectionBackground();
		Color uc = table.getBackground();
		_selectedBorder = BorderFactory.createMatteBorder(2,5,2,5,sc);		
		_unselectedBorder = BorderFactory.createMatteBorder(2,5,2,5,uc);
	}
	
	
	public Component getTableCellRendererComponent
		(JTable table,Object value,boolean isSel,
		 boolean hasFocus,int row,int column) {
		int v = ((ProgressBarHolder)value).getValue();
		String s = Integer.toString(v) + "%";
		setValue(v);
		setString(s);	   
		
		if(isSel)
			setBorder(_selectedBorder);
		else
			setBorder(_unselectedBorder);
		return this;
	}   
	
}
