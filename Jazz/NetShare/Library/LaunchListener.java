package Jazz.NetShare.Library;

import java.awt.event.*;

/** 
 * This class responds to a launch event by notifying the table that its
 * selected files should be launched, either in their associated 
 * applications or in our media players.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class LaunchListener implements ActionListener {

	public void actionPerformed(ActionEvent ae) {
		try {
			LibraryMediator.instance().launch();
		} catch(Exception e) {
			LibraryMediator.showInternalError(e);
		}
	}
}
