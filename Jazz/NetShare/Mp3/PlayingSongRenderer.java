package Jazz.NetShare.Mp3;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/** Simply draws all the strings of the playing song in the correct row a
 *  different color.
 */
class PlayingSongRenderer extends DefaultTableCellRenderer {
    /** The color to show measured speeds in.  This is dark green,
     *  similar to the color on the connected status icon. */
    public static final Color MEASURED_COLOR=new Color(7, 170, 0);
    
    public Component getTableCellRendererComponent(JTable table,
                                                   Object value, 
                                                   boolean isSel, 
                                                   boolean hasFocus,
                                                   int row,
                                                   int column) {        
        //Note that we don't display all the information in the column.
        Component ret=super.getTableCellRendererComponent(table, value, 
                                                          isSel, hasFocus, 
                                                          row, column);
        //Render measured speeds in green, others in black.  The second call is
        //necessary to prevent everything from turning green, since one renderer
        //is shared among all cells.
        if (PlayListGUI.instance().getPlayIndex() == row)
            ret.setForeground(MEASURED_COLOR);
        else
            ret.setForeground(Color.black);
        return ret;
    }
}
