package Jazz.NetShare.Search;


import java.awt.event.*;
import java.awt.*;
import java.awt.image.*;
import javax.swing.*;
import com.sun.java.util.collections.*;
import com.limegroup.gnutella.Assert;


/**
 * Optimized class to draw vertical fades from one color to another.
 */
public final class Ditherer {
    private int _redT;
    private int _greenT;
    private int _blueT;

    private int _redB;
    private int _greenB;
    private int _blueB;

    private int _steps;

    /** 
     * Constructs a new ditherer that will fade from top to bottom vertically.
     *
     * @param top the top color to use
     * @param bottom the bottom color to use
     * @param steps the number of steps to use, which MUST be greater than zero
     */
    public Ditherer(Color top, Color bottom, int steps) {
        _redT=top.getRed();
        _greenT=top.getGreen();
        _blueT=top.getBlue();

        _redB=bottom.getRed();
        _greenB=bottom.getGreen();
        _blueB=bottom.getBlue();

        _steps=steps;
    }

    /** 
     * Draws the requested fade to g, with the given width and height.
     */
    public void draw(final java.awt.Graphics g, final int height, final int width) {
        final float redStep=(float)(_redB-_redT)/(float)_steps;    
        final float greenStep=(float)(_greenB-_greenT)/(float)_steps;
        final float blueStep=(float)(_blueB-_blueT)/(float)_steps;
        float red=(float)_redT;
        float green=(float)_greenT;
        float blue=(float)_blueT;

        final int yStep=height/_steps;   //rounds down
        int y=0;

        //Draw a rectangle for each step
        for (int i=0; i<_steps; i++) {
            Color c=new Color(round(red), round(green), round(blue));
            g.setColor(c);
            g.fillRect(0, y, width, yStep);

            y+=yStep;
            red+=redStep;
            green+=greenStep;
            blue+=blueStep;
        }
        
        //Ensure bottom is filled.
        Color c=new Color(round(red), round(green), round(blue));
        g.setColor(c);
        g.fillRect(0, y, width, height-y);
    }

    private static int round(float color) {
        int ret=Math.round(color);
        if (ret<0)
            return 0;
        if (ret>255)
            return 255;
        else
            return ret;
    }
}
