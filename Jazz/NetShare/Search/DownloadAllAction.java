package Jazz.NetShare.Search;

import Jazz.NetShare.*; 
import javax.swing.*;
import java.awt.event.*;

public class DownloadAllAction extends AbstractAction {

	public void actionPerformed(ActionEvent ae) {
		try {
			SearchMediator.doDownload();
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
	}
	
}
