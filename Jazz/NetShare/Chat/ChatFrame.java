package Jazz.UserInterface.Chat;

import Jazz.UserInterface.*;
import com.limegroup.gnutella.chat.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * the gui front end for the chat class.  it is a subclass of 
 * JFrame, and displays both user's messages, as well as allowing
 * message input for one user.
 */

//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|

public class ChatFrame extends JFrame {

	/**
	 * Constant for the locale-specific resource key for the label of the 
	 * chat block sender button.
	 */
	private final String BLOCK_BUTTON_LABEL = "CHAT_BLOCK_BUTTON_LABEL";

	/**
	 * Constant for the locale-specific resource key for the label of the 
	 * chat send button.
	 */
	private final String SEND_BUTTON_LABEL = "CHAT_SEND_BUTTON_LABEL";


	/**
	 * Constant for the locale-specific resource key for the label of the 
	 * chat stop button.
	 */
	private final String STOP_BUTTON_LABEL = "CHAT_STOP_BUTTON_LABEL";

	/**
	 * Constant for the locale-specific resource key for the toolTip of the 
	 * chat block sender button.
	 */
	private final String BLOCK_BUTTON_TIP = "CHAT_BLOCK_BUTTON_TIP";

	/**
	 * Constant for the locale-specific resource key for the toolTip of the 
	 * chat send button.
	 */
	private final String SEND_BUTTON_TIP = "CHAT_SEND_BUTTON_TIP";

	/**
	 * Constant for the locale-specific resource key for the toolTip of the 
	 * chat stop button.
	 */
	private final String STOP_BUTTON_TIP = "CHAT_STOP_BUTTON_TIP";

	private final String WITH_LABEL = "CHAT_WITH_LABEL";

	private final String UNAVAILABLE_LABEL = "CHAT_HOST_UNAVAILABLE";

	private final String YOU_LABEL = "CHAT_YOU";

	private final int WINDOW_WIDTH  = 500;
	private final int WINDOW_HEIGHT = 300;
	
	private boolean _connected = true;
	
	JTextArea _area;    /* where the conversation is displayed */
	JTextField _field;  /* where the user enters the message to send */
	JTextField _connectField;
	Chatter _chat;      /* the interface to the backend */		

	public ChatFrame(Chatter chat) {
		super();
		setTitle(GUIMediator.getStringResource(WITH_LABEL) + " " 
				 + chat.getHost());
		setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
		_chat = chat;
    

		Frame parentFrame = GUIMediator.getAppFrame();

		int mwidth = parentFrame.getSize().width / 2;
		int mheight = parentFrame.getSize().height / 2;
		
		int fwidth = getSize().width / 2;
		int fheight = getSize().height / 2;

		int xlocation = mwidth - fwidth;
		int ylocation = mheight - fheight;

		int xstart = parentFrame.getLocation().x;
		int ystart = parentFrame.getLocation().y;

		setLocation(xstart+xlocation, ystart+ylocation);

		ActionListener endListener = new EndListener();
		ActionListener sendListener = new SendListener();
		BlockListener blockListener = new BlockListener();

		String[] buttonLabels = {
			SEND_BUTTON_LABEL,
			STOP_BUTTON_LABEL,
			BLOCK_BUTTON_LABEL
		};

		String[] buttonTips = {
			SEND_BUTTON_TIP,
			STOP_BUTTON_TIP,
			BLOCK_BUTTON_TIP
		};

		ActionListener[] buttonListeners = {
			sendListener, endListener, blockListener
		};

		ButtonRow buttons = new ButtonRow(buttonLabels,
										  buttonTips,
										  buttonListeners,
										  ButtonRow.X_AXIS,
										  ButtonRow.NO_GLUE);

		TextPanel tp = new TextPanel();
		BoxPanel mainPanel = new BoxPanel(BoxLayout.Y_AXIS);
		PaddedPanel myPanel = new PaddedPanel();
		myPanel.setPreferredSize(new Dimension(1000,1000));		
		myPanel.add(tp);

		mainPanel.add(myPanel);
        mainPanel.add(Box.createVerticalStrut(10));
		mainPanel.add(buttons);
		getContentPane().add(mainPanel);
		
		addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
				_chat.stop();
            }
        });

		ImageIcon plugIcon = GUIMediator.getImageResource(GUIConstants.PLUG_ICON);
		setIconImage(plugIcon.getImage());
	}

	/** displays an incoming message from a specific host */
	public void addResponse(String str) {
		String host = _chat.getHost();
		_area.setText(_area.getText() + host + ": " + str + "\n");
	}
	
	/** sets the interface to the back end */
	public void setChat(Chatter chat) {
		_chat = chat;
	}

	public void chatUnavailable() {
		_area.setForeground(Color.red);
		_area.setText(_area.getText() + 
					  GUIMediator.getStringResource(UNAVAILABLE_LABEL)
					  + "\n");
		_connected = false;
	}
	
	/** display an error message in red in the chat gui */
	public void displayErrorMessage(String str) {
		_area.setForeground(Color.red);
		_area.setText(str);
	}
	

	/*****************************************************************
	 *                     PRIVATE METHODS
	 *
	 *****************************************************************/

	/** displays your message on the screen, and sends it to
		your chat partner. */
	private void send() {
		if (!_connected)
			return;
		String str = _field.getText();
		_field.setText("");
		_area.setText(_area.getText() + 
					  GUIMediator.getStringResource(YOU_LABEL) +
					  ": "  + str + "\n");
		try {
			_chat.send(str);
		} catch (Exception eeee) {
		}
	} 

	/*****************************************************************
	 *                     PRIVATE CLASSES
	 *
	 *****************************************************************/

	private class TextPanel extends JPanel {
		public TextPanel() {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			BoxPanel fieldPanel = new BoxPanel(BoxLayout.X_AXIS);
			_area = new JTextArea();
			_area.setLineWrap(true);
			_field = new JTextField();
			JScrollPane areaScrollPane = new JScrollPane(_area);

			_area.setEditable(false);

		    _field.addKeyListener(new ReturnKeyListener() );

			fieldPanel.add(Box.createHorizontalStrut(GUIConstants.SEPARATOR));
			fieldPanel.add(_field);
			fieldPanel.add(Box.createHorizontalStrut(GUIConstants.SEPARATOR));
			fieldPanel.setPreferredSize(new Dimension(1000,20));
			fieldPanel.setMaximumSize(new Dimension(1000, 20));
			add(areaScrollPane);
			add(Box.createVerticalStrut(GUIConstants.SEPARATOR));
			add(fieldPanel);
		}
	}
	
	
	/*****************************************************************
	 *                        LISTENERS
	 *
	 *****************************************************************/
	
	/** end the chat session with the current host */
	private class EndListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			_chat.stop();
			ChatUIManager.instance().removeChat(_chat);
		}
	}
		
	/** send a message to the specified host */
	private class SendListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			send();
		}
	}
	
	/** connect to the specified host */
	private class BlockListener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			String host = _chat.getHost();
			_chat.blockHost(host);
			_chat.stop();
		}
	}

	/** send a message to the specified host */
	private class ReturnKeyListener implements KeyListener {
		public void keyTyped(KeyEvent k) {
			if (k.getKeyChar() != KeyEvent.VK_ENTER) 
				return;
			send();

		}
		public void keyPressed(KeyEvent k) {}
		public void keyReleased(KeyEvent k) {}

	}

}



