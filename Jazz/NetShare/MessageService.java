package Jazz.NetShare;

import com.limegroup.gnutella.util.CommonUtils;
import java.awt.*;
import javax.swing.*;
import java.io.*;
import java.awt.event.*;
import java.util.Properties;

/**
 * This class handles displaying messages to the user.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class MessageService {

	/**
	 * Constant for when the user selects the yes button in a message 
	 * giving the user a yes and a no option.
	 */
	public static final int YES_OPTION = 101;

	/**
	 * Constant for when the user selects the no button in a message giving 
	 * the user a yes and a no option.
	 */
	public static final int NO_OPTION  = 102;

	/**
	 * Initializes all of the necessary messaging components.
	 */
	MessageService() {
		GUIMediator.setSplashScreenString(
	        GUIMediator.getStringResource("SPLASH_STATUS_MESSAGE_SERVICE"));
	}

	/**
	 * Display a standardly formatted error message with
	 * the specified String. 
	 *
	 * @param message the message to display to the user
	 */
	final void showError(String message) {
		JOptionPane.showMessageDialog(GUIMediator.getAppFrame(), 
									  new MultiLineLabel(message),
									  GUIMediator.getStringResource("MESSAGE_ERROR_CAPTION"),
									  JOptionPane.ERROR_MESSAGE);
	}

	/**
	 * Display a standardly formatted information message with
	 * the specified String. 
	 *
	 * @param message the message to display to the user
	 */	
	final void showMessage(String message) {
		JOptionPane.showMessageDialog(GUIMediator.getAppFrame(), 
									  new MultiLineLabel(message),
									  GUIMediator.getStringResource("MESSAGE_CAPTION"),
									  JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Display a standardly formatted confirmation message with
	 * the specified String. 
	 *
	 * @param message the message to display to the user
	 */	
	final void showConfirmMessage(String message) {
		JOptionPane.showConfirmDialog(GUIMediator.getAppFrame(), 
									  new MultiLineLabel(message),
									  GUIMediator.getStringResource("MESSAGE_CAPTION"),
									  JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * Displays a message to the user and returns 
	 * MessageService.YES_OPTION if the user selects yes and
	 * MessageService.NO_OPTION if the user selects no.
	 *
	 * @param message the message to display to the user
	 */ 
	final int showYesNoMessage(String message) {
		int option = 
		    JOptionPane.showConfirmDialog(GUIMediator.getAppFrame(), 
										  new MultiLineLabel(message), 
										  GUIMediator.getStringResource("MESSAGE_CAPTION"),
										  JOptionPane.YES_NO_OPTION);		
		if(option == JOptionPane.YES_OPTION) return MessageService.YES_OPTION;
		return MessageService.NO_OPTION;
	}

	/**
	 * Display a standardly formatted internal error message
	 * coming from the backend.
	 *
	 * @param message the message to display to the user
	 *
	 * @param t the <tt>Throwable</tt> object containing information 
	 *          about the error
	 */	
	final void showInternalError(String message, Throwable t) {
		t.printStackTrace();
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		pw.print("LimeWire version ");
		pw.println(CommonUtils.getLimeWireVersion());            
		pw.print("Java version ");
		pw.print(CommonUtils.getJavaVersion());
		pw.print(" from ");
		pw.println(prop("java.vendor"));
		pw.print(CommonUtils.getOS());
		pw.print(" v. ");
		pw.print(prop("os.version"));
		pw.print(" on ");
		pw.println(prop("os.arch"));
		Runtime runtime = Runtime.getRuntime();
		pw.println("Free/total memory: "
				   +runtime.freeMemory()+"/"+runtime.totalMemory());
		pw.println();
		
		t.printStackTrace(pw);

		pw.println();

		File propsFile = new File("limewire.props");
		Properties props = new Properties();
		try {
			FileInputStream fis = new FileInputStream(propsFile);
			props.load(fis);
			fis.close();
			// list the properties in the PrintWriter.
			props.list(pw);
		} catch(FileNotFoundException fnfe) {
		} catch(IOException ioe) {
		}
		
		pw.flush();
		
		displayError(message, sw.toString());
	}

    /** 
	 * Returns the System property with the given name, or
     * "?" if it is unknown. 
	 */
    private final String prop(String name) {
        String value = System.getProperty(name);
        if (value == null) return "?";
        else return value;
    }


	/**
	 * Displays an internal error with specialized formatting.
	 *
	 * @param header the message to display to the user regarding the error.
	 * @param error the string containing the stack trace, properties, etc. for the error
	 */
	private final void displayError(String header, String error) {
		final JDialog DIALOG = new JDialog(GUIMediator.getAppFrame(), true);
		final Dimension DIALOG_DIMENSION = new Dimension(260, 120);
		final Dimension INNER_SIZE = new Dimension(220, 100);
		DIALOG.setSize(DIALOG_DIMENSION);

        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
		mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));



        MultiLineLabel label = new MultiLineLabel(header, 400);
		JPanel labelPanel = new JPanel();
		JPanel innerLabelPanel = new JPanel();
		labelPanel.setLayout(new BoxLayout(labelPanel, BoxLayout.X_AXIS));		
		innerLabelPanel.setLayout(new BoxLayout(innerLabelPanel, BoxLayout.Y_AXIS));
		innerLabelPanel.add(label);
		innerLabelPanel.add(Box.createVerticalStrut(6));
		labelPanel.add(innerLabelPanel);
		labelPanel.add(Box.createHorizontalGlue());

        final JTextArea textArea = new JTextArea(error);
        textArea.selectAll();
        textArea.copy();
        textArea.setColumns(50);
        textArea.setEditable(false);
        JScrollPane scroller = new JScrollPane(textArea);
        scroller.setBorder(BorderFactory.createEtchedBorder());
		scroller.setPreferredSize(INNER_SIZE);


        JPanel buttonPanel = new JPanel();
        JButton copyButton = new JButton("Copy Selection");
        copyButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				textArea.copy();
			}
		});
        JButton quitButton = new JButton("Ok");
        quitButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e){
				DIALOG.dispose();
			}
		});
        buttonPanel.add(copyButton);
        buttonPanel.add(quitButton);

        mainPanel.add(labelPanel);
        mainPanel.add(scroller);
        mainPanel.add(buttonPanel);

        DIALOG.getContentPane().add(mainPanel);

		if(GUIMediator.getAppVisible())
			DIALOG.setLocationRelativeTo(GUIMediator.getAppFrame());
		
		else {

			Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
			DIALOG.setLocation((screenSize.width - DIALOG_DIMENSION.width)/2,
							   (screenSize.height - DIALOG_DIMENSION.height)/2);

		}

		DIALOG.pack();
		DIALOG.show();
    }
}
