package Jazz.NetShare.Init;

import Jazz.NetShare.*;
import com.limegroup.gnutella.util.CommonUtils;
import com.limegroup.gnutella.SettingsManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Stack;

/**
 * This class displays a setup window for allowing the user to choose
 * the directory for saving their files.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|

class SaveWindow extends SetupWindow {

	/**
	 * Constant handle to the <tt>LabeledTextField</tt> instance for the 
	 * save directory.
	 */
	private final LabeledTextField SAVE_FIELD = 
		new LabeledTextField(
		    GUIMediator.getStringResource("INIT_SAVE_DIRECTORY_FIELD_LABEL"), 
			20);   
	
	/**
	 * Variable for the default save directory to use.
	 */    
	private String _defaultSaveDir;

	/**
	 * Creates the window and its components
	 */
	SaveWindow(SetupManager manager) {
		super(manager, "SETUP_SAVE_TITLE", "SETUP_SAVE_LABEL");
		File saveDir = SettingsManager.instance().getSaveDefault();
		try {
		    _defaultSaveDir = saveDir.getCanonicalPath();
		} catch(IOException e) {
		    _defaultSaveDir = saveDir.getAbsolutePath();
		}

		JPanel mainPanel = new BoxPanel(BoxLayout.Y_AXIS);

		String[] labels = {
			"INIT_SAVE_BROWSE_BUTTON_LABEL",
			"INIT_SAVE_DEFAULT_BUTTON_LABEL"
		};
		String[] toolTips = {
			"INIT_SAVE_BROWSE_BUTTON_TIP",
			"INIT_SAVE_DEFAULT_BUTTON_TIP"
		};
		
		ActionListener[] listeners = {
			new SaveListener(), 
			new DefaultListener()
		};
		ButtonRow buttons = 
		    new ButtonRow(labels, toolTips, listeners, 
						  ButtonRow.X_AXIS, ButtonRow.LEFT_GLUE);

		SAVE_FIELD.setText(_defaultSaveDir);
		mainPanel.add(SAVE_FIELD);
		mainPanel.add(buttons);
		super.addSetupComponent(mainPanel);
	}
	
	/**
	 * Overrides applySettings method in SetupWindow.
	 *
	 * This method applies any settings associated with this setup window.
	 */
	public void applySettings() throws ApplySettingsException {
		try {
			String saveDirString = SAVE_FIELD.getText();
			File saveDir = new File(saveDirString);
			File[] sharedDirs = {saveDir};
			SettingsManager.instance().setSaveDirectory(saveDir);
			SettingsManager.instance().setDirectories(sharedDirs);
		} catch(IOException ioe) {
			String msgKey = "MESSAGE_INVALID_SAVE_DIRECTORY";
			throw new ApplySettingsException(msgKey);
		}
	}

	private class DefaultListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            SAVE_FIELD.setText(_defaultSaveDir);
        }
    }
	
	private class SaveListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
			File saveDir = null;
			if(!CommonUtils.isMacOSX()) {
				JFileChooser fileChooser = GUIMediator.getDirectoryChooser();
				int result = fileChooser.showOpenDialog(SaveWindow.this);
				if(result != JFileChooser.APPROVE_OPTION) return;
				saveDir = fileChooser.getSelectedFile();

			} else {
				FileDialog fileDialog = GUIMediator.getOSXDirectoryChooser();
				fileDialog.setVisible(true);
				String dirStr = fileDialog.getDirectory();
				String fileStr = fileDialog.getFile();
				if((dirStr==null) || (fileStr==null)) return;
				saveDir = new File(dirStr, fileStr);
				if(!saveDir.isDirectory()) return;
			}

			SAVE_FIELD.setText(saveDir.getAbsolutePath());

        }
    }
}




