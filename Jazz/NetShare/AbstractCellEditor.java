package Jazz.NetShare;


import java.awt.Component;
import java.awt.event.*;
import java.awt.AWTEvent;
import javax.swing.*;
import javax.swing.event.*;
import java.util.EventObject;
import java.io.Serializable;

/**
 * Editting has been disabled for now.
 */

public class AbstractCellEditor implements CellEditor {

    protected EventListenerList listenerList = null;

    public Object getCellEditorValue() { return null; }
    public boolean isCellEditable(EventObject e) { return true; }
    public boolean shouldSelectCell(EventObject anEvent) { return false; }
    public boolean stopCellEditing() { return true; }
    public void cancelCellEditing() {}

    public void addCellEditorListener(CellEditorListener l) {
    }

    public void removeCellEditorListener(CellEditorListener l) {
    }

    /**
     * Butchered by greg.
     */
    protected void fireEditingStopped() {
    }

    /**
     * Butchered by Greg.
     */
    protected void fireEditingCanceled() {
    }
}
