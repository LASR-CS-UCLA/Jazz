package Jazz.NetShare.Options;

import com.limegroup.gnutella.SettingsManager;
import Jazz.NetShare.GUIMediator;

import javax.swing.*;
import java.awt.*;
import java.io.*;

/**
 * This class acts as a mediator for the different components of the options
 * window.  This class maintains references to the 
 * <tt>OptionsTreeManager</tt> and <tt>OptionsPaneManager</tt>, the two
 * primary classes that it delegates to.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class OptionsMediator {

	/**
	 * Constant for the key for the root node in the tree.
	 */
	public final static String ROOT_NODE_KEY = "OPTIONS_ROOT_NODE";

	/**
	 * Singleton constant for easy access to the options mediator.
	 */
	private final static OptionsMediator INSTANCE =
		new OptionsMediator();
	
	/**
	 * Constant for the class that manages the tree that controls which 
	 * option window is currently selected.  It is fine to construct these 
	 * her since they do not reference this class.
	 */
	private final static OptionsTreeManager TREE_MANAGER =
		new OptionsTreeManager();

	/**
	 * Constant for the class that manages the current options pane 
	 * displayed to the user.  It is fine to construct these here since 
	 * they do not reference this class.
	 */
	private final static OptionsPaneManager PANE_MANAGER =
		new OptionsPaneManager();

	/**
	 * Constant for the class that handles constructing all of the 
	 * elements of the options windows.
	 */
	private final static OptionsConstructor CONSTRUCTOR = 
		new OptionsConstructor(TREE_MANAGER, PANE_MANAGER);

	/**
	 * Boolean value for whether or not the save directory has changed since
	 * the last time settings were applied.
	 */
	private boolean _saveDirectoryChanged = false;


	/** 
	 * Singleton accessor for this class. 
	 *
	 * @return the <tt>OptionsMediator</tt> instance
	 */
	public static synchronized OptionsMediator instance() {
		return INSTANCE;
	}

	/** 
	 * Private constructor to ensure that this class cannot be constructed 
	 * from another class.  The constructor does very little to alleviate
	 * construction conflicts with classes that may use the mediator.
	 */
	private OptionsMediator() {
		GUIMediator.setSplashScreenString(
		    GUIMediator.getStringResource("SPLASH_STATUS_OPTIONS_WINDOW"));
	}

	/**
	 * Makes the options window either visible or not visible depending 
	 * on the boolean argument.
	 *
	 * @param visible <tt>boolean</tt> value specifying whether the 
	 *                options window should be made visible or not 
	 *                visible
	 */
	public final void setOptionsVisible(boolean visible) {
		_saveDirectoryChanged = false;
		PANE_MANAGER.initOptions();
		CONSTRUCTOR.setOptionsVisible(visible);
	}

	/**
	 * Returns a locale-specific <tt>String</tt> from the 
	 * <tt>GUIMediator</tt> class.
	 *
	 * @param key the key of the desired locale-specific <tt>String</tt>
	 *
	 * @return the locale-specific <tt>String</tt> corresponding to the 
	 *         <tt>key</tt> argument.
	 */
	public final String getString(final String key) {
		return GUIMediator.getStringResource(key);
	}

	/**
	 * Returns the specified image.
	 *
	 * @param imageName the name of the icon to return
	 * @return the <tt>ImageIcon</tt> object specified in the param string
	 */
	public final ImageIcon getImage(final String imageName) {
		return GUIMediator.getImageResource(imageName);
	}

	/**
	 * Handles the selection of a new panel as the currently visible panel.
	 *
	 * @param key the unique identifying key of the panel to show
	 */
	public final void handleSelection(final String key) {
		PANE_MANAGER.show(key);
	}

	/**
	 * Applies the current settings in the options windows, storing them
	 * to disk.  This method delegates to the <tt>OptionsPaneManager</tt>.
	 *
	 * @throws IOException if the options could not be fully applied
	 */
	public final void applyOptions() throws IOException {
		PANE_MANAGER.applyOptions();
		SettingsManager.instance().writeProperties();
	}

	/**
	 * Shows the <tt>JFileChooser</tt> instance for allowing the user to select
	 * a directory.
	 *
	 * @return the return code for the user's selection, which is the return 
	 *         code returned from the <tt>JFileChooser</tt> instance
	 */
	//public int showDirectoryChooser() {
		//return CONSTRUCTOR.showDirectoryChooser();
	//}

	/**
	 * Returns the <tt>File</tt> instance denoting the abstract pathname of the
	 * currently selected directory in the <tt>JFileChooser</tt>.
	 *
	 * @return the <tt>File</tt> instance denoting the abstract pathname of the
	 *         currently selected directory in the <tt>JFileChooser</tt>
	 */
	//public File getDirectoryChooserSelectedFile() {
		//return CONSTRUCTOR.getDirectoryChooserSelectedFile();
	//}

	/**
	 * Returns whether or not the save directory has changed since the last
	 * time settings were stored.
	 *
	 * @return <tt>true</tt> if the save directory has changed since the last
	 *  time the settings were applied, <tt>false</tt> otherwise
	 */
	public boolean getSaveDirectoryChanged() {
		return _saveDirectoryChanged;
	}

	/**
	 * Sets whether or not the save directory has changed since the last time that 
	 * the settings were applied.
	 *
	 * @param directoryChanged specifies whether or not the save directory has
	 *  changed since the last time settings were applied
	 */
	public void setSaveDirectoryChanged(boolean directoryChanged) {
		_saveDirectoryChanged = directoryChanged;
	}
	
	/** 
	 * Returns a <tt>JFileChooser</tt> directory chooser instance.
	 *
	 * @return a <tt>JFileChooser</tt> directory chooser instance
	 */
	public JFileChooser getDirectoryChooser() {
	    return GUIMediator.getDirectoryChooser();
	}
	
	/**
	 * Return the <tt>FileDialog</tt> instance that is a specialized file 
	 * chooser that meets the OS X look and feel for directory choosers.
	 *
	 * @param a <tt>FileDialog</tt> specialized as a directory chooser for
	 *  OS X
	 */
	public FileDialog getOSXDirectoryChooser() {
	    return GUIMediator.getOSXDirectoryChooser();
	}
	
	/**
	 * Returns the main <tt>Component</tt> instance for the options window,
	 * allowing other components to position themselves accordingly.
	 *
	 * @return the main options <tt>Component</tt> window
	 */
	public Component getMainOptionsComponent() {
	    return CONSTRUCTOR.getMainOptionsComponent();
	}

//  	public static void main(String args[]) {
//  		OptionsMediator mediator = OptionsMediator.instance();
//  		mediator.setOptionsVisible(true);
//  	}
}


