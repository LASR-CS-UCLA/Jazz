package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;

/**
 * This class defines the panel in the options window that allows the user
 * to change the listening port.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class PortPaneItem extends AbstractPaneItem {

	/**
	 * Constant for the key of the locale-specific <code>String</code> for the 
	 * label on the component that allows to user to change the setting for
	 * this <tt>PaneItem</tt>.
	 */
	private final String OPTION_LABEL = "OPTIONS_PORT_BOX_LABEL";


	/**
	 * Handle to the <tt>WholeNumberField</tt> where the user selects the
	 * time to live for outgoing searches.
	 */
	private WholeNumberField _portField;

	/**
	 * The stored value to allow rolling back changes.
	 */
	private int _port;

	/**
	 * The constructor constructs all of the elements of this 
	 * <tt>AbstractPaneItem</tt>.
	 *
	 * @param key the key for this <tt>AbstractPaneItem</tt> that the
	 *            superclass uses to generate locale-specific keys
	 */
	public PortPaneItem(final String key) {
		super(key);
		_portField = new SizedWholeNumberField();
		LabeledComponent comp = new LabeledComponent(OPTION_LABEL, 
													 _portField,
													 LabeledComponent.LEFT_GLUE);

		add(comp.getComponent());
	}

	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Sets the options for the fields in this <tt>PaneItem</tt> when the 
	 * window is shown.
	 */
	public void initOptions() {
		_port = SETTINGS.getPort();
		_portField.setValue(_port);
	}

	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Applies the options currently set in this window, displaying an
	 * error message to the user if a setting could not be applied.
	 *
	 * @throws IOException if the options could not be applied for some reason
	 */
	public void applyOptions() throws IOException {	
		int port = _portField.getValue();
		if(port != _port) {
			try {
				SETTINGS.setPort(port);				
				try {
					GUIMediator.instance().getRouter().setListeningPort(port);
					_port = port;
				}
				catch(IOException ioe) {
					GUIMediator.showError("ERROR_PORT_UNAVAILABLE");
					SETTINGS.setPort(_port);
					_portField.setValue(_port);
					throw new IOException();
				}
			}
			catch(IllegalArgumentException iae) {
				GUIMediator.showError("ERROR_PORT_RANGE");
				_portField.setValue(_port);
				throw new IOException();
			}
		}
	}
}


