package Jazz.NetShare.Library;

import java.awt.event.*;

/** 
 * This class responds to an edit event by notifying the mediator that
 * the user would like to annotate the selected files.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class AnnotateListener implements ActionListener {

	public void actionPerformed(ActionEvent ae) {
		try {
			LibraryMediator.instance().editMeta();
		} catch(Exception e) {
			LibraryMediator.showInternalError(e);
		}
	}
}
