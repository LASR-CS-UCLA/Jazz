package Jazz.NetShare.Search;

import Jazz.NetShare.*; 
import javax.swing.*;
import java.awt.event.*;

/**
 * This class listens for events for attempting to purchase something
 * assoiated with the currently selected line.
 */
final class BuyListener extends AbstractAction {
    
    public void actionPerformed(ActionEvent ae) {
        try {
			SearchMediator.buy();
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}			
    }
}
