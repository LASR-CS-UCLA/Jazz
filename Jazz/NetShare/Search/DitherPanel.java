package Jazz.NetShare.Search;

import javax.swing.*;
import java.awt.*;

/** Simple extension of JPanel that makes a FlowLayout.LEADING JPanel that
 *  has a background image which is painted.
 */
public class DitherPanel extends JPanel {
    private Ditherer _ditherer=null;
    
    /**
     * Creates a FlowLayout.LEADING layout.
     *
     * @param top the color to use for top of the fade
     * @param bottom the color to use for the bottom of the fade
     * @param steps the steps to use for the interpolation
     */
    public DitherPanel(Color top, 
                       Color bottom, 
                       int steps) {
        this(new FlowLayout(FlowLayout.LEFT), top, bottom, steps);
    }

    /**
     * @param top the color to use for top of the fade
     * @param bottom the color to use for the bottom of the fade
     * @param steps the steps to use for the interpolation
     */
    public DitherPanel(LayoutManager layout, 
                       Color top, 
                       Color bottom, 
                       int steps) {
        super(layout);
        _ditherer=new Ditherer(top, bottom, steps);
    }
    

    /** Does the actual placement of the background image.
     */
    public void paintComponent(java.awt.Graphics g) {
        //System.out.println("Clip: "+g.getClipBounds());
        //System.out.println("Height: "+getHeight());
        //System.out.println("Width: "+getWidth()+"\n");
        super.paintComponent(g);  //TODO: needed?
        _ditherer.draw(g, getSize().height, getSize().width);
    }
}



