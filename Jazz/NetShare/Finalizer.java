/*
 * Finalizer.java
 *
 * Created on November 14, 2001, 11:48 PM
 */

package Jazz.NetShare;

import java.awt.Point;
import java.awt.Dimension;
import com.limegroup.gnutella.*;
import Jazz.NetShare.Notify.*;
import com.sun.java.util.collections.*;

/**
 * This class provides the "shutdown" method that should be
 * the only method for closing the application for production
 * (non_testing) code.  This method makes sure that all of
 * the necessary classes are notified that the virtual machine
 * is about to be exited.
 */
final class Finalizer {

    /** <tt>List</tt> containing all of the <tt>Finalizable</tt>
     * instances that should be notified prior to exiting the 
     * virtual machine.
     */
    private static final List FINALIZERS = new ArrayList(); 
    
    /** Stores the connection status before a shutdown
     * operation is initiated.
     */    
    private static boolean _wasConnected;
    
    /** Stores whether a shutdown operation has been
     * initiated.
     */    
    private static boolean _shutdownImminent;
    
    /** Indicates whether file uploads are complete.
     */    
    private static boolean _uploadsComplete;
    
    /** Indicates whether file downloads are complete.
     */    
    private static boolean _downloadsComplete;
    
    /** Main application backend instance.
     */    
    //private static RouterService _routerService;
    private static NetShareService _routerService;

	/**
	 * Suppress the default constructor to ensure that this class can never
	 * be constructed.
	 */
	private Finalizer() {}
    
    /** Initialize the Finalizer by connecting it
     * to the application backend.
     * @param routerService the <tt>NetShareService<tt> backend
     */    
    static void initialize(NetShareService routerService) {
        _routerService = routerService;
    }
    
    /** Indicates whether the application is waiting to
     * shutdown.
     * @return true if the application is waiting to
     * shutdown, false otherwise
     */    
    static boolean isShutdownImminent() {
        return _shutdownImminent;
    }
    
    /** Exits the virtual machine, making calls to save
     * any necessary settings and to perform any
     * necessary cleanups.
     */
    static void shutdown() {
        try {
            SettingsManager settings = SettingsManager.instance();
            
            // remove any user notification icons
            NotifyUserProxy.instance().removeNotify();
            
            if (GUIMediator.getAppVisible()) {
                // set the screen size and location for the
                // next time the application is run.
                Dimension dim = GUIMediator.getAppSize();
                
				// only save reasonable sizes to get around a bug on
				// OS X that could make the window permanently 
				// invisible
                if((dim.height > 100) && (dim.width > 100)) {
                    Point loc = GUIMediator.getAppLocation();
                    settings.setAppWidth(dim.width);
                    settings.setAppHeight(dim.height);
                    settings.setWindowX(loc.x);
                    settings.setWindowY(loc.y);
                    settings.setRunOnce(true);
                }
            }
            
            if (_routerService != null) _routerService.shutdown();
            // if _routerService does not exist, we still need
            // to write out the properties.
            else settings.writeProperties();
            for(int i=0; i<FINALIZERS.size(); i++) {
                ((FinalizeListener)FINALIZERS.get(i)).doFinalize();
            }
            System.exit(0); 
        } catch(Exception e) {
            GUIMediator.showInternalError(e);
            System.exit(0);
        }
    }
    
    /** Exits the virtual machine, making calls to save
     * any necessary settings and to perform any
     * necessary cleanups, after all incoming and
     * outgoing transfers are complete.
     */    
    static void shutdownAfterTransfers() {
        if (isShutdownImminent())
            return;
        
        _shutdownImminent = true;
        
        _wasConnected = _routerService.isConnected();
	
	_routerService.setIsShuttingDown(true);
	
        if (_wasConnected)
            _routerService.disconnect();
        
        if (transfersComplete())
            GUIMediator.shutdown();
    }
    
    /** Cancels a pending shutdown operation.
     */    
    public static void cancelShutdown() {
        _shutdownImminent = false;
        _uploadsComplete = false;
        _downloadsComplete = false;
        
        //if (_wasConnected)
        //    _routerService.connect();

	//_routerService.setIsShuttingDown(false);

    }
    
    /** Notifies the <tt>Finalizer</tt> that all
     * downloads have been completed.
     */    
    static void setDownloadsComplete() {
        _downloadsComplete = true;
        checkForShutdown();
    }
    
    /** Notifies the <tt>Finalizer</tt> that all uploads
     * have been completed.
     */    
    static void setUploadsComplete() {
        _uploadsComplete = true;
        checkForShutdown();
    }
    
    /** Indicates whether all incoming and outgoing
     * transfers have completed at the time this method
     * is called.
     * @return true if all transfers have been
     * completed, false otherwise.
     */    
    private static boolean transfersComplete() {
        if (_routerService == null)
            return true;
        
        if (_routerService.getNumDownloads() == 0)
            _downloadsComplete = true;
        if (_routerService.getNumUploads() == 0)
            _uploadsComplete = true;
        
        return _uploadsComplete & _downloadsComplete;
    }
    
    /** Attempts to shutdown the application.  This
     * method does nothing if all file transfers are
     * not yet complete.
     */    
    private static void checkForShutdown() {
        if(_shutdownImminent && _uploadsComplete && _downloadsComplete) {
            GUIMediator.shutdown();
        }
    }
    
    /**
     * Adds the specified <tt>Finalizable</tt> instance to the list of
     * classes to notify prior to shutdown.
     * 
     * @param fin the <tt>Finalizable</tt> instance to register
     */
    static void addFinalizeListener(FinalizeListener fin) {
        FINALIZERS.add(fin);
    }
    
}
