package Jazz.NetShare;

import com.limegroup.gnutella.Assert;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import com.sun.java.util.collections.*;

/**
 * Control panel to set connection preferencing, such as treatment of
 * freeloaders.
 */
public class PreferencingPanel extends TitledPaddedPanel {
    private SettingsManager settings=SettingsManager.instance();

    /** FREELOADER_FILES */
    private WholeNumberField files;
    /** FREELOADER_ALLOWED */
    private JSlider allowed;
    
    public PreferencingPanel() {
        super("Connection Preferencing");

        //Define freeloaders.
        JLabel defLabelA=new JLabel("Clients sharing fewer than ");
        files=new WholeNumberField(settings.getFreeloaderFiles(), 3); {
            Dimension d = new Dimension(8,20);
            files.setMinimumSize(d);
            files.setPreferredSize(d);
            files.setMaximumSize(d);
        }
        JLabel defLabelB=new JLabel(" files are freeloaders");
        JPanel defPanel=new JPanel();
        defPanel.setLayout(new BoxLayout(defPanel, BoxLayout.X_AXIS));
        defPanel.add(defLabelA);
        defPanel.add(files);
        defPanel.add(defLabelB);
        defPanel.add(Box.createHorizontalGlue());

        //Define how often freeloaders are used.
        final int MIN_VALUE=10;
        int initialValue=Math.max(MIN_VALUE,
                                  settings.getFreeloaderAllowed());
        allowed=new JSlider(MIN_VALUE, 100, initialValue); {
            Hashtable labels=new Hashtable();
            labels=new Hashtable();
            labels.put(new Integer(MIN_VALUE), new JLabel("Rarely"));
            labels.put(new Integer(100), new JLabel("Always"));
            allowed.setLabelTable(labels);
            allowed.setPaintLabels(true);
        }
        JLabel sliderLabel=new JLabel("Allow Freeloaders:  ");        
        JPanel sliderPanel=new JPanel();
        sliderPanel.setLayout(new BoxLayout(sliderPanel, BoxLayout.X_AXIS));
        sliderPanel.add(sliderLabel);
        sliderPanel.add(allowed);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(defPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(sliderPanel);
    }

    /**
     * @modifies settings manager
     * @effects writes this' settings to the settings manager
     *  This will never throw an exception since only valid inputs are allowed.
     */
    public void commit() {
        Assert.that(settings!=null);
        Assert.that(files!=null);
        Assert.that(allowed!=null);
        try {
            settings.setFreeloaderFiles(files.getValue());
            settings.setFreeloaderAllowed(allowed.getValue());
        } catch (IllegalArgumentException e) {
            Assert.that(false);
        }
    }

    /**
     * @modifies this
     * @effects restores the settings in this to the values listed in the
     *  settings manager.
     */
    public void reset() {
        Assert.that(settings!=null);
        Assert.that(files!=null);
        Assert.that(allowed!=null);
        files.setValue(settings.getFreeloaderFiles());
        allowed.setValue(settings.getFreeloaderAllowed());
    }
}
