package Jazz.NetShare;

import java.lang.Exception;
import java.io.*;
import javax.swing.*;
import javax.swing.plaf.*;
import javax.swing.plaf.metal.*;
import java.awt.*;
import java.lang.reflect.*;

import Jazz.NetShare.Init.*;
import com.limegroup.gnutella.FileManager;
import com.limegroup.gnutella.StandardMessageRouter;
import com.limegroup.gnutella.RouterService;
import com.limegroup.gnutella.util.CommonUtils;
import com.limegroup.gnutella.update.UpdateManager;
import Jazz.NetShare.Notify.NotifyUserProxy;
import com.limegroup.gnutella.xml.MetaEnabledMessageRouter;
import com.limegroup.gnutella.xml.MetaFileManager;
import com.limegroup.gnutella.security.ServerAuthenticator;


/**
 * This class instantiates all of the "top-level" application classes.  These 
 * include the <tt>ResourceManager</tt>, the <tt>GUIMediator</tt>, the
 * update checking classes, the <tt>SettingsManager</tt>, the 
 * <tt>FileManager</tt>, <tt>RouterService</tt>, etc.  <tt>GUIMediator</tt>
 * and <tt>RouterService</tt> construct the bulk of the front and back ends,
 * respectively. This class also links together any classes that need to
 * know about each other.<p>
 *
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class Initializer {
	
	/**
	 * Suppress the default constructor to ensure that this class can never
	 * be constructed.
	 */
	private Initializer() {}

	/**
	 * Initializes all of the necessary application classes.  This begins
	 * with the <tt>ResourceManager</tt> class that handles the look and
	 * feel of the application as well as providing access to any string 
	 * or image resources used in the application.  This then constructs 
	 * the <tt>GUIMediator</tt>, which in turn handles the construction
	 * of the entire frontend.<p>  
	 * 
	 * The <tt>SettingsManager</tt> and the <tt>FileManager</tt> are 
	 * initialized early to make sure that their resources are available 
	 * and loading as soon as possible.  The update and init code is also 
	 * kicked off early to check for any available updates and to make 
	 * sure that all of the settings have been properly set up (going 
	 * into the init setup sequence otherwise).
	 *
	 * Finally, all of the primary backend classes are created, such
	 * as the <tt>RouterService</tt> interface and
	 * <tt>StandardMessageRouter</tt>.  <tt>RouterService</tt> handles
	 * the creation of the other backend classes.
	 */
	static void initialize() {
		try {
		        //Initializer.setOSXSystemProperties();
			
			ResourceManager resourceManager = ResourceManager.instance();

			// set the look and feel depending on the operating system.
			if (CommonUtils.isMacOSX()) {
				String lafName = UIManager.getSystemLookAndFeelClassName();
				UIManager.setLookAndFeel(lafName);
				UIManager.put("Tree.leafIcon", 
				              UIManager.getIcon("Tree.closedIcon"));
				Font oldFont = UIManager.getFont("Label.font");
				FontUIResource newFont = 
				    new FontUIResource(oldFont.getName(), oldFont.getStyle(),
				                       oldFont.getSize() -2);
				UIManager.put("Label.font", newFont);
			} else {
				// set the look and feel to the custom look and feel
				UIManager.setLookAndFeel(resourceManager.getLookAndFeel());
			}				

			// show the splash screen
			SplashWindow splash = new SplashWindow();            
            
			splash.setStatusText(
			    GUIMediator.getStringResource("SPLASH_STATUS_USER_SETTINGS"));

			// initialize the SettingsManager and
			SettingsManager.instance();

			splash.setStatusText(
			    GUIMediator.getStringResource("SPLASH_STATUS_SHARED_FILES"));

			// create a MetaFileManager. ASAP
			FileManager fm = new MetaFileManager();

			// run through the initialization sequence -- this must always be
			// called before GUIMediator constructs the LibraryTree!!
			if (!SettingsManager.instance().getInstalled()) {
				SetupManager setupManager = new SetupManager();
			}

			splash.setStatusText(
		        GUIMediator.getStringResource("SPLASH_STATUS_INTERFACE"));

			// construct the frontend
			GUIMediator mediator = GUIMediator.instance();	   
                        
			//splash.setStatusText(
			//    GUIMediator.getStringResource("SPLASH_STATUS_UPDATES"));
			// create the update object
			//UpdateManager um = UpdateManager.instance();
			
			// perform the update check
			//um.doUpdate();
			
			splash.setStatusText(
			    GUIMediator.getStringResource("SPLASH_STATUS_CORE_COMPONENTS"));
			// construct gui callback class
			VisualConnectionCallback vcc = new VisualConnectionCallback();
                        // JAI - setNetShareService
                        NetShareService netShareService = new NetShareService(vcc);
                        netShareService.start();
                        mediator.setNetShareService(netShareService);

			// connect the Finalizer to the back end
			Finalizer.initialize(netShareService);

                        /*
			// construct the message router
			StandardMessageRouter smr = new MetaEnabledMessageRouter(vcc,fm);
				
			// construct the RouterService object, which functions as the
			// backend initializer as well as the interface from the gui 
			// to the front end.
			RouterService _routerService = new RouterService(
				vcc, smr, fm,
				new ServerAuthenticator());
                        
			
			// notify MainFrame of the RouterService interface class to 
			// the backend
			mediator.setRouterService(_routerService);	    
			
			// initialize the backend using the backend initializer
			// class
			_routerService.initialize();
                        */
			
			// instruct the gui to perform tasks that can only be
			// performed after the backend has been constructed
			mediator.startTimer();
			
			// hide the splash screen and recycle its memory
			splash.dispose();
			
			// make the gui visible
			mediator.setAppVisible(true);
						
			// kick off the expensive parts of the backend, i.e., file loading
			//_routerService.postGuiInit();

			// create the user desktop notifier object
			NotifyUserProxy notifyProxy = NotifyUserProxy.instance();	
			// hide the notifier after it has been initialized
			notifyProxy.hideNotify();
		
			if ( (CommonUtils.isAnyMac() || CommonUtils.isWindows()) && 
				 GUIMediator.shouldShowAds() ) {
		    	PROWindow pro = new PROWindow();
		    	pro.showDialog(); 
			} 
			
		} catch(Throwable e) {				
			GUIMediator.showInternalError(e);
		}
	}

}
