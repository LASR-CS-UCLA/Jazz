package Jazz.NetShare.Search;

import Jazz.NetShare.*; 
import com.limegroup.gnutella.xml.gui.*; 
import javax.swing.*;
import java.awt.event.*;

/**
 * This class responds to search events, notifying the backend to 
 * trigger a search with the given criteria.
 */
final class SearchListener extends AbstractAction {

	public void actionPerformed(ActionEvent ae) {
		try {
			// don't search if we're not connected, as there's really
			// no point
			if(!GUIMediator.instance().isConnected()) return;
			InputPanel ip = SearchMediator.getCurrentInputPanel();
			if (ip != null) {
				SearchMediator.triggerSearchXML(ip);
				ip.clear();
			}
			else {
				SearchMediator.triggerSearch();
			}
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
	}
}
