package Jazz.NetShare.Download;

import com.limegroup.gnutella.gui.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.*;

/**
 * This class is an <tt>ActionListener</tt> that kills the selected downloads
 * in the download window.
 */
final class KillListener implements ActionListener {

	public void actionPerformed(ActionEvent ae) {
		try {
			DownloadMediator.killSelectedDownloads();
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
	}	
}
