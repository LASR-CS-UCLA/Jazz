package Jazz.NetShare.Notify;

import Jazz.NetShare.*;

/**
 * This class handles user notification events on Windows.  It forwards
 * events to native c++ code that reduces LimeWire to the system tray.
 */
 //2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class WindowsNotifyUser implements NotifyUser {		

	/**
	 * Placeholder used in the native code.
	 */
	private int _handler = 0;

	/**
	 * The tooltip to use for the tray icon.
	 */
	private String _tooltip;

	/**
	 * Handle to the name of the image file.
	 */
	private String _imageFileName;

    public void addNotify() {
		String tip = "NetShare: Connecting the World";
		updateNotify("LimeWire.ico", tip);
	}

    public void removeNotify() {
		try {
			nativeDisable();
		} catch(UnsatisfiedLinkError ule) {
		}
	}

	public void updateNotify(final String imageFile, 
							 final String tooltip) {

		try {                    
			_tooltip = tooltip;
			_imageFileName = imageFile;   
			int imageInt = nativeLoadImage(imageFile); 
			
			// nothing we can do if the image does not load 
			// successfully
			if(imageInt == -1) {
				return;
			}
			
			nativeEnable(imageInt, _tooltip);
		} catch(UnsatisfiedLinkError ule) {
			ule.printStackTrace();
		}
	}

	public void updateImage(final String imageFileName) {
		updateNotify(imageFileName, _tooltip);
	}

	public void updateDesc(final String desc) {
		updateNotify(_imageFileName, desc);
	}

	public void hideNotify() {
		try {
			nativeHide();
		} catch(UnsatisfiedLinkError ule) {
		}
	}

	/**
	 * This is used by the native method as a callback to 
	 * restore the application from the tray.
	 */
	public void restoreApplication() {
		GUIMediator.restoreView();
	}

	/**
	 * This is the callback from the native code to exit the
	 * application.
	 */
	public void exitApplication() {
		GUIMediator.shutdown();
	}

	/**
	 * Callback from the native tray code that exits LimeWire only
	 * after all current transfers are completed.
	 */
	public void exitAfterTransfers() {
		GUIMediator.shutdownAfterTransfers();
	}

	/**
	 * Shows the about window to the user.
	 */
	public void showAboutWindow() {
		GUIMediator.showAboutWindow();
	}

	/**
	 * Removes the system tray icon.
	 *
	 * @throws UnsatisfiedLinkError if the associated native method 
	 *  could not be linked to successfully
	 */
	private synchronized native void nativeDisable() 
		throws UnsatisfiedLinkError;

	/**
	 * Enables the system tray icon, using the specified image resource
	 * and tooltip.  This method can also be used to modify the existing
	 * system tray icon and tooltip.
	 *
	 * @param image the integer identifier of the image to use
	 * @param tooltip the tooltip to display over the system tray icon
	 */
	private synchronized native void nativeEnable( int image, String tooltip ) 
		throws UnsatisfiedLinkError;

	/**
	 * Frees the specified image from memory.
	 *
	 * @param image the integer identifier of the native image
	 */
	private synchronized static native void nativeFreeImage( int image ) 
		throws UnsatisfiedLinkError;

	/**
	 * Loads the image specified in the <tt>fileName</tt> argument
	 * natively into memory.
	 *
	 * @param fileName the full pathname of the image file to load
	 */
	private synchronized static native int nativeLoadImage( String fileName ) 
		throws UnsatisfiedLinkError;

	/**
	 * Loads the image specified in the <tt>intResource</tt> argument
	 * natively into memory.
	 *
	 * @param intResource the integer identifier of the image resource
	 */
	private synchronized static native int nativeLoadImageFromResource( int intResource ) 
		throws UnsatisfiedLinkError;

	/**
	 * Hides the system tray icon.
	 */
	private synchronized native void nativeHide() 
		throws UnsatisfiedLinkError;
}
