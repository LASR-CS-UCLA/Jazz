package Jazz.NetShare.Download;

import com.limegroup.gnutella.gui.*;
import javax.swing.*;
import java.awt.event.*;


/**
 * This class is an <tt>ActionListener</tt> that resumes the selected downloads
 * in the download window.
 */
final class LaunchListener implements ActionListener {
	
	public void actionPerformed(ActionEvent ae) {
		try {
			DownloadMediator.launchSelectedDownloads();
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
	}
}
