package Jazz.NetShare;

import com.limegroup.gnutella.util.CommonUtils;
import javax.swing.*;
import javax.swing.plaf.metal.*;
import javax.swing.plaf.*;
import java.awt.Color;
import java.awt.Font;
import java.net.URL;
import java.lang.ClassLoader;

/**
 * Controls the look and feel of the application.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class LimeLookAndFeel extends MetalLookAndFeel {
	/**
	 * The constructor simply sets the color theme for the application.
	 */
	LimeLookAndFeel() {
		setCurrentTheme(new LimeTheme());
	}

	public String getDescription() {
		return "Lime Look and Feel";	  
	}

	public String getID() {
		return "GoLime";
	}

	public String getName() {
		return "Lime Look and Feel";
	}

	public boolean isNativeLookAndFeel() {
		return false;
	}
	
	public boolean isSupportedLookAndFeel() {
		return true;
	}


	/**
	 * Set the ui delegate classes for main component classes.
	 */
	protected void initClassDefaults(UIDefaults table) {
		super.initClassDefaults(table);
		String limePackageName = "Jazz.NetShare.";
		table.put("ButtonUI", limePackageName + "LimeButtonUI");

		if(!CommonUtils.isMacClassic())
			table.put("ClassLoader", getClass().getClassLoader());
	}

	/**
	 * Set the finer-grained ui settings for stock component ui items.
	 */
	protected void initComponentDefaults(UIDefaults table) {
		super.initComponentDefaults(table);

		ResourceManager manager = ResourceManager.instance();
        Icon questionIcon  = manager.getImageResource("question.gif");
        Icon errorIcon     = manager.getImageResource("warning.gif");	
        Icon infoIcon      = manager.getImageResource("NetShareSymbol.jpg");
		Icon openDirIcon   = manager.getImageResource("dir_open.gif");
		Icon closedDirIcon = manager.getImageResource("dir_closed.gif");

		FontUIResource osFont = new FontUIResource("Dialog", Font.PLAIN, 11);

		table.put("Tree.expandedIcon", openDirIcon);
		table.put("Tree.collapsedIcon", closedDirIcon);

		table.put("TableHeader.background", new ColorUIResource(117,142,197));
        table.put("OptionPane.questionIcon", questionIcon);
        table.put("OptionPane.errorIcon", errorIcon);
        table.put("OptionPane.informationIcon", infoIcon);
        table.put("Tree.leafIcon", MetalIconFactory.getTreeFolderIcon());
		table.put("Tree.rightChildIndent", new Integer(8));
		table.put("Table.focusCellForeground", 
				  UIManager.getColor("Table.selectionForeground"));
		table.put("Table.focusCellBackground", 
				  UIManager.getColor("Table.selectionBackground"));

		table.put("RadioButton.foreground",getSystemTextColor());
		table.put("CheckBox.foreground",getSystemTextColor());

        String os = System.getProperty("os.name");
        if(!os.startsWith("Windows")) {
            table.put("Label.font", osFont);
            table.put("Button.font", osFont);
        }
	}
}
