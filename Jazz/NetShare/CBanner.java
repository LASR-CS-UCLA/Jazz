package Jazz.NetShare;
import java.awt.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.event.*;


public class CBanner extends Canvas {

	SwitchBannerAds _switchBanners;

	private static boolean firstError = true;
	//static {
		// Load the library that contains the paint code.
		//System.loadLibrary("CBanner");
	//}
	
	public CBanner(SwitchBannerAds switchBanners ) {
		_switchBanners = switchBanners;
		setSize(468, 60);
	}

	// native entry point for Painting
	public void paint(Graphics g) {
	    realpaint(g);
		if ( firstError && (checkError() == 1) ) {
			firstError = false;
			_switchBanners.switchToHomeGrownBanners();
			//Throwable t = new Throwable("Cydoor library missing");
			//GUIMediator.showInternalError(t);
		}
	}

	public native void realpaint(Graphics g);

	// native entry point for stopping cydoor
	public static native void cleanup();

	// native entry point for checking for cydoor error
	public static native int checkError();

}
