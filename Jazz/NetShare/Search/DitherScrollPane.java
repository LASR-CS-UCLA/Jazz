package Jazz.NetShare.Search;

import javax.swing.*;
import java.awt.*;

/** Simple extension of JPanel that makes a FlowLayout.LEADING JPanel that
 *  has a background image which is painted.
 */
public class DitherScrollPane extends JScrollPane {
    private Ditherer _ditherer=null;

    /**
     * @param toScroll the inner component
     * @param top the color to use for top of the fade
     * @param bottom the color to use for the bottom of the fade
     * @param steps the steps to use for the interpolation
     */
    public DitherScrollPane(Component toScroll, 
                            Color top, 
                            Color bottom, 
                            int steps) {
        super(toScroll);
        _ditherer=new Ditherer(top, bottom, steps);
    }

    

    /** Does the actual placement of the background image.
     */
    public void paintComponent(java.awt.Graphics g) {
        //System.out.println("Clip: "+g.getClipBounds());
        //System.out.println("Height: "+getHeight());
        //System.out.println("Width: "+getWidth()+"\n");
        super.paintComponent(g);   //TODO: needed?
        _ditherer.draw(g, getSize().height, getSize().width);
    }
}



