package Jazz.NetShare.Library;

import java.awt.event.*;
import java.io.*;
import com.limegroup.gnutella.xml.LimeXMLUtils;
import Jazz.NetShare.Mp3.PlayListGUI;

/** Handles a Button Press for "Add To PlayList"
 */
final class AddPlayListListener implements ActionListener {
	
	private final PlayListGUI PLAY_LIST = PlayListGUI.instance();

	private final LibraryMediator LIBRARY_MEDIATOR = 
		LibraryMediator.instance();

	public void actionPerformed(ActionEvent ae) {
		try {
			int[] sel = LIBRARY_MEDIATOR.getSelectedRows();
			for (int i = 0; 
				 (sel != null) && (i < sel.length); 
				 i++) {
				File currFile = LIBRARY_MEDIATOR.getTableFile(sel[i]);
				if ((currFile != null) &&
					LimeXMLUtils.isMP3File(currFile))
					PLAY_LIST.addFileToPlayList(currFile);
			}
		} catch(Exception e) {
			LibraryMediator.showInternalError(e);
		}
	}
}
