package Jazz.NetShare.Download;

import com.limegroup.gnutella.gui.*;
import com.limegroup.gnutella.*;
import java.text.*;
import com.sun.java.util.collections.*;

/**
 * This class handles all of the data for a single download, representing
 * one "line" in the download window.  It continually updates the 
 * displayed data for the download from the contained <tt>Downloader</tt>
 * instance.
 */
final class DownloadDataLine {

	/**
	 * Constant for the <tt>Downloader</tt> instance for this download.
	 */
	private final Downloader DOWNLOADER;

	/**
	 * Constant for the class that contains the size of the downloading
	 * file.
	 */
	private final SizeHolder SIZE;

	/**
	 * Constant for the class that maintains data for the progress of the
	 * download.
	 */
	private final ProgressBarHolder PROGRESS = new ProgressBarHolder();


	/**
	 * Constant for the "queued" download state.
	 */
	private static final String QUEUED_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_QUEUED");

	/**
	 * Constant for the "connecting" download state.
	 */
	private static final String CONNECTING_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_CONNECTING");

	/**
	 * Constant for the beginning part of the string for the "waiting" 
	 * download state.
	 */
	private static final String WAITING_STATE_START = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_WAITING_START");

	/**
	 * Constant for the middle part of the string for the "waiting" 
	 * download state.
	 */
	private static final String WAITING_STATE_MIDDLE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_WAITING_MIDDLE");

	/**
	 * Constant for the last part of the string for the "waiting" 
	 * download state.
	 */
	private static final String WAITING_STATE_END = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_WAITING_END");

	/**
	 * Constant for the "complete" download state.
	 */
	private static final String COMPLETE_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_COMPLETE");

	/**
	 * Constant for the "aborted" download state.
	 */
	private static final String ABORTED_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_ABORTED");

	/**
	 * Constant for the "failed" download state.
	 */
	private static final String FAILED_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_FAILED");

	/**
	 * Constant for the "downloading" download state.
	 */
	private static final String DOWNLOADING_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_DOWNLOADING");

  	/**
	 * Constant for the "Could Not Move to Library" download state.
	 */
	private static final String LIBRARY_MOVE_FAILED_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_LIBRARY_MOVE_FAILED");

  	/**
	 * Constant for the "Corrupt File" download state.
	 */
	private static final String CORRUPT_FILE_STATE = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_CORRUPT_FILE");

  	/**
	 * Constant for the "Waiting for Results" download state.
	 */
	private static final String REQUERY_WAITING_STATE_START = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_WAITING_FOR_REQUERY_START");

  	/**
	 * Constant for the "Waiting for Results" download state.
	 */
	private static final String REQUERY_WAITING_STATE_END = 
		GUIMediator.getStringResource("DOWNLOAD_STATUS_WAITING_FOR_REQUERY_END");


	/**
	 * Variable for the name of the file being downloaded.
	 */
	private String _fileName;

	/**
	 * Variable for the status of the download.
	 */
	private String _status;

	/**
	 * Variable for the speed of the download.
	 */
	private String _speed;
	
	/**
	 * Variable for the amount of the file that has been read.
	 */
	private int _amountRead = 0;

	/**
	 * Variable for whether or not the download has completed.
	 * This is needed to avoid unnecessary calls to update the library. 
	 */
	private boolean _completed = false;

	/**
	 * <tt>Boolean</tt> for whether or not chat is enabled.
	 */
	private Boolean _chatEnabled;

	/**
	 * <tt>Boolean</tt> for whether or not browse is enabled.
	 */
	private Boolean _browseEnabled;

	/**
	 * Stores the current state of this download, as of the last update.
	 * This is the state the everything should work off of to avoid the
	 * <tt>Downloader</tt> instance being in a different state than
	 * this data line.
	 */
	private int _state;

	/**
	 * The constructor sets all of the initial download data based
	 * on the information accessed through the passed-in 
	 * <tt>Downloader</tt> instance.
	 *
	 * @param downloader the <tt>Downloader</tt> that provides access to
	 *  information about the download
	 */
	DownloadDataLine(Downloader downloader) {
		DOWNLOADER = downloader;
		SIZE = new SizeHolder(DOWNLOADER.getContentLength());
		_fileName  = DOWNLOADER.getFileName();
		if (_fileName==null) //rare case of downloader already closed
			_fileName="";
		_status = "";
		_speed  = "0 KB/s";
		_chatEnabled = new Boolean(DOWNLOADER.hasChatEnabledHost());
        _browseEnabled = new Boolean(DOWNLOADER.hasBrowseEnabledHost());
	}

	/**
	 * Returns the <tt>Object</tt> stored at the specified column in this
	 * line of data.
	 *
	 * @param index the index of the column to retrieve data from
	 * @return the <tt>Object</tt> stored at that index
	 */
	Object getValueAt(int index) {
		switch(index) {
		case 0:
			return _fileName;
		case 1:
			return SIZE;
		case 2:
			return _status;
		case 3:
			return _chatEnabled;
		case 4:
			return PROGRESS;
		case 5:
			return _speed;
		}
		return null;
	}

	/**
	 * Returns the total size in bytes of the file being downloaded.
	 *
	 * @return the total size in bytes of the file being downloaded
	 */
	int getLength() {
		return SIZE.getSize();
	}

	/**
	 * Shuts down this download, breaking the connection with the host being
	 * downloaded from.
	 */
	void shutdown() {
		DOWNLOADER.stop();
	}

	/**
	 * Returns whether or not the <tt>Downloader</tt> for this download
	 * is equal to the one passed in.
	 *
	 * @return <tt>true</tt> if the passed-in downloader is equal to the
	 *  <tt>Downloader</tt> for this download, <tt>false</tt> otherwise
	 */
	boolean containsDownloader(Downloader downloader) {
		return DOWNLOADER.equals(downloader);
	}

	/**
	 * Returns the <tt>Downloader</tt> associated with this download.
	 *
	 * @return the <tt>Downloader</tt> associated with this download
	 */
	Downloader getDownloader() {
		return DOWNLOADER;
	}

	/**
	 * Returns the ip address string of the host we are downloading from.
	 *
	 * @return the ip address string of the host we are downloading from
	 */
	String getIPName() {
		return getHostDescription(DOWNLOADER);
	}

	/**
	 * Returns whether or not the download has completed.
	 *
	 * @return <tt>true</tt> if the download is complete, <tt>false</tt> otherwise
	 */
	boolean isCompleted() {
		return _completed;
	}

	/**
	 * Returns whether or not chat is enabled for this download.
	 *
	 * @return <tt>true</tt> if the host we're downloading from is chattable,
	 *  <tt>false</tt> otherwise
	 */
	boolean getChatEnabled() {
		return _chatEnabled.booleanValue();
	}

	/**
	 * Returns whether or not browse is enabled for this download.
	 *
	 * @return <tt>true</tt> if the host we're downloading from is browsable,
	 *  <tt>false</tt> otherwise
	 */
	boolean getBrowseEnabled() {
		return _browseEnabled.booleanValue();
	}

	/**
	 * Updates all of the data for this download, obtaining fresh information 
	 * from the contained <tt>Downloader</tt> instance.
	 */
	void update() {
		//Names can change now since one download may represent multiple
		//files.  So update it, but only if this hasn't been closed.
		String newFileName = DOWNLOADER.getFileName();
		if (newFileName != null)
			_fileName= newFileName;
		SIZE.setSize(DOWNLOADER.getContentLength());			
		_amountRead = DOWNLOADER.getAmountRead();
		_speed="";
		_chatEnabled = new Boolean(DOWNLOADER.hasChatEnabledHost());
        _browseEnabled = new Boolean(DOWNLOADER.hasBrowseEnabledHost());
		this.updateStatus();
	}


	/**
	 * Updates the status of the download based on the state stored in the
	 * <tt>Downloader</tt> instance for this <tt>DownloadDataLine</tt>.
	 */
	private void updateStatus() {
		int stateTime;     //the time remaining in this state
		String address;    //the IP address of the uploader
		_state = DOWNLOADER.getState();
		switch (_state) {
		case Downloader.QUEUED:
			_status = QUEUED_STATE;
			break;
		case Downloader.CONNECTING:
			_status = CONNECTING_STATE;
			break;
		case Downloader.WAITING_FOR_RETRY:
			stateTime=DOWNLOADER.getRemainingStateTime();
			int retries=DOWNLOADER.getRetriesWaiting();
			_status = WAITING_STATE_START + stateTime + WAITING_STATE_MIDDLE + 
			    retries + WAITING_STATE_END;
			break;
		case Downloader.COMPLETE:
			//Only need to do this once.
			if (! _completed) {
				_completed = true;
				_status = COMPLETE_STATE;
				PROGRESS.setValue(100);
			}
			break;
		case Downloader.ABORTED:
			_status = ABORTED_STATE;
			break;
		case Downloader.GAVE_UP:
			_status = FAILED_STATE;
			break;
		case Downloader.DOWNLOADING:
			address=getHostDescription(DOWNLOADER);
			Assert.that(address!=null, "Null address in downloading state");
			_status = DOWNLOADING_STATE + address;
			double d = (double)_amountRead/(double)SIZE.getSize();;
			int z = (int)(d*100);
			PROGRESS.setValue(z);
			double rate = 0;
            try {
                rate = DOWNLOADER.getMeasuredBandwidth();
            } catch(InsufficientDataException ide) {
                rate = 0;
            }
			//Speed goes negative after switching downloaders.  This
			//is a simple work around.
			if (rate>=0) {
				NumberFormat formatter=new DecimalFormat();
				formatter.setMaximumFractionDigits(1);
				_speed = formatter.format(rate) + " KB/s";
			}
			break;
		case Downloader.COULDNT_MOVE_TO_LIBRARY:
			_status = LIBRARY_MOVE_FAILED_STATE;
			PROGRESS.setValue(100);
			break;
        case Downloader.CORRUPT_FILE:
            _status = CORRUPT_FILE_STATE;
			d = (double)_amountRead/(double)SIZE.getSize();;
            z = (int)(d*100);
			PROGRESS.setValue(z);
            break;
        case Downloader.WAITING_FOR_RESULTS: 
			stateTime=DOWNLOADER.getRemainingStateTime();
           _status = REQUERY_WAITING_STATE_START + stateTime + REQUERY_WAITING_STATE_END;
            break;
		default:
			Assert.that(false,
						"Unknown status "+DOWNLOADER.getState()+" of downloader");
		}            
	}

    /** 
     * Returns a human-readable description of the address(es) from
     * which d is downloading. 
     */
    private static String getHostDescription(Downloader d) {
        int count=0;
        Endpoint last=null;
        for (Iterator iter=d.getHosts(); iter.hasNext(); ) {
            last=(Endpoint)iter.next();
            count++;
        }
        
        if (count==1) {
            Assert.that(last!=null, "Null last"); 
            return last.getHostname();
        } else {
            //Can't list all addreses
            return count + " " + GUIMediator.getStringResource("DOWNLOAD_HOSTS_LABEL");
        }
    }


	/**
	 * Returns whether or not this download is in what is considered an "inActive"
	 * state, such as completeed, aborted, failed, etc.
	 *
	 * @return <tt>true</tt> if this download is in an inactive state, 
	 *  <tt>false</tt> otherwise
	 */
	boolean isInactive() {
		return (_state == Downloader.COMPLETE ||
				_state == Downloader.ABORTED ||
				_state == Downloader.GAVE_UP ||
				_state == Downloader.COULDNT_MOVE_TO_LIBRARY ||
                _state == Downloader.CORRUPT_FILE);
	}

	/**
	 * Returns whether or not the download for this line is currently downloading
	 *
	 * @return <tt>true</tt> if this download is currently downloading, 
	 *  <tt>false</tt> otherwise
	 */
	boolean isDownloading() {
		return _state == Downloader.DOWNLOADING;
	}
}
