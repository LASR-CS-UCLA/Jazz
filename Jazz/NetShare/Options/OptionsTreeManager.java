package Jazz.NetShare.Options;

import Jazz.NetShare.GUIMediator;
import javax.swing.*;
import javax.swing.tree.*;
import java.awt.*;

/**
 * Manages the <code>JTree</code> instance of the the options window.  This
 * class constructs the <tt>TreeModel</tt> and forwards many method calls
 * the the contained <tt>TreeModel</tt>.<p>
 *
 * In addition, this class controls the <tt>Component</tt> that contains
 * the <tt>JTree</tt> instance and provides access to that 
 * <tt>Component</tt>.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class OptionsTreeManager {
	
	/**
	 * Handle to the main <tt>JScrollPane</tt> instance for the main window
	 * that contains the <tt>JTree</tt>.
	 */
	private JScrollPane _scrollPane;

	/**
	 * Constant handle to the tree model.
	 */
	private final OptionsTreeModel TREE_MODEL = new OptionsTreeModel();
   
	/**
	 * The constructor constructs the <tt>JTree</tt>, the <tt>TreeModel</tt>,
	 * and the <tt>JScrollPane</tt>.
	 */
	OptionsTreeManager() {
		JTree tree = new JTree();
		tree.setEditable(false);
		tree.setShowsRootHandles(true);	
		tree.setRootVisible(false);
		tree.putClientProperty("JTree.lineStyle", "None");	
		tree.getSelectionModel().setSelectionMode
		(TreeSelectionModel.SINGLE_TREE_SELECTION);	
		tree.addTreeSelectionListener(new OptionsTreeSelectionListener(tree));

		tree.setModel(TREE_MODEL.getTreeModel());

		DefaultTreeCellRenderer renderer = new DefaultTreeCellRenderer();
		renderer.setLeafIcon(null);
		renderer.setOpenIcon(null);
		renderer.setClosedIcon(null);
		tree.setCellRenderer(renderer);

		_scrollPane = new JScrollPane(tree);
		_scrollPane.getViewport().setBackground(Color.white);
		_scrollPane.setPreferredSize(new Dimension(125, 2000));
		_scrollPane.setMinimumSize(new Dimension(125, 300));
	}

	/**
	 * Adds a new child node to one of the top-level parent nodes. 
	 * children. Niether key can denote the root.<p>
	 * 
	 * This should only be called during tree construction.
	 * 
	 * @param parentKey the unique identifying key of the node to add as  
	 *                  well as the key for the locale-specific name for 
	 *                  the node as it appears to the user
	 *
	 * @param childKey the unique identifying key of the child node to add 
	 *                 as well as the key for the locale-specific name for 
	 *                 the node as it appears to the user
	 *
	 * @param displayName the name of the new node as it is displayed to 
	 *                    the user
	 */
	final void addNode(final String parentKey, final String childKey,
					   final String displayName) {
		TREE_MODEL.addNode(parentKey, childKey, displayName);
	}


	/**
	 * Returns the main <code>Component</code> for this class.
	 *
	 * @return a <code>Component</code> instance that is the main component
	 *         for this class
	 */
	final Component getComponent() {
		return _scrollPane;
	}
}
