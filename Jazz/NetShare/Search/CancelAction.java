package Jazz.NetShare.Search;

import Jazz.NetShare.*; 
import javax.swing.*;
import java.awt.event.*;

public class CancelAction extends AbstractAction {
	//private StandardSearchView _ssview;
	
	//public CancelAction(StandardSearchView ssview) {
	//_ssview = ssview;
	//}
		
	//public boolean isEnabled() {
	//return true;
	//}
	public void actionPerformed(ActionEvent ae) {
		try {
			SearchMediator.killSearch();
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
	}
	
}
