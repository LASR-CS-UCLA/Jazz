package Jazz.NetShare.Init;

import javax.swing.*;
import Jazz.NetShare.GUIConstants;
import Jazz.NetShare.NetShareConstants;
import Jazz.NetShare.BoxPanel;
import com.limegroup.gnutella.SettingsManager;

/**
 * This class displays a window to the user allowing them to specify
 * their connection speed.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class SpeedWindow extends SetupWindow {

	/**
	 * The four buttons that represent the speeds, and their button group.
	 */
	private ButtonGroup _speedGroup;
	private JRadioButton _modem;
	private JRadioButton _cable;
	private JRadioButton _t1;
	private JRadioButton _t3;

	/**
	 * Creates the window and its components.
	 */
	SpeedWindow(SetupManager manager) {
		super(manager, "SETUP_SPEED_TITLE", "SETUP_SPEED_LABEL");

		JPanel mainPanel = new BoxPanel(BoxLayout.X_AXIS);
		JPanel buttonPanel = new BoxPanel(BoxLayout.Y_AXIS);
		_speedGroup = new ButtonGroup();
		_modem = new JRadioButton(GUIConstants.MODEM_SPEED);
		_cable = new JRadioButton(GUIConstants.CABLE_SPEED);
		_t1 = new JRadioButton(GUIConstants.T1_SPEED);
		_t3 = new JRadioButton(GUIConstants.T3_SPEED);
		_modem.setSelected(true);
		_speedGroup.add(_modem);
		_speedGroup.add(_cable);
		_speedGroup.add(_t1);
		_speedGroup.add(_t3);
  		buttonPanel.add(_modem);
		buttonPanel.add(_cable);
		buttonPanel.add(_t1);
		buttonPanel.add(_t3);
		mainPanel.add(buttonPanel);
		mainPanel.add(Box.createHorizontalGlue());
		addSetupComponent(mainPanel);
	}

	/**
	 * Overrides applySettings in SetupWindow superclass.
	 * Applies the settings handled in this window.
	 */
	public void applySettings() throws ApplySettingsException {
		int speed = getSpeed();
		setDownloadSlots(speed);
		SettingsManager.instance().setConnectionSpeed(speed);
	}

	/**
	 * Returns the selected speed value.  If no speed was selected, 
	 * it returns the MODEM_SPEED.
	 *
	 * @return the selected speed value.  If no speed was selected, 
	 * it returns the MODEM_SPEED
	 */
	private int getSpeed() {
		if (_cable.isSelected())
			return NetShareConstants.CABLE_SPEED_INT;
		else if (_t1.isSelected())
			return NetShareConstants.T1_SPEED_INT;
		else if (_t3.isSelected())
			return NetShareConstants.T3_SPEED_INT;
		else
			return NetShareConstants.MODEM_SPEED_INT;
	}

	/**
	 * Sets the number of download slots based on the connection
	 * speed the user entered.
	 * 
	 * @param speed the speed of the connection to use for setting
	 *  the download slots
	 */
	private void setDownloadSlots(int speed) {
		SettingsManager settings = SettingsManager.instance();
		if(speed == NetShareConstants.MODEM_SPEED_INT) {
			settings.setMaxSimDownload(3);
		}
		else if(speed == NetShareConstants.CABLE_SPEED_INT) {
			settings.setMaxSimDownload(8);			
		}
		else if(speed == NetShareConstants.T1_SPEED_INT) {
			settings.setMaxSimDownload(12);
		}
		else if(speed == NetShareConstants.T3_SPEED_INT) {
			settings.setMaxSimDownload(14);
		}

		else {
			settings.setMaxSimDownload(3);
		}
	}
}



