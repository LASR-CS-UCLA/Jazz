package Jazz.NetShare;

import javax.swing.*;

/**
 * Extends JTreeTable. Basially adds a class variable - a String[],
 * which is set by one of the methods we added.
 * <p> 
 * Overrides the createToolTip method of JComponent.
 * @author Sumeet Thadani
 */

public final class JMultilineToolTipTreeTable extends JTreeTable {

    private String[] strs;
    
    public JMultilineToolTipTreeTable(TreeTableModel treeTableModel) {
        super(treeTableModel);
        strs = new String[0];
    }
    

    /*
     *@return The JToolTip returned is actually a JMultilineToolTip
     */
    public JToolTip createToolTip(){
        //System.out.println("Sumeet: JTreeTable::createToolTip");
        JMultilineToolTip ret = JMultilineToolTip.instance();
        ret.setToolTipArray(strs);
        strs = new String[0];//reset it
        return ret;
    }

    public void setToolTipArray(String[] strs){
        this.strs = strs;//set the class variable
    }

}
