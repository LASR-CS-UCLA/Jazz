package Jazz.NetShare.Notify;

import com.limegroup.gnutella.util.CommonUtils;
import Jazz.NetShare.GUIMediator;

/**
 * This class acts as a proxy for a platform-specific user notification class.
 */
 //2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public class NotifyUserProxy implements NotifyUser {

	/**
	 * Variable for following singleton.
	 */
	private static final NotifyUserProxy INSTANCE = 
		new NotifyUserProxy();
	
	/**
	 * Variable for the NotifyUser object that this
	 * class is serving as a proxy for.
	 */
	private NotifyUser _notifier;

	/**
	 * Flag for whether or not the application is currently in the
	 * tray.
	 */
	private boolean _inTray = false;

	/**
	 * Instance accessor method for the single object of
	 * this class, following the singleton pattern.
	 *
	 * @return a NotifyUserProxy instance for this object
	 */
	public static NotifyUserProxy instance() {
		return INSTANCE;
	}

	/**
	 * Instantiates the appropriate NotifyUser object depending on the 
	 * platform.  this class serves as a "proxy" for the object constructed.
	 */
	private NotifyUserProxy() {
		if(CommonUtils.supportsTray()) {
			_notifier = new WindowsNotifyUser();
			addNotify();
		} else {
			_notifier = new NonWindowsNotifyUser();
		}
	}

    public void addNotify() {
		_notifier.addNotify();
		_inTray = true;
	}

    public void removeNotify() {
		_notifier.removeNotify();
		_inTray = false;
	}

	public void updateNotify(final String imageFileName, final String desc) {
		_notifier.updateNotify(imageFileName, desc);
	}

	public void updateDesc(final String desc) {
		_notifier.updateDesc(desc);
	}	

	public void updateImage(final String imageFileName) {
		_notifier.updateImage(imageFileName);
	}

	public void hideNotify() {
		_notifier.hideNotify();
	}

   
    /** 
     * Returns whether or not LimeWire is currently running in the tray --
     * this should really not be here, but oh well.
     */
    private boolean inTray() {
        return _inTray;
    }
    
	/**
	 * Handles any necessary steps that should be taken when the
	 * program shuts down.
	 */
	//public static void handleShutdown() {
	//if(NotifyUserProxy.instance().inTray()) {
	//	NotifyUserProxy.instance().removeNotify();
	//}
	//}

	/**
	 * implements the NotifyUser interface.
	 */
    //public void installNotifyCallback(NotifyCallback callback) {
	//_notifier.installNotifyCallback(callback);
	//}
	
}
