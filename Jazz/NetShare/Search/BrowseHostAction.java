package Jazz.NetShare.Search;

import javax.swing.*;
import java.awt.event.*;
import java.io.IOException;

/**
 * Action object that is delegated the browse-host action
 * @author Anurag Singla
 */
public class BrowseHostAction extends AbstractAction
{

    /**
     * Creates a new instance of BrowseHostAction
     */
    public BrowseHostAction() {
    }
    
    //inherit doc comment
    public boolean isEnabled()
    {
        return true;
    }
    
    //inherit doc comment
    public void actionPerformed(ActionEvent e)
    {
        SearchMediator.doBrowseHost();
    }
    
}
