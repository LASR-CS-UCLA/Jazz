package Jazz.NetShare.Search;

import Jazz.NetShare.*;
import javax.swing.*;
import java.awt.event.*;

/**
 * This class listens for events that should stop the currently
 * active search.
 */
final class StopListener implements ActionListener {

	public void actionPerformed(ActionEvent ae) {
		try {
			SearchMediator.stopSearch();
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
	}
}
