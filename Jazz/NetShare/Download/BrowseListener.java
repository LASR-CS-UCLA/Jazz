package Jazz.NetShare.Download;

import javax.swing.*;
import java.awt.event.*;


/**
 * This class is an <tt>ActionListener</tt> that resumes the selected downloads
 * in the download window.
 */
final class BrowseListener implements ActionListener {
	
	public void actionPerformed(ActionEvent e) {
		DownloadMediator.browseSelectedDownloads();
	}
}
