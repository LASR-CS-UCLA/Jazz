package Jazz.NetShare;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 * This class contains the logo and the searching icon for the application.
 */
final class LogoPanel extends BoxPanel {

	/**
	 * Icon for the when we're searching.
	 */
	private final ImageIcon SEARCHING_ICON =
		GUIMediator.getImageResource("NetShareSymbol.jpg");

	/**
	 * Icon for not searching.
	 */
	private final ImageIcon NOT_SEARCHING_ICON =
		GUIMediator.getImageResource("NetShareSymbol.jpg");

	/**
	 * Constant for the <tt>JLabel</tt> used for displaying the lime/spinning
	 * lime search status indicator.
	 */
	private final JLabel ICON_LABEL = new JLabel(NOT_SEARCHING_ICON);

	/**
	 * Constructs a new panel containing the logo and the search icon.
	 */
	LogoPanel() {
		super(BoxPanel.X_AXIS);
		ImageIcon logoIcon = GUIMediator.getImageResource("NetShareLogo.jpg");
		final JLabel LOGO_LABEL = new JLabel(logoIcon);
		LOGO_LABEL.setSize(logoIcon.getIconWidth(),
						   logoIcon.getIconHeight());
		ICON_LABEL.setSize(SEARCHING_ICON.getIconWidth(),
						   SEARCHING_ICON.getIconHeight());

		this.add(ICON_LABEL);
		this.add(GUIMediator.getHorizontalSeparator());
		this.add(LOGO_LABEL);
		Dimension dim = new Dimension(LOGO_LABEL.getSize().width+
									  ICON_LABEL.getSize().width+12,
									  ICON_LABEL.getSize().height);
		this.setSize(dim.width, dim.height);

		final LogoPanel LOGO_PANEL = this;

		this.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent me) {
				try {
					GUIMediator.openURL("http://www.cs.ucla.edu/~jaideep/NetShare");
				} catch(IOException e) {
					// nothing we should do here
				}
			}

			public void mouseEntered(MouseEvent me){
				LOGO_PANEL.setCursor(new Cursor(Cursor.HAND_CURSOR));
			}
		});
	}

	/**
	 * Sets the searching or not searching status of the application.
	 *
	 * @param searching the searching status of the application
	 */
	void setSearching(boolean searching) {
		if(searching) {
			ICON_LABEL.setIcon(SEARCHING_ICON);
		} else {
			ICON_LABEL.setIcon(NOT_SEARCHING_ICON);
		}
	}
}
