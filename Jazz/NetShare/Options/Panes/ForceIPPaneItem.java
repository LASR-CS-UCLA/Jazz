package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.*;
import java.awt.event.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;

/**
 * This class defines the panel in the options window that allows the user
 * to force their ip address to the specified value.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class ForceIPPaneItem extends AbstractPaneItem {
	/**
	 * Constant for the key of the locale-specific <tt>String</tt> 
	 * for the label on the checkbox.
	 */
	private final String CHECK_BOX_LABEL_KEY = 
		"OPTIONS_FORCE_IP_CHECK_BOX_LABEL";

	/**
	 * Constant for the key of the locale-specific <tt>String</tt> 
	 * for the label on the ip text field.
	 */
	private final String IP_LABEL_KEY = 
		"OPTIONS_FORCE_IP_IP_LABEL";

	/**
	 * Constant for the key of the locale-specific <tt>String</tt> 
	 * for the label on the port text field.
	 */
	private final String PORT_LABEL_KEY = 
		"OPTIONS_FORCE_IP_PORT_LABEL";


	/**
	 * Constant handle to the check box that enables or disables this 
	 * feature.
	 */
	private final JCheckBox CHECK_BOX = new JCheckBox();

	/**
	 * Constant <tt>JTextField</tt> instance that holds the ip
	 * address to force to.
	 */
	private final JTextField IP_FIELD = 
		new SizedTextField(12, new Dimension(40,20));

	/**
	 * Constant <tt>WholeNumberField</tt> instance that holds the port 
	 * to force to.
	 */
	private final WholeNumberField PORT_FIELD = new SizedWholeNumberField();

	/**
	 * The stored value to allow rolling back changes.
	 */
	private String _ip;

	/**
	 * The stored value to allow rolling back changes.
	 */
	private int _forcedPort;

	/**
	 * The stored value to allow rolling back changes.
	 */
	private boolean _forceLocalIP;

	/**
	 * The constructor constructs all of the elements of this 
	 * <tt>AbstractPaneItem</tt>.
	 *
	 * @param key the key for this <tt>AbstractPaneItem</tt> that the
	 *            superclass uses to generate locale-specific keys
	 */
	public ForceIPPaneItem(final String key) {
		super(key);

		CHECK_BOX.addItemListener(new LocalIPBoxListener());

		// set the minimum size of the text field to control
		// it more precisely
		IP_FIELD.setMinimumSize(new Dimension(40,20));

		// create the check box panel with a glue forcing it to the left
		LabeledComponent comp0 = new LabeledComponent(CHECK_BOX_LABEL_KEY, 
													  CHECK_BOX, 
													  LabeledComponent.RIGHT_GLUE);
		
		LabeledComponent comp1 = new LabeledComponent(IP_LABEL_KEY, 
													  IP_FIELD);

		LabeledComponent comp2 = new LabeledComponent(PORT_LABEL_KEY, 
													  PORT_FIELD);

		BoxPanel bp0 = new BoxPanel(BoxPanel.X_AXIS);
		bp0.add(comp0.getComponent());
		bp0.add(Box.createHorizontalGlue());

		BoxPanel bp1 = new BoxPanel(BoxPanel.X_AXIS);
		bp1.add(comp1.getComponent());
		bp1.add(getHorizontalSeparator());
		bp1.add(comp2.getComponent());

		add(comp0.getComponent());
		add(getVerticalSeparator());
		add(bp1);
	}

    /** 
	 * Listener class that responds to the checking and the 
	 * unchecking of the check box specifying whether or not to 
	 * use a local ip configuration.  It makes the other fields 
	 * editable or not editable depending on the state of the
	 * check box.
	 */
    private class LocalIPBoxListener implements ItemListener {
        public void itemStateChanged(ItemEvent e) {
			IP_FIELD.setEditable(CHECK_BOX.isSelected());
			PORT_FIELD.setEditable(CHECK_BOX.isSelected());
        }
    }

	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Sets the options for the fields in this <tt>PaneItem</tt> when the 
	 * window is shown.
	 */
	public void initOptions() {
        _ip           = SETTINGS.getForcedIPAddressString();
        _forcedPort   = SETTINGS.getForcedPort();
        _forceLocalIP = SETTINGS.getForceIPAddress();

		PORT_FIELD.setValue(_forcedPort);
		CHECK_BOX.setSelected(_forceLocalIP);
		IP_FIELD.setText(_ip);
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
		handleForcedIP();
	}

    /** 
	 * Helper method that attempts to apply the changes
	 * to the force ip address options.
	 */
    private void handleForcedIP() throws IOException {
        final boolean forceLocalIP = CHECK_BOX.isSelected();
        final int forcedPort       = PORT_FIELD.getValue();
        final String ip            = IP_FIELD.getText();

        // this stays on the original thread because
        // it is a quick check.
        if(forcedPort != _forcedPort) {
            try {
                SETTINGS.setForcedPort(forcedPort);
                _forcedPort = forcedPort;
            }
            catch(IllegalArgumentException iae) {
                GUIMediator.showError("ERROR_FORCE_IP_PORT_RANGE");
                PORT_FIELD.setValue(_forcedPort);
				throw new IOException();
            }
        }

        // if either the forced ip address is changed or
        // the force ip check box value is changed,
        // kick off our little helper thread.
        if(!ip.equals(_ip) || (forceLocalIP != _forceLocalIP)) {
            Thread commitIPChangesThread = new Thread
			(new CommitIPChangesThread(ip, forceLocalIP));
            commitIPChangesThread.start();
        }
    }

    /** 
	 * Helper thread that checks if the entered ip address is valid and 
	 * only turns the force ip address boolean to true if the address 
	 * entered is a valid one.  this is a bit outside the expected behavior 
	 * from a user interface point of view, but using a valid address is 
	 * the most important thing in this case.
	 */
    private class CommitIPChangesThread implements Runnable {

        private String _ip;
        private boolean _forceLocalIP;

        /**
		 * Passes in the temporary variables to the constructor so that 
		 * the run method can use them.
		 *
		 * @param ip the ip address to force
		 * @param forceLocalIP <tt>boolean</tt> specifying whether or not 
		 *                     the ip should be forced
		 */
		public CommitIPChangesThread(String ip, boolean forceLocalIP) {
            _ip = ip.trim();
            _forceLocalIP = forceLocalIP;
        }

        /** 
		 * Validates the ip address entered. it uses a separate thread 
		 * because the call to the InetAddress class could take awhile.
		 */
        public void run() {
            if(!_ip.equals("")){
                try {
                    SETTINGS.setForcedIPAddressString(_ip);
                    ForceIPPaneItem.this._ip = _ip;

                    // set the boolean only here once we know
                    // that the address is valid, changing it
                    // last to avoid any conflicts with ping
                    // replies and query replies returning
                    // invalid addresses.
                    SETTINGS.setForceIPAddress(_forceLocalIP);
                    ForceIPPaneItem.this._forceLocalIP = _forceLocalIP;
                }
                // turn ip forcing off if the host is not
                // valid
                catch(IllegalArgumentException e) {
                    SETTINGS.setForceIPAddress(false);
                    ForceIPPaneItem.this._forceLocalIP = false;
                    ForceIPPaneItem.this.CHECK_BOX.setSelected(false);
                }
            }
            // when it is the empty string, we do not want
            // to force the ip.  reset the values.
            else {
                SETTINGS.setForceIPAddress(false);
                ForceIPPaneItem.this._forceLocalIP = false;
                ForceIPPaneItem.this.CHECK_BOX.setSelected(false);
            }
        }
    }
}
