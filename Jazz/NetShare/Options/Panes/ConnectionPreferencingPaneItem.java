package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.Options.OptionsMediator;
import Jazz.NetShare.*;
import com.limegroup.gnutella.Assert;
import com.sun.java.util.collections.Hashtable;
import java.awt.event.*;
import java.awt.*;
import javax.swing.*;
import java.io.*;

/**
 * This class defines the advanced panel in the options window that allows 
 * the user to change the limit who is able to connect with them.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class ConnectionPreferencingPaneItem extends AbstractPaneItem {

	/**
	 * Constant for the key of the locale-specific <code>String</code> for the 
	 * label of the box only for specifying freeloader status.
	 */
	private final String BOX_LABEL_KEY = 
		"OPTIONS_CONNECT_PREF_BOX_LABEL";

	/**
	 * Constant for the key of the locale-specific <code>String</code> for the 
	 * label for the freeloader slider
	 */
	private final String SLIDER_LABEL_KEY = 
		"OPTIONS_CONNECT_PREF_SLIDER_LABEL";

	/**
	 * Constant for the key of the locale-specific <code>String</code> for the 
	 * label for the low end of the slider.
	 */
	private final String SLIDER_MIN_LABEL_KEY = 
		"OPTIONS_CONNECT_PREF_SLIDER_MIN_LABEL";

	/**
	 * Constant for the key of the locale-specific <code>String</code> for the 
	 * label for the high end of the slider.
	 */
	private final String SLIDER_MAX_LABEL_KEY = 
		"OPTIONS_CONNECT_PREF_SLIDER_MAX_LABEL";


	/**
	 * Handle to the <tt>WholeNumberField</tt> that displays the minimum
	 * number of files you must be sharing to not be considered a freeloader
	 */
	private final WholeNumberField FILES_FIELD = 
		new SizedWholeNumberField(SETTINGS.getFreeloaderFiles(), 3);

	/**
	 * Handle to the <tt>JSlider</tt> instance that allows the user to
	 * specify the frequency of applying the rule.
	 */
	private JSlider _slider;


	/**
	 * The constructor constructs all of the elements of this 
	 * <tt>AbstractPaneItem</tt>.  This includes the row of buttons that
	 * allow the user to select the save directory.
	 *
	 * @param key the key for this <tt>AbstractPaneItem</tt> that the
	 *            superclass uses to generate strings
	 */
	public ConnectionPreferencingPaneItem(final String key) {
		super(key);
		final int MIN_VALUE = 10;
		final int MAX_VALUE = 100;
        int initialValue=Math.max(MIN_VALUE, SETTINGS.getFreeloaderAllowed());
		_slider = new JSlider(MIN_VALUE, MAX_VALUE, initialValue);

		Hashtable labels=new Hashtable();
		String labelMinStr = MEDIATOR.getString(SLIDER_MIN_LABEL_KEY);
		String labelMaxStr = MEDIATOR.getString(SLIDER_MAX_LABEL_KEY);
		JLabel minLabel = new JLabel(labelMinStr);
		JLabel maxLabel = new JLabel(labelMaxStr);
		labels.put(new Integer(MIN_VALUE), minLabel);
		labels.put(new Integer(MAX_VALUE), maxLabel);

		_slider.setLabelTable(labels);
		_slider.setPaintLabels(true);

		LabeledComponent comp0 = 
		    new LabeledComponent(BOX_LABEL_KEY, FILES_FIELD);

		LabeledComponent comp1 = 
		    new LabeledComponent(SLIDER_LABEL_KEY, _slider);
		
		add(comp0.getComponent());
		add(getVerticalSeparator());
		add(comp1.getComponent());
	}

	/**
	 * Defines the abstract method in <tt>AbstractPaneItem</tt>.<p>
	 *
	 * Sets the options for the fields in this <tt>PaneItem</tt> when the 
	 * window is shown.
	 */
	public void initOptions() {
        FILES_FIELD.setValue(SETTINGS.getFreeloaderFiles());
        _slider.setValue(SETTINGS.getFreeloaderAllowed());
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
        try {
            SETTINGS.setFreeloaderFiles(FILES_FIELD.getValue());
            SETTINGS.setFreeloaderAllowed(_slider.getValue());
        } catch (IllegalArgumentException e) {
        }
	}
}
