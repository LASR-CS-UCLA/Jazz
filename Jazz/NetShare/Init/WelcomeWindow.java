package Jazz.NetShare.Init;

import javax.swing.*;

/**
 * this class displays information welcoming the user to the
 * setup wizard.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class WelcomeWindow extends SetupWindow {

	//private static final String TITLE = 
	//GUIMediator.getStringResource("INIT_WELCOME_TITLE");

	//private static final LABEL =
	//GUIMediator.getStringResource("");
	/**
	 * Creates the window and its components
	 */
	WelcomeWindow(SetupManager manager) {
		super(manager, "SETUP_WELCOME_TITLE", "SETUP_WELCOME_LABEL");
	}
}
