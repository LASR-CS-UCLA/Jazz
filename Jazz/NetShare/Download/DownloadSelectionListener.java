package Jazz.NetShare.Download;

import javax.swing.event.*;
import javax.swing.*;

/**
 * This class listens for selections of rows in the download window.
 */
final class DownloadSelectionListener implements ListSelectionListener {

	/**
	 * Implements the <tt>ListSelectionListener</tt> interface, setting
	 * the states of buttons, menus, and anything else depending on the
	 * characteristics of the currently selected row.
	 *
	 * @param e the event producing the selection change
	 */
	public void valueChanged(ListSelectionEvent e) {
        //Ignore extra messages.
        if (e.getValueIsAdjusting()) return;
        
        ListSelectionModel lsm = (ListSelectionModel)e.getSource();
        if (lsm.isSelectionEmpty()) {
			DownloadMediator.handleNoRowsSelected();
        } else {
			DownloadMediator.handleRowSelection(lsm.getMinSelectionIndex());
        }
    }

}
