package Jazz.NetShare.Library;

import Jazz.NetShare.*;
import com.limegroup.gnutella.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 * Constructs the primary elements of the library and provides access
 * to the <tt>Component</tt> that contains all of the elements of the
 * library.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class LibraryConstructor {

	/**
	 * The primary panel that contains all of the library elements.
	 */
	private final PaddedPanel MAIN_PANEL = new PaddedPanel();

	/**
	 * Constant for the mouse listener used to detect drag and drop events
	 * as well as double-clicks, etc.
	 */
    private final DragSourceListener MOUSE_LISTENER = 
		new DragSourceListener();

	/**
	 * Constructs the main elements of the library and places them within
	 * the primary panel.
	 *
	 * @param LIBRARY_TABLE the table for the library
	 * @param LIBRARY_TREE the tree controller for the library
	 */
	LibraryConstructor(final LibraryTable LIBRARY_TABLE, 
					   final LibraryTree LIBRARY_TREE) {

		String libraryTitle = 
		    GUIMediator.getStringResource("LIBRARY_TITLE");
		MAIN_PANEL.setTitle(libraryTitle);

		LIBRARY_TABLE.addMouseListeners(MOUSE_LISTENER);

        JPanel tablePane = new JPanel();
        JScrollPane tableScrollPane = new JScrollPane(LIBRARY_TABLE.getTable());
        JScrollPane treeScrollPane = new JScrollPane(LIBRARY_TREE.getTree());

        tablePane.setBackground(Color.white);
		tableScrollPane.getViewport().setBackground(Color.white);
		treeScrollPane.getViewport().setBackground(Color.white);
        tablePane.setLayout(new BoxLayout(tablePane,BoxLayout.Y_AXIS));
        tablePane.add(tableScrollPane);
        Box splitBox = new Box(BoxLayout.X_AXIS);
        JSplitPane splitPane = 
		    new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,treeScrollPane, tablePane);
        splitPane.setDividerLocation(150);
        splitPane.setOneTouchExpandable(true);
        splitBox.add(splitPane);

        String[] buttonLabelKeys;
        String[] toolTipKeys;
        ActionListener[] listeners;
        if (CommonUtils.isMacClassic()) {
            String[] buttonLabelKeysLOCAL = {
                "LIBRARY_LAUNCH_BUTTON_LABEL",
                "LIBRARY_DELETE_BUTTON_LABEL",
                "LIBRARY_ANNOTATE_BUTTON_LABEL"
            };
            String[] toolTipKeysLOCAL = {
                "LIBRARY_LAUNCH_BUTTON_TIP",
                "LIBRARY_DELETE_BUTTON_TIP",
                "LIBRARY_ANNOTATE_BUTTON_TIP"
            };		
            ActionListener[] listenersLOCAL = {
                new LaunchListener(), 
                new DeleteListener(),
                new AnnotateListener()
            };
            buttonLabelKeys = buttonLabelKeysLOCAL;
            toolTipKeys = toolTipKeysLOCAL;
            listeners = listenersLOCAL;
        }
        else {
            String[] buttonLabelKeysLOCAL = {
                "LIBRARY_LAUNCH_BUTTON_LABEL",
                "LIBRARY_PLAYLIST_BUTTON_LABEL",
                "LIBRARY_DELETE_BUTTON_LABEL",
                "LIBRARY_ANNOTATE_BUTTON_LABEL"
            };
            String[] toolTipKeysLOCAL = {
                "LIBRARY_LAUNCH_BUTTON_TIP",
                "LIBRARY_PLAYLIST_BUTTON_TIP",
                "LIBRARY_DELETE_BUTTON_TIP",
                "LIBRARY_ANNOTATE_BUTTON_TIP"
            };		
            ActionListener[] listenersLOCAL = {
                new LaunchListener(), 
                new AddPlayListListener(),
                new DeleteListener(),
                new AnnotateListener()
            };
            buttonLabelKeys = buttonLabelKeysLOCAL;
            toolTipKeys = toolTipKeysLOCAL;
            listeners = listenersLOCAL;
        }
        String[] refreshKey = {"LIBRARY_REFRESH_BUTTON_LABEL"};
        String[] refreshTip = {"LIBRARY_REFRESH_BUTTON_TIP"};
        ActionListener[] refreshListener = {new RefreshListener()};

  		BoxPanel buttonPanel = new BoxPanel(BoxPanel.X_AXIS);

		ButtonRow mainButtons = new ButtonRow(buttonLabelKeys, toolTipKeys, listeners, 
											  ButtonRow.X_AXIS, ButtonRow.NO_GLUE);

		ButtonRow refreshButton = new ButtonRow(refreshKey, refreshTip, 
												refreshListener);


		LinkHandler lHandler = new LinkHandler();
  		buttonPanel.add(mainButtons);
        buttonPanel.add(Box.createHorizontalStrut(GUIConstants.SEPARATOR*3));
		buttonPanel.add(refreshButton);

		if(GUIMediator.shouldShowAds()) {
			buttonPanel.add(lHandler.getComponent());
			buttonPanel.add(Box.createRigidArea(new Dimension(6,0)));
		}

        MAIN_PANEL.add(splitBox);
		MAIN_PANEL.add(Box.createVerticalStrut(GUIConstants.SEPARATOR));
		MAIN_PANEL.add(buttonPanel);
		
	}

	/**
	 * Returns the <tt>JComponent</tt> that contains all of the elements of
	 * the library.
	 *
	 * @return the <tt>JComponent</tt> that contains all of the elements of
	 * the library
	 */
	JComponent getComponent() {
		return MAIN_PANEL;
	}
}
