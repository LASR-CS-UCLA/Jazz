package Jazz.NetShare.Search;

import java.beans.*;
import javax.swing.*;
import javax.swing.table.*;
import com.sun.java.util.collections.*;
import Jazz.NetShare.Search.*;

class ColumnSizeChangeListener implements PropertyChangeListener {
    
    ResultPanel panel;

    //constructor
    ColumnSizeChangeListener(ResultPanel rp){
        this.panel = rp;
    }

    public void propertyChange(PropertyChangeEvent e) {
        panel.columnsSizeChanged = true;//set the flag
    }
}
