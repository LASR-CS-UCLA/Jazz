package Jazz.NetShare;

import com.limegroup.gnutella.util.CommonUtils;
import javax.swing.plaf.*;
import javax.swing.plaf.metal.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * This class defines the colors used in the application.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class LimeTheme extends DefaultMetalTheme {
 
    public String getName() { return "LimeTheme"; }
 
    // 0, 51, 102, 153, 204, 255 -- the web safe rgb values
 
    // prim1: titles & highlight
    private final ColorUIResource prim1 = new ColorUIResource(74, 110, 188);
 
    // prim2: depressed menu
    private final ColorUIResource prim2 = new ColorUIResource(135, 145, 170);
 
    // prim3: tooltip & scrollbar highlight
    private final ColorUIResource prim3 = new ColorUIResource(216, 225, 244); 
 
    // sec1: base outline
    private final ColorUIResource sec1 = new ColorUIResource(50, 68, 107);
 
    // sec2: inactive tabs, table cols & section outline
    // old "darker" color (135, 145, 170)
    private final ColorUIResource sec2 = new ColorUIResource(167, 173, 190);
 
    // sec3: background color
    private final ColorUIResource sec3 = new ColorUIResource(199, 201, 209);

    private FontUIResource controlFont;
    private FontUIResource systemFont;
    private FontUIResource userFont;
    private FontUIResource smallFont;

	/**
	 * Constant for the base font size to use.  Fonts of different sizes are
	 * set relative to this size.
	 */
	private int _baseFontSize = 11;

	/**
	 * The name of the font to use.
	 */
	private String _fontName = "dialog";

	/**
	 * Constructs a new <tt>LimeTheme</tt> instance.
	 */
	LimeTheme() {
		if(CommonUtils.isJava14OrLater()) {
			_baseFontSize++;
		}
	}
 
    protected ColorUIResource getPrimary1() { return prim1; }
    protected ColorUIResource getPrimary2() { return prim2; }
    protected ColorUIResource getPrimary3() { return prim3; }
 
    protected ColorUIResource getSecondary1() { return sec1; }
    protected ColorUIResource getSecondary2() { return sec2; }
    protected ColorUIResource getSecondary3() { return sec3; }


    public FontUIResource getControlTextFont() { 
		if (controlFont == null) {
			try {		
				controlFont = 
				    new FontUIResource(Font.getFont("swing.plaf.metal.controlFont", 
													new Font(_fontName, Font.BOLD, 
															 _baseFontSize)));
			} catch (Exception e) {
				controlFont = new FontUIResource(_fontName, Font.BOLD, _baseFontSize);
			}
		}
		return controlFont;
    }

    public FontUIResource getSystemTextFont() { 
		if (systemFont == null) {
			try {		
				systemFont = 
				    new FontUIResource(Font.getFont("swing.plaf.metal.systemFont", 
													new Font(_fontName, Font.PLAIN, 
															 _baseFontSize)));
			} catch (Exception e) {
				systemFont =  new FontUIResource(_fontName, Font.PLAIN, _baseFontSize);
			}
		}	
		return systemFont;
    }

    public FontUIResource getUserTextFont() { 
		if (userFont == null) {
			try {		
				userFont = 
				    new FontUIResource(Font.getFont("swing.plaf.metal.userFont", 
													new Font(_fontName, Font.PLAIN, 
															 _baseFontSize)));
			} catch (Exception e) {
				userFont =  new FontUIResource(_fontName, Font.PLAIN, _baseFontSize);
			}
		}	
		return userFont;
    }

    public FontUIResource getMenuTextFont() { 
		if (controlFont == null) {
			try {		
				controlFont = 
				    new FontUIResource(Font.getFont("swing.plaf.metal.controlFont", 
													new Font(_fontName, Font.BOLD, 
															 _baseFontSize)));
			} catch (Exception e) {
				controlFont = new FontUIResource(_fontName, Font.BOLD, _baseFontSize);
			}
		}
		return controlFont;
    }

    public FontUIResource getWindowTitleFont() { 
		if (controlFont == null) {
			try {		
				controlFont = 
				    new FontUIResource(Font.getFont("swing.plaf.metal.controlFont", 
													new Font(_fontName, Font.BOLD, 
															 _baseFontSize)));
			} catch (Exception e) {
				controlFont = new FontUIResource(_fontName, Font.BOLD, _baseFontSize);
			}
		}
		return controlFont;
    }
    public FontUIResource getSubTextFont() { 
		if (smallFont == null) {
			try {		
				smallFont = 
				    new FontUIResource(Font.getFont("swing.plaf.metal.smallFont", 
													new Font(_fontName, Font.PLAIN, 
															 _baseFontSize-1)));
			} catch (Exception e) {
				smallFont = new FontUIResource(_fontName, Font.PLAIN, _baseFontSize-1);
			}
		}	
		return smallFont;
    }

}



