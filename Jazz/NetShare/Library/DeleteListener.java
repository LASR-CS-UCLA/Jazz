package Jazz.NetShare.Library;

import java.awt.event.*;

/** 
 * This class responds to a delete event by notifying the table (through the
 * mediator) that the selected rows should be deleted.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class DeleteListener implements ActionListener {

	public void actionPerformed(ActionEvent ae) {
		try {
			LibraryMediator.instance().deleteTableRows();
		} catch(Exception e) {
			LibraryMediator.showInternalError(e);
		}
	}
}
