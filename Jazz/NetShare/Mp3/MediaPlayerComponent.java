package Jazz.NetShare.Mp3;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import Jazz.NetShare.*;

import com.sun.java.util.collections.LinkedList;
import com.limegroup.gnutella.Assert;
import com.limegroup.gnutella.util.CommonUtils;
import com.limegroup.gnutella.SettingsManager;

/** This class sets up JPanel with MediaPlayer on it, and takes care of 
 *  GUI MediaPlayer events.
 */
public final class MediaPlayerComponent 
	implements AudioPlayerListener, RefreshListener {

    /** Actually plays the mp3 files.
     */
    private static AudioPlayer myPlayer;

    /** Displays the progress of the playing file, in addition to the name.
     */
    private JProgressBar myProgressBar;

    /** PlayList interface instance.
     */
    private static PlayListGUI myPlayList;

    /** Plays the latest file in its Queue */
    private static PlayThread myPlayThread = null;

    private File myCurrentPlayingFile = null;

    /** used to display a portion of the file in the progress bar.
     */
    private int currBeginIndex = -1;
    private static final int STRING_SIZE_TO_SHOW = 24;

    private static int lastButtonPressed = -1;
    private static final int PLAY_BUTTON  = 0;
    private static final int PAUSE_BUTTON = 1;
    private static final int STOP_BUTTON  = 2;

    private static MediaPlayerComponent myInstance;

    private JPanel myMediaPanel = null;

    /*
     * Timer started upon startup (setting player visible)
     * and shut down when a file is finally played
     * fires continuous events to update display string in player
     * Timers also coalesc events by default, delays pending events when 
     * app is busy
     */
    private final String INITIAL_DISPLAY_STRING = 
    	GUIMediator.getStringResource("MEDIA_PLAYER_DEFAULT_STRING");   
    	
    /**
     * Variable for the name of the current file being played.
     */
    private String currentFileName;     
    /**
     * Lock for access to the above String.
     */
    private Object cfnLock = new Object();
        

    /** 
	 * Class that listens on components that wish
     * to play audio files.
	 */
    private class PlayListener implements ActionListener {
        public void actionPerformed(ActionEvent ae) {
			try {
				lastButtonPressed = PLAY_BUTTON;
				if (myPlayer.getStatus() == AudioPlayer.STATUS_PAUSED)
					playPressedAndPaused();
				else {
					if (myPlayer.getStatus() == AudioPlayer.STATUS_STOPPED)
						myPlayThread.addFileToPlay(myPlayList.getFileToPlay());
					else if ((myPlayer.getStatus() == AudioPlayer.STATUS_PLAYING) &&
							 (myPlayList.songIsSelected()))
						skipSong();
				}
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}					
        }
    }



    /** 
	 * class that listens on components that wish
     * to stop audio files....
	 */
    private class StopListener implements ActionListener {
        public void actionPerformed(ActionEvent ae) {
			try {
				lastButtonPressed = STOP_BUTTON;
				stopSong();
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}					            
        }
    }

    /** class that handles asking for next audio file to be played.
     */
    private class NextListener implements ActionListener {
        public void actionPerformed(ActionEvent ae) {
			try {
				if (myPlayer.getStatus() != AudioPlayer.STATUS_STOPPED) {
					if (myPlayer.getStatus() == AudioPlayer.STATUS_PAUSED)
						myPlayer.unpause();
					skipSong();
				}
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}					
        }
    }


    /** class that handles asking for previous audio file to be played.
     */
    private class BackListener implements ActionListener {
        public void actionPerformed(ActionEvent ae) {
			try {
				if (myPlayer.getStatus() != AudioPlayer.STATUS_STOPPED) {
					myPlayList.setBackwardsMode();
					if (myPlayer.getStatus() == AudioPlayer.STATUS_PAUSED)
						myPlayer.unpause();
					skipSong();
				}
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}
        }
    }


    /** 
	 * class that listens on components that wish
     * to pause audio files....
	 */
    private class PauseListener implements ActionListener {
        public void actionPerformed(ActionEvent ae) {
			try {
				pauseSong();
			} catch(Exception e) {
				GUIMediator.showInternalError(e);
			}
        }
    }


    int iterations = 0;
    private class SeekChangeListener implements ChangeListener {
        public void stateChanged(ChangeEvent ce) { 
        } 
    }

    
    /** Used to buffer up play requests and not start the player
     *  unless absolutely necessary.
     */
    private class PlayThread extends Thread {

        private LinkedList list = new LinkedList();
        private Object lock = new Object();

        private boolean shouldRun = true;
        private void shutdown() {
            shouldRun = false;
        }

        public void run() {
            debug("PlayThread.run(): entered.");
            while (shouldRun) {
                // wait for a file
                synchronized (lock) {
                    if (list.isEmpty()) {
                        try {
                            debug("PlayThread.run(): waiting for a file.");
                            lock.wait();
                            debug("PlayThread.run(): woken up.");
                        }
                        catch (InterruptedException ignored) {}
                    }
                }
                
                Assert.that(!list.isEmpty());

                debug("PlayThread.run(): myPlayer.getStatus() = " +
                      myPlayer.getStatus());
                // if the player is ready....
                if (myPlayer.getStatus() == AudioPlayer.STATUS_STOPPED) {
                    // get the latest file
                    File playFile = null;
                    while (!list.isEmpty()) {
                        playFile = getFileToPlay();

                        // give the user a few milliseconds to decide whether 
                        // or not to stop pressing the skip button
                        try {
                            if (list.isEmpty())
                                Thread.sleep(250);
                            else
                                Thread.sleep(50);
                        }
                        catch (Exception ignored) {};
                    }
                    
                    debug("PlayThread.run(): playing file " +
                          playFile);
                    // play the latest file
                    myCurrentPlayingFile = playFile;
                    myPlayer.play(playFile);
                }
            }
        }

        public void addFileToPlay(File f) {
            if (f != null) {
                synchronized (lock) {
                    list.addLast(f);
                    lock.notify(); // try to tell someone about it...
                }
            }
        }

        /** ONLY CALL THIS IF THE LIST IS NOT EMPTY ELSE NULL
         *  MAY BE RETURNED!
         */
        private File getFileToPlay() {
            File retFile = null;
            synchronized (lock) {
                retFile = (File) list.removeFirst();                
            }
            return retFile;
        }


    }

    private final boolean debugOn = false;
    public MediaPlayerComponent() {
        // -- IVAR (non-gui) STUFF -- BEGIN

        if(CommonUtils.isMacOSX()) {
        	myPlayer = new QuickTimeAudioPlayer();
        } else {
            myPlayer = new BasicPlayer();
        }
        
        myPlayer.addAudioPlayerListener(this);
        // start this guy
        myPlayThread = new PlayThread();
        myPlayThread.start();

        myInstance = this;
        GUIMediator.addRefreshListener(this);
        // -- IVAR (non-gui) STUFF -- END
    }
    private JPanel constructMediaPanel() {
        JPanel retPanel;
		if (GUIMediator.shouldShowAds()) {
            retPanel = new BoxPanel(BoxPanel.Y_AXIS);
		} 
        else {
            retPanel = new BoxPanel(BoxPanel.X_AXIS);
		}
		//retPanel.setInsets(new Insets(0,0,0,0));
        JPanel buttonPanel = new BoxPanel(BoxPanel.X_AXIS);

        // create buttons
        ImageIcon temp = null;
        int tempWidth = 0, tempHeight = 0;

        // play button
        JButton playButton = new JButton();
        temp = GUIMediator.getImageResource("play_up.gif");
        playButton.setIcon(temp);
        playButton.setHorizontalAlignment(SwingConstants.CENTER);
        playButton.setPressedIcon(GUIMediator.getImageResource("play_dn.gif"));
        playButton.setPreferredSize(new Dimension(temp.getIconWidth(), 
                                                  temp.getIconHeight()));
        playButton.setMargin(new Insets(0,0,0,0));
        tempWidth += temp.getIconWidth()+2;
        tempHeight += temp.getIconHeight()+2;

        // pause button
        JButton pauseButton = new JButton();
        temp = GUIMediator.getImageResource("pause_up.gif");
        pauseButton.setIcon(temp);
        pauseButton.setPressedIcon(GUIMediator.getImageResource("pause_dn.gif"));
        pauseButton.setHorizontalAlignment(SwingConstants.CENTER);
        pauseButton.setPreferredSize(new Dimension(temp.getIconWidth(), 
                                                   temp.getIconHeight()));
        pauseButton.setMargin(new Insets(0,0,0,0));
        tempWidth += temp.getIconWidth()+2;

        // stop button
        JButton stopButton = new JButton();
        temp = GUIMediator.getImageResource("stop_up.gif");
        stopButton.setIcon(temp);
        stopButton.setPressedIcon(GUIMediator.getImageResource("stop_dn.gif"));
        stopButton.setHorizontalAlignment(SwingConstants.CENTER);
        stopButton.setPreferredSize(new Dimension(temp.getIconWidth(), 
                                                  temp.getIconHeight()));
        stopButton.setMargin(new Insets(0,0,0,0));
        tempWidth += temp.getIconWidth()+2;

        // next button
        JButton nextButton = new JButton();
        temp = GUIMediator.getImageResource("forward_up.gif");
        nextButton.setIcon(temp);
        nextButton.setPressedIcon(GUIMediator.getImageResource("forward_dn.gif"));
        nextButton.setHorizontalAlignment(SwingConstants.CENTER);
        nextButton.setPreferredSize(new Dimension(temp.getIconWidth(), 
                                                  temp.getIconHeight()));
        nextButton.setMargin(new Insets(0,0,0,0));
        tempWidth += temp.getIconWidth()+2;


        // next button
        JButton backButton = new JButton();
        temp = GUIMediator.getImageResource("rewind_up.gif");
        backButton.setIcon(temp);
        backButton.setPressedIcon(GUIMediator.getImageResource("rewind_dn.gif"));
        backButton.setHorizontalAlignment(SwingConstants.CENTER);
        backButton.setPreferredSize(new Dimension(temp.getIconWidth(), 
                                                  temp.getIconHeight()));
        backButton.setMargin(new Insets(0,0,0,0));
        tempWidth += temp.getIconWidth()+2;

        // create sliders
        myProgressBar = new SongProgressBar();
        myProgressBar.setMaximumSize(new Dimension(110,15));
        myProgressBar.setPreferredSize(new Dimension(110,15));
        myProgressBar.setString(INITIAL_DISPLAY_STRING);

        // setup buttons
        playButton.addActionListener(new PlayListener());
        pauseButton.addActionListener(new PauseListener());
        stopButton.addActionListener(new StopListener());
        nextButton.addActionListener(new NextListener());
        backButton.addActionListener(new BackListener());

        // setup sliders
		myProgressBar.addChangeListener(new SeekChangeListener());
        updatePBValue(0);
        
        // add everything
        buttonPanel.add(Box.createHorizontalGlue());
        buttonPanel.setMaximumSize(new Dimension(tempWidth,tempHeight));
        buttonPanel.setMinimumSize(new Dimension(tempWidth,tempHeight));
        buttonPanel.add(backButton);
        buttonPanel.add(playButton);
        buttonPanel.add(pauseButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(nextButton);
        buttonPanel.add(Box.createHorizontalGlue());

        retPanel.add(Box.createVerticalGlue());
		if (GUIMediator.shouldShowAds()) {
            retPanel.add(myProgressBar);
            retPanel.add(buttonPanel);
		} 
        else {
            retPanel.add(buttonPanel);
            retPanel.add(myProgressBar);
		}
        retPanel.add(Box.createVerticalGlue());            
        JPanel tempPanel = retPanel;
        retPanel = new BoxPanel(BoxPanel.X_AXIS);
        retPanel.add(Box.createHorizontalGlue());
        retPanel.add(tempPanel);

        myPlayList = PlayListGUI.instance();

        return retPanel;
    }
    private void debug(String out) {
        if (debugOn)
            System.out.println(out);
    }
    public JPanel getMediaPanel() {
        if (myMediaPanel == null)
            myMediaPanel = constructMediaPanel();
        return myMediaPanel;
    }
    /** call this when you want to launch a file to play.
     */
    public static void launchSong(File toPlay) {
        if ((myInstance != null) && (toPlay != null)) {
            switch(myPlayer.getStatus()) {
            case AudioPlayer.STATUS_STOPPED:
                myPlayThread.addFileToPlay(toPlay);
                break;
            case AudioPlayer.STATUS_PLAYING:
                myPlayer.stop();
                myPlayThread.addFileToPlay(toPlay);
                break;
            case AudioPlayer.STATUS_PAUSED:
                myPlayer.stop();
                myPlayThread.addFileToPlay(toPlay);     
                break;
            }
        }
    }
    /**
     * Pauses the currently playing audio file.
     */
    void pauseSong() {
        if (myPlayer.getStatus() == AudioPlayer.STATUS_PAUSED) {
            if (myPlayer.getFrameSeek() != 0){
                myPlayer.stop();
            } 
            else 
                myPlayer.unpause();
        } 
        else 
            myPlayer.pause();
    }
    /**
	 * playComplete
	 * - signifies when an audio file has finished playing
     * Implements one method of BasicPlayerListener Interface.
	 */
	public void playComplete() {
        // complete progress bar
        updatePBValue(myProgressBar.getMaximum());
        updatePBString("");
        
        // update gui appropriately
        if (lastButtonPressed == STOP_BUTTON ||
            !myPlayList.shouldRepeat())
            myPlayList.playComplete(true);
        else
            myPlayList.playComplete(false);

        // if you should continue....
        if (myPlayList.shouldRepeat() && 
            (lastButtonPressed != STOP_BUTTON)) {
            myPlayThread.addFileToPlay(myPlayList.getFileToPlay());
        }      
    }
    /** 
     * method that starts playing the (first of)
     * selected audio file(s).
     */
    private void playPressedAndPaused() {        
        // take appropriate action
        if (myPlayer.getStatus() == AudioPlayer.STATUS_PAUSED) {
            // player was paused, play from current
            // audio file location
            if (myPlayer.getFrameSeek() != 0) {
            } 
            else 
                myPlayer.unpause();					
        } /* if */        
    }
    /**
	 * setUpSeek
	 *
	 * - called before playing a audio file
	 * - gets the size of the audio file in frames
	 * - sets the maximum slider value
     * Implements one method of AudioPlayerListener Interface.
	 *
	 */
	public void setUpSeek(int lengthInFrames){
		// try-catch block only for catching any errors that may be 
		// occuring
		try {
			// set slider max to audio file length
			updatePBValue(0);
			updatePBMaximum(lengthInFrames);
            // others may need access to this badboy....
            synchronized (cfnLock) {
                currentFileName = myCurrentPlayingFile.getName();
                if(currentFileName.length() > STRING_SIZE_TO_SHOW) {
                    currentFileName = currentFileName + " *** " + 
                    currentFileName + " *** ";
                }
            }
			updatePBString(currentFileName);
			currBeginIndex = -5;
		} catch(Exception e) {
			GUIMediator.showInternalError(e);
		}
	}

    void skipSong() {
        if (myPlayer.getStatus() == AudioPlayer.STATUS_PLAYING &&
            myPlayList.shouldRepeat()) {
            // player was playing, stop current audio file....
            myPlayer.stop();
        }
    }
    /** call this when a audio file in the PlayList has been doubleclicked.
     */
    public static void songDoubleClicked() {
        if (myInstance == null) 
            return;

        switch(myPlayer.getStatus()) {
        case AudioPlayer.STATUS_STOPPED:
            lastButtonPressed = PLAY_BUTTON;
            myPlayThread.addFileToPlay(myPlayList.getFileToPlay());
            break;
        case AudioPlayer.STATUS_PLAYING:
            if (!myPlayList.shouldRepeat()) {
                myPlayer.stop();
                myPlayThread.addFileToPlay(myPlayList.getFileToPlay());
            }
            else
                myInstance.skipSong();
            break;
        case AudioPlayer.STATUS_PAUSED:
            if (!myPlayList.shouldRepeat()) {
                myPlayer.stop();
                myPlayThread.addFileToPlay(myPlayList.getFileToPlay());     
            }
            else {
                myPlayer.stop();
                myInstance.skipSong();
            }                    
            break;
        }
    }
    
    /**
     * Stops the currently playing audio file.
     */
    void stopSong() {
        myPlayer.stop();
    }
    
    /** always modify myProgressBar on the swing thread...
     */
    private void updatePBMaximum(final int update) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                myProgressBar.setMaximum(update);
            }
        });
    }
    
    /** always modify myProgressBar on the swing thread...
     */
    private void updatePBString(final String update) {
	    if (update == null) { new Throwable().printStackTrace();
			//return;
		}
	    
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                myProgressBar.setString(update);
            }
        });
    }
    /** always modify myProgressBar on the swing thread...
     */
    private void updatePBValue(final int update) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                myProgressBar.setValue(update);
            }
        });
    }
    
	public void updateAudioPosition(int value) {
        updatePBValue(value);
        
        synchronized (cfnLock) {
            if(currentFileName == null) return;
            if(currentFileName.length() <= STRING_SIZE_TO_SHOW) return;
            currBeginIndex = currBeginIndex + 5;
            if((currBeginIndex + STRING_SIZE_TO_SHOW) > 
               currentFileName.length()){
                currBeginIndex = currBeginIndex - (currentFileName.length()/2);
            }
            updatePBString(currentFileName.substring(currBeginIndex, 
                                                     currBeginIndex+
                                                     STRING_SIZE_TO_SHOW));
        }
    }
    
    public void refresh() {
    	myPlayer.refresh();
    }
 	

	
	// unit test for testing the string scrolling in the scroll bar
	// this exits after the first error encountered
	public static void main(String[] args) {
		MediaPlayerComponent mpc = new MediaPlayerComponent();

		// call to get around lazy instantiation
		mpc.getMediaPanel();
        String testName = "";
		
		// test strings of all lengths from 0 up to the specified limit
		for(int r=0; r<400; r++) {
			testName = testName + "1";
			mpc.myCurrentPlayingFile = new File(testName);
			mpc.setUpSeek(0);
			for(int i=0; i<400; i++) {
				try {
					// note that we don't care about the value we send it
					// for this test, as this does not affect the string
					// scrolling
					mpc.updateAudioPosition(0);
				} catch(Exception e) {
					System.out.println("TEST FAILED: ");
					System.out.println(testName);
					System.out.println("STRING LENGTH: "+testName.length());
					System.out.println("INDEX: "+mpc.currBeginIndex); 
					System.out.println("CALL #: "+i); 
					e.printStackTrace();

					// exit after the first failure
					System.exit(0);
				}
			}
			System.out.println("TEST PASSED: "+testName);
		}
		System.out.println("ALL TESTS PASSED");
		System.exit(0);
		  
	}
}
