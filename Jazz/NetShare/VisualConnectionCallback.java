
package Jazz.NetShare;

import com.sun.java.util.collections.*;
import javax.swing.*;
import java.lang.reflect.InvocationTargetException;
import java.io.*;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.*;

import com.limegroup.gnutella.util.CommonUtils;
import com.limegroup.gnutella.ActivityCallback;
import com.limegroup.gnutella.Endpoint;
import com.limegroup.gnutella.GUID;
import com.limegroup.gnutella.QueryReply;
import com.limegroup.gnutella.Connection;
import com.limegroup.gnutella.Downloader;
import com.limegroup.gnutella.Uploader;
import Jazz.NetShare.Library.LibraryMediator;
import Jazz.NetShare.Download.DownloadMediator;
import Jazz.NetShare.Search.SearchMediator;
//import Jazz.NetShare.Chat.*;
import com.limegroup.gnutella.chat.*;
import com.limegroup.gnutella.security.User;

import Jazz.Message.QueryResponse;
/**
 * This class is the interface from the backend to the frontend.  It
 * delegates all callbacks to the appropriate frontend classes, and it
 * also handles putting an necessary calls onto the Swing thread.
 * 
 * It implements the <tt>ActivityCallback</tt> callback interface, designed
 * to make it easy to swap UIs.
 */
public final class VisualConnectionCallback implements ActivityCallback,Callback{

	/**
	 * Handle to the <tt>GUIMediator</tt> for accessing frontend classes
	 * and for making general calls.
	 */
    private final GUIMediator MEDIATOR = GUIMediator.instance();

	/**
	 * Handle to the class that handles query strings.
	 */
    private final HandleQueryString HANDLE_QUERY_STRING = 
		new HandleQueryString();

	/**
	 * Handle to the search mediator for displaying new search results.
	 */
    private final SearchMediator SEARCH_MEDIATOR;
	
	/**
	 * Handle to the download window for displaying and updating downloads.
	 */
    private final DownloadMediator  DOWNLOAD_MEDIATOR;

	/**
	 * Handle to the monitor window for displaying searches as they come in.
	 */
	private final MonitorView MONITOR_VIEW;

	/**
	 * Handle to the upload window for displaying and updating uploads.
	 */
    private final UploadView UPLOAD_VIEW;

	/**
	 * Handle to the connection window for displaying and updating connections.
	 */
    private final ConnectionView CONNECTION_VIEW;

	/**
	 * Handle to the library window to make shared files visible to the user.
	 */
	private final LibraryMediator LIBRARY_MEDIATOR;

	/**
	 * Sets the references to all of the main gui classes that will handle
	 * the callbacks.
	 */
    VisualConnectionCallback() {
		MainFrame mf = MEDIATOR.getMainFrame();
		SEARCH_MEDIATOR   = mf.getSearchMediator();
		DOWNLOAD_MEDIATOR = mf.getDownloadMediator();
		MONITOR_VIEW      = mf.getMonitorView();
		UPLOAD_VIEW       = mf.getUploadView();
		CONNECTION_VIEW   = mf.getConnectionView();
		LIBRARY_MEDIATOR  = mf.getLibraryMediator();		
    }


    /**
     *  Handle a new connection.
     */
    public void connectionInitializing(Connection c)
    {
        Runnable doWorkRunnable = new ConnectionInitializing(c);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

    /**
     *  Change the status of a connection when it's been fully initialized
     */
    public void connectionInitialized(Connection c)
    {
        Runnable doWorkRunnable = new ConnectionInitialized(c);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

    /**
     *  Handle a removed connection.
     */
    public void connectionClosed(Connection c)
    {
        Runnable doWorkRunnable = new ConnectionClosed(c);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

    /**
     *  Add a known host to the host catcher
     */
    public void knownHost(Endpoint e)
    {
        Runnable doWorkRunnable = new KnownHost(e);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

    /**
     *  Add a query reply to a query screen
     */
    public void handleQueryReply( QueryResponse qr )
    {
        SEARCH_MEDIATOR.handleQueryResult(qr);
    }

    //JAI - HACK
    public void handleQueryReply( QueryReply qr )
    {
    }

    /**
     *  Add a query string to the monitor screen
     */
    public void handleQueryString( String query )
    {
        HANDLE_QUERY_STRING.addQueryString(query);
    }

    public void addSharedDirectory(final File dir, final File parent) 
    {
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
			    try {
				    LIBRARY_MEDIATOR.addSharedDirectory(dir, parent);
				} catch(Exception e) {
				    GUIMediator.showInternalError(e);
				} 
			}
		});
    }

    public void addSharedFile(final File file, final File parent) 
	{
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
			    try {
				    LIBRARY_MEDIATOR.addSharedFile(file, parent);
				} catch(Exception e) {
				    GUIMediator.showInternalError(e);
				}
			}
		});
    }

    public void addSharedFile(com.limegroup.gnutella.FileDesc file, final File parent) 
    {
    }
    public void handleSharedFileUpdate(final File fileName) 
    {
    }
    public void setAnnotateEnabled(boolean variable) 
    {
    }
    public String getHostValue(String variable) 
    {
         return variable;
    }


	public void clearSharedFiles() 
	{
	    SwingUtilities.invokeLater(new Runnable() {
	        public void run() {
	            try {
		            LIBRARY_MEDIATOR.clearLibrary();
		        } catch(Exception e) {
		            GUIMediator.showInternalError(e);
		        }
		    }
		 });
	}

    /**
     * A miscellaneous error not fitting in any other category.
     */
    public void error(int message)
    {
        Runnable doWorkRunnable = new Error(message, null);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

    public void error(int message, Throwable problem)
    {
        Runnable doWorkRunnable = new Error(message, problem);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

	/**
	 * An error where that displays a generic message in addition
	 * to the information contained in the <code>Throwable</code> object.
	 *
	 * @param problem The <code>Throwable</code> instance to display to 
	 *                the user
	 */
	public void error(Throwable problem) 
	{
        Runnable doWorkRunnable = new Error(problem);
        SwingUtilities.invokeLater(doWorkRunnable);
	}

    public void addDownload(Downloader mgr)
    {
        Runnable doWorkRunnable = new AddDownload(mgr);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

    public void removeDownload(Downloader mgr)
    {
        Runnable doWorkRunnable = new RemoveDownload(mgr);
        SwingUtilities.invokeLater(doWorkRunnable);
    }
    
    public void downloadsComplete() {
        Finalizer.setDownloadsComplete();
    }

    public void addUpload(Uploader mgr)
    {
        Runnable doWorkRunnable = new AddUpload(mgr);
        SwingUtilities.invokeLater(doWorkRunnable);
    }

    public void removeUpload(Uploader mgr)
    {
        Runnable doWorkRunnable = new RemoveUpload(mgr);
        SwingUtilities.invokeLater(doWorkRunnable);
    }
    
    public void uploadsComplete() 
    {
        Finalizer.setUploadsComplete();
    }
	
    /**
     *  Handle a new connection.
     */
    private class ConnectionInitializing implements Runnable
    {
        private Connection  c;
        public ConnectionInitializing(Connection c) {
            this.c      = c;
        }
        public void run() { 
            try {
                CONNECTION_VIEW.addConnection(c); 
            } catch(Exception e) {
                GUIMediator.showInternalError(e);    
            }
        }
    }

    /**
     *  Change the status of a connection when it's been fully initialized
     */
    private class ConnectionInitialized implements Runnable
    {
        private Connection  c;
        public ConnectionInitialized(Connection c) {
            this.c = c;
        }
        public void run() { 
            try {
			    CONNECTION_VIEW.renameConnection(c);
			    CONNECTION_VIEW.updateConnection(c);
			    //MEDIATOR.setConnected(true);
			} catch(Exception e) {
                GUIMediator.showInternalError(e);    
			}
		}
    }

    /**
     *  Handle a removed connection.
     */
    private class ConnectionClosed implements Runnable
    {
        private Connection  c;
        public ConnectionClosed(Connection c) {
            this.c = c;
        }
        public void run() { 
            try {
			    CONNECTION_VIEW.removeConnection(c);
			} catch(Exception e) {
                GUIMediator.showInternalError(e);    
			}
		}
    }

    /**
     *  Add a known host to the host catcher
     */
    private class KnownHost implements Runnable
    {
        private Endpoint e;
        public KnownHost(Endpoint e) {
            this.e = e;
        }
        public void run() {}//CONNECTION_VIEW.addKnownHost(e);}
    }

    /**
     *  Add a query string to the monitor screen
     */
    private class HandleQueryString implements Runnable 
	{
        private Vector  list;
        private boolean active;

        public HandleQueryString( ) {
            list   = new Vector();
            active = false;
        }

        public void addQueryString(String query) {
            list.add(query);
            if(active == false) {
                active = true;
                SwingUtilities.invokeLater(this);
            }
        }

        public void run() {
            try {
                String query;
                while (list.size() > 0) {
                    query = (String) list.elementAt(0);
                    list.remove(0);
				    MONITOR_VIEW.handleQueryString(query);
                }
                active = false;
             } catch(Exception e) {
                GUIMediator.showInternalError(e);    
			 }
        }
    }

    private class AddDownload implements Runnable
    {
        private Downloader mgr;
        public AddDownload(Downloader mgr) {
            this.mgr = mgr;
        }
        public void run() {
            try {
                DOWNLOAD_MEDIATOR.addDownload(mgr);
            } catch(Exception e) {
                GUIMediator.showInternalError(e);    
			}
		}
    }

    private class RemoveDownload implements Runnable
    {
        private Downloader mgr;
        public RemoveDownload( Downloader mgr ) {
            this.mgr = mgr;
        }
        public void run() {
            try {
                DOWNLOAD_MEDIATOR.removeDownload(mgr);
            } catch(Exception e) {
                GUIMediator.showInternalError(e);    
			}
	    }
            
    }

    private class AddUpload implements Runnable
    {
        private Uploader up;
        public AddUpload( Uploader up ) {
            this.up = up;
        }
        public void run() {
            try {
                UPLOAD_VIEW.addConnection(up);
            } catch(Exception e) {
                GUIMediator.showInternalError(e);    
			}
		}
    }

    private class RemoveUpload implements Runnable
    {
        private Uploader mgr;
        public RemoveUpload( Uploader mgr ) {
            this.mgr = mgr;
        }
        public void run() {
            try {
                UPLOAD_VIEW.removeConnection(mgr);
            } catch(Exception e) {
                GUIMediator.showInternalError(e);    
			}
	    }
    }

	/** 
	 * Adds a new chat session, encapsulated in the specified 
	 * <tt>Chatter</tt> instance.
	 *
	 * @param chatter the <tt>Chatter</tt> instance that provides all
	 *  data access regarding the chat session
	 */
	public void acceptChat(final Chatter chatter) {
	    /* 
                SwingUtilities.invokeLater(new Runnable() {
	        public void run() {
	            try {
		            ChatUIManager.instance().acceptChat(chatter);
		        } catch(Exception e) {
                    GUIMediator.showInternalError(e);    
			    }
			}
	    });
            */
	}
	
	/**
	 * Receives a new chat message for a specific <tt>Chatter</tt>
	 * instance.
	 * 
	 * @param chatter the <tt>Chatter</tt> instance that is receiving
	 *  a new message
	 */
	public void receiveMessage(final Chatter chatter) {
            /*
	    SwingUtilities.invokeLater(new Runnable() {
	        public void run() {
	            try {
		            ChatUIManager.instance().recieveMessage(chatter);
		        } catch(Exception e) {
                    GUIMediator.showInternalError(e);    
			    }
			}
	    });
            */
	}

	/** 
	 * Specifies that the given chat host is no longer available, thereby
	 * ending the chat session.
	 *
	 * @param chatter the <tt>Chatter</tt> instance for the chat session
	 *  that is terminating 
	 */
	public void chatUnavailable(final Chatter chatter) {
            /*
	    SwingUtilities.invokeLater(new Runnable() {
	        public void run() {
	            try {
		            ChatUIManager.instance().chatUnavailable(chatter);
		        } catch(Exception e) {
                    GUIMediator.showInternalError(e);    
			    }
			}
	    });
            */
	}

	/** 
	 * Display an error message for the specified chat session.
	 *
	 * @param chatter the <tt>Chatter</tt> instance to show an error for
	 * @param str the error to display
	 */
	public void chatErrorMessage(final Chatter chatter, final String str) {
            /*
	    SwingUtilities.invokeLater(new Runnable() {
	        public void run() {
	            try {
		            ChatUIManager.instance().chatErrorMessage(chatter, str);
		        } catch(Exception e) {
                    GUIMediator.showInternalError(e);    
			    }
			}
	    });
            */
	}


    /**
     * Display an error message for a ResultPanel (if it still exists)
     * @param guid The GUID of the ResultPanel.
     */
    public void browseHostFailed(GUID guid) {
        SearchMediator.browseHostFailed(guid);
    }

    //Authentication callbacks
    /**
     * Asks user to authenticate, and returns the information received from
     * user
     * @param host The host who is requesting authentication
     * @return The authentication information input by user
     */
    public User getUserAuthenticationInfo(String host){
        //a lock object on which to receive notification, once user
        //inputs the username/password
        Object lock = new Object();
        //create a runnable object that will get the authentication input
        //from the user
        PasswordDialogRunnable passDialog 
            = new PasswordDialogRunnable(host,lock);
        //let it be run in the Swing thread
        SwingUtilities.invokeLater(passDialog);
        //wait to receive notification
        synchronized(lock){
            while(passDialog.notFinished()){
                try{
                    lock.wait();
                }catch(InterruptedException ie){
                    //do nothing
                }
            }
        }
        //once the notification is received, return the authentication
        //information to the caller
        return passDialog.getUser();
    }

    /**
     * Shows the user a message informing her that a file being downloaded 
     * is corrupt.
     * <p>
     * This method MUST call dloader.discardCorruptDownload(boolean b) 
     * otherwise there will be threads piling up waiting for a notification
     */
    public void promptAboutCorruptDownload(Downloader downloader) {    
        final Downloader dloader = downloader;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                int resp=GUIMediator.showYesNoMessage(
                                                  "MESSAGE_FILE_CORRUPT",
                                                  dloader.getFileName(),
                                                  "MESSAGE_CONTINUE_DOWNLOAD");

                if(resp == MessageService.YES_OPTION)//continue download
                    dloader.discardCorruptDownload(false);//dont discard
                else if (resp == MessageService.NO_OPTION)
                    dloader.discardCorruptDownload(true);
            }
        });
    }

    /**
     * A runnable form of PasswordDialog class
     */
    private class PasswordDialogRunnable implements Runnable {
        
        /** The title for the Password Dialog box*/
        private String _title;
        /** 
         * The object to notify when the authentication
         * information is received from the user
         */
        private Object _lock;
        
        /**
         * a flag indicating whether we finished getting input from user
         */
        private volatile boolean _notFinished = true;
        
        /** Dialog box to display to user */
        private PasswordDialog _passwordDialog;
        
        /** Flag indicating if user pressed 'cancel' in the dialog box */
        private volatile boolean _cancelled = false;
        
        /**
         * Creates a new instance of this class
         * @param title The title for the Password Dialog box
         * @param lock The object to notify when the authentication
         * information is received from the user
         */
        public PasswordDialogRunnable(String title, Object lock) {
            //initialize member fields
            this._title = title;
            this._lock = lock;
            //create the password dialog box
            _passwordDialog = new PasswordDialog(title);
        }

        public void run() {
            try {
                //show the dialog box to user
                int returnCode = MEDIATOR.showPasswordDialog(_passwordDialog);
                //set the cancel flag, based upon user action
                if(returnCode == PasswordDialog.CANCELLED)
                    _cancelled = true;
                //notify the threads waiting for this action
                synchronized(_lock){
                    //unset the not-finished flag
                    _notFinished = false;
                    //notify any thread waiting for this event to occur
                    _lock.notifyAll();
                }
            } catch(Exception e) {
                GUIMediator.showInternalError(e);
            }
        }
        
        /**
         * Tells if we have already received input from the user or not.
         * @return true, if we have received input from the user, false
         * otherwise
         */
        public boolean notFinished(){
            return _notFinished;
        }
        
        /**
         * Returns the authentication information input by user
         * @return the authentication information input by user
         */
        public User getUser(){
            //if cancelled
            if(_cancelled)
                return new User("","");
            else
            //get information from the dialog box and return
            return new User(_passwordDialog.getUsername(),
                _passwordDialog.getPassword());
        }
    }

    

	/**
	 * this class handles error callbacks.
	 */
    private class Error implements Runnable
    {
        private int message;
        private Throwable problem;
       
       /** Could not establish a listening port. */
        public static final int PORT_ERROR = 0;

        /** Security error accepting incoming connection.  
            (Should never happen.) */        
        public static final int SOCKET_ERROR = 1;

        /** Internal error. */
        public static final int INTERNAL_ERROR = 2;

        /** 
         * Internal error caused by an assertion failure.
         */
        public static final int ASSERT_ERROR = 3;

        public Error( int message, Throwable problem ) {
            this.message = message;
            this.problem = problem;
        }

		private Error( Throwable problem ) {
			this.problem = problem;
		}
		
        public void run() {
			String msgKey = null;
			switch(message)
			{
			case PORT_ERROR:
				msgKey = "ERROR_PORT";
				break;
			case SOCKET_ERROR:
				msgKey = "ERROR_INCOMING_CONNECTIONS";
				break;
			case INTERNAL_ERROR:
				msgKey = "ERROR_INTERNAL";
				break;
			}
			
			if(msgKey != null && problem == null) {
				MEDIATOR.showError(msgKey);
			}
			else if(msgKey == null) {
				MEDIATOR.showInternalError(problem);
			}
			else if(msgKey != null && problem != null) {
				MEDIATOR.showInternalError(msgKey, problem);
			}
		}
    }
}



