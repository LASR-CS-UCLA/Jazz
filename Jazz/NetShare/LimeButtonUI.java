 
package Jazz.NetShare;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.plaf.*;
import java.net.URL;
import javax.swing.plaf.metal.*;

/**
 * Handles the visual representation of <tt>JButton</tt> instances for the
 * application.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public class LimeButtonUI extends BasicButtonUI {

    private static final LimeButtonUI limeButtonUI = new LimeButtonUI();

	private static ImageIcon _default0;
	private static ImageIcon _default1;
	private static ImageIcon _default2;
	private static ImageIcon _default3;
	
	private static ImageIcon _pressed0;
	private static ImageIcon _pressed1;
	private static ImageIcon _pressed2;
	private static ImageIcon _pressed3;

	// initialize all of the icons for the various button sizes
	static {
          _default0 = getImageResource("button1.gif");
          _default1 = getImageResource("button2.gif");
          _default2 = getImageResource("button3.gif");
          _default3 = getImageResource("button4.gif");

          _pressed0 = getImageResource("button1_press.gif");
          _pressed1 = getImageResource("button2_press.gif");
          _pressed2 = getImageResource("button3_press.gif");
          _pressed3 = getImageResource("button4_press.gif");
  	}

	/**
	 * Creates the <tt>ComponentUI</tt> instance for this class.
	 *
	 * @param c the component to create the ui for
	 * @return the specialized <tt>ComponentUI</tt> instance for
	 *         handling the ui for this typr of component
	 */
    public static ComponentUI createUI(JComponent c) {
        return limeButtonUI;
    }

	/**
	 * Installs the user interface elements for all future
	 * paint calls on this button.
	 *
	 * @param c the <tt>JComponent</tt> to install ui elements for,
	 *          in this case a button
	 */
  	public void installUI(JComponent c) {
		super.installUI(c);
		AbstractButton b = (AbstractButton)c;
		if(b instanceof JButton  && 
		   !(b instanceof MetalComboBoxButton) &&
		   !(b instanceof BasicArrowButton) &&
		   !(b instanceof MetalScrollButton) &&
		   (b.getIcon() == null)) {
			b.setBorderPainted(false);
			b.setContentAreaFilled(false);
			b.setHorizontalTextPosition(SwingConstants.CENTER);
			b.setFocusPainted(false);
			setIcons(b);
		}
  	}


	/**
	 * Sets the standard icon as well as the pressed icon for the
	 * <tt>button</tt> argument.
	 *
	 * @param button the button to use for setting the icons
	 */
	private void setIcons(AbstractButton button) {
		FontMetrics fm = button.getFontMetrics(button.getFont());
		int stringWidth = fm.stringWidth(button.getText());
		Icon buttonIcon;
		Icon pressedButtonIcon;
		if(stringWidth < 30) {
			buttonIcon = _default0;
			pressedButtonIcon = _pressed0;
		}
		else if(stringWidth < 53) {
			buttonIcon = _default1;
			pressedButtonIcon = _pressed1;
		}
		else if(stringWidth < 72) {
			buttonIcon = _default2;
			pressedButtonIcon = _pressed2;
		}
		else {
			buttonIcon = _default3;
			pressedButtonIcon = _pressed3;
		}
		button.setIcon(buttonIcon);
        button.setDisabledIcon(buttonIcon);
		button.setPressedIcon(pressedButtonIcon);
        button.setDisabledSelectedIcon(pressedButtonIcon);
		button.setPreferredSize(new Dimension(buttonIcon.getIconWidth(),
											  buttonIcon.getIconHeight()));	
	}

	/**
	 * Accesses the button icons.
	 * 
	 * @return the Icon object specified in the param string
	 * @param imageName the name of the icon to return
	 */
  	private static ImageIcon getImageResource(String imageName) {	  
  		ClassLoader cl = LimeButtonUI.class.getClassLoader();

  		String IMAGES_PREFIX = "images/";
		
		
		URL imageURL = null;
		if(cl ==  null) {
			imageURL = ClassLoader.getSystemResource(IMAGES_PREFIX + 
													 imageName);
			return new ImageIcon(imageURL);
		}		
		
		imageURL = cl.getResource(IMAGES_PREFIX + imageName);
		if(imageURL == null) {
			imageURL = ClassLoader.getSystemResource(IMAGES_PREFIX + 
													 imageName);
		}
		return new ImageIcon(imageURL);
  	}
}

   

