package Jazz.NetShare.Init;

import Jazz.NetShare.*;
import java.awt.event.*;
import javax.swing.JButton;

/**
 * This class displays a button in the setup window for 
 * completing the setup. It also handles responding to
 * mouse clicks and forwarding the appropriate message.
 */
final class FinishButton extends JButton implements ActionListener {

	/**
	 * Reference to the manager to forward events to.
	 */
	private SetupManager _setupManager;

	/**
	 * The constructor set the reference to the setup mediator
	 * class and adds the action listener.
	 *
	 * @param setupManager the setup mediator class
	 */	
	FinishButton(SetupManager setupManager) {
		super(GUIMediator.getStringResource("GENERAL_FINISH_BUTTON_LABEL"));
		addActionListener(this);
		_setupManager = setupManager;
	}
	
	/**
	 * Implements the <tt>ActionListener</tt> interface.
	 *
	 * Notifies the setup manager that it should take 
	 * the appropriate action.
	 */
	public void actionPerformed(ActionEvent e) {
		_setupManager.finishSetup();
	}
	
}
