package Jazz.NetShare.Search;

import Jazz.NetShare.*;
import javax.swing.*;
import java.awt.event.*;

/**
 * This class responds to chat events by attempting to open a 
 * chat session with a host.
 */
final class ChatListener implements ActionListener {

    public void actionPerformed(ActionEvent ae) {
		try {
			SearchMediator.doChat();
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
    }
}
