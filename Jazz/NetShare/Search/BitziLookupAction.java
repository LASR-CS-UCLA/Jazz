package Jazz.NetShare.Search;

import javax.swing.*;
import java.awt.event.*;

/**
 * This class performs the Bitzi lookup of the selected search
 * results.
 */
final class BitziLookupAction implements ActionListener {
   	
	public void actionPerformed(ActionEvent e) {
		SearchMediator.doBitziLookup();
	}
		
}
