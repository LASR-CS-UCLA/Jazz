package Jazz.NetShare.Library;

import java.awt.event.*;

/** 
 * This class responds to a refresh event by notifying the 
 * <tt>LibraryMediator</tt> that the library elements should be reloaded.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class RefreshListener implements ActionListener {

	public void actionPerformed(ActionEvent e) {
		LibraryMediator.instance().refresh();
	}
}
