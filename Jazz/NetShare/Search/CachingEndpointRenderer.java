package Jazz.NetShare.Search;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

/** Draws CachingEndpoints's appropriately colorized */
class CachingEndpointRenderer extends DefaultTableCellRenderer {
    public Component getTableCellRendererComponent(JTable table,
                                                   Object value, 
                                                   boolean isSel, 
                                                   boolean hasFocus,
                                                   int row,
                                                   int column) {        
        //Note that we don't display all the information in the column.
        CachingEndpoint e=(CachingEndpoint)value;
        String tag;
        if (e.isNormal())
            tag=e.getHostname();
        else 
            tag="Multiple ("+e.numLocations()+")";
        Component ret=super.getTableCellRendererComponent(
            table, tag, isSel, hasFocus, row, column);                                                        
        //Render private IP addresses in red, others in black.  The second call
        //is necessary to prevent everything from turning red, since one
        //renderer is shared among all cells.
        if (e.isPrivateAddress())
            ret.setForeground(Color.red);
        else
            ret.setForeground(Color.black);
        return ret;
    }
}
