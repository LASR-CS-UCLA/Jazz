package Jazz.NetShare.Download;

import com.limegroup.gnutella.gui.*;
import javax.swing.*;
import java.awt.event.*;
import java.awt.*;

/**
 * This class contains the buttons in the download window, allowing
 * classes in this package to enable or disable buttons at specific
 * indeces in the row.
 */
final class DownloadButtons {
	
	/**
	 * The row of buttons for the donwload window.
	 */
	private final ButtonRow BUTTONS;

	/**
	 * The index of the kill button in the button row.
	 */
	static final int KILL_BUTTON   = 0;

	/**
	 * The index of the resume button in the button row.
	 */
	static final int RESUME_BUTTON = 1;

	/**
	 * The index of the launch button in the button row.
	 */
	static final int LAUNCH_BUTTON = 2;

	/**
	 * The index of the chat button in the button row.
	 */
	static final int CHAT_BUTTON = 3;

	/**
	 * The index of the clear button in the button row.
	 */
	static final int CLEAR_BUTTON  = 4;
	
	/**
	 * The constructor creates the row of buttons with their associated
	 * listeners.
	 */
	DownloadButtons() {
        String[] buttonLabelKeys = {
			"DOWNLOAD_KILL_BUTTON_LABEL",
			"DOWNLOAD_RESUME_BUTTON_LABEL",
			"GENERAL_LAUNCH_BUTTON_LABEL",
			"GENERAL_CHAT_BUTTON_LABEL",
			"DOWNLOAD_CLEAR_BUTTON_LABEL",
		};
        String[] buttonTipKeys = {
			"DOWNLOAD_KILL_BUTTON_TIP",
			"DOWNLOAD_RESUME_BUTTON_TIP",
			"GENERAL_LAUNCH_BUTTON_TIP",
			"GENERAL_CHAT_BUTTON_TIP",
			"DOWNLOAD_CLEAR_BUTTON_TIP",
		};

		ActionListener[] buttonListeners = {
			new KillListener(),
			new ResumeListener(),
			new LaunchListener(),
			new ChatListener(),
			new ClearListener(),
		};

		BUTTONS = new ButtonRow(buttonLabelKeys,buttonTipKeys,buttonListeners);
	}

	/**
	 * Sets the enabled/disabled state of the button at the given button index.
	 *
	 * @param BUTTON_INDEX the index of the button to change
	 * @param ENABLED the state to change the button to
	 */
	void setButtonEnabled(final int BUTTON_INDEX, final boolean ENABLED) {
		BUTTONS.setButtonEnabled(BUTTON_INDEX, ENABLED);
	}

	/**
	 * Returns the <tt>Component</tt> instance containing all of the buttons.
	 *
	 * @return the <tt>Component</tt> instance containing all of the buttons
	 */
	Component getComponent() {
		return BUTTONS;
	}
	
}
