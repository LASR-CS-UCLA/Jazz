package Jazz.NetShare;

import com.limegroup.gnutella.util.CommonUtils;
import java.util.ResourceBundle;
import java.util.Locale;
import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.io.*;

/**
 * Manages application resources, including the custom <tt>LookAndFeel</tt>,
 * the locale-specific <tt>String</tt> instances, and any <tt>Icon</tt>
 * instances needed by the application.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
final class ResourceManager {
	
	/**
	 * Instance of this <tt>ResourceManager</tt>, following singleton.
	 */
	private static ResourceManager _instance;

	/**
	 * Constant handle to the custom <tt>LookAndFeel</tt> instance.
	 */
	private final static LookAndFeel LOOK_AND_FEEL = new LimeLookAndFeel();

	/**
	 * The constant name of the native Windows library.
	 */
	private final String WINDOWS_LIBRARY_NAME = "LimeWire20";

	/**
	 * Constant for full name of the windows library.
	 */
	private final String WINDOWS_LIBRARY_FULL_NAME = 
		WINDOWS_LIBRARY_NAME + ".dll";

	/**
	 * Constant name for the ad-engine library.
	 */
	private final String AD_LIBRARY_NAME = "CBanner2";

	/**
	 * Constant for full name of the windows library.
	 */
	private final String AD_LIBRARY_FULL_NAME = 
		AD_LIBRARY_NAME + ".dll";

	/**
	 * Constant name for the browser component library.
	 */
	private final String BROWSER_LIBRARY_NAME = "BrowserPage";

	/**
	 * Constant for full name of the browser component library.
	 */
	private final String BROWSER_LIBRARY_FULL_NAME = 
		BROWSER_LIBRARY_NAME + ".dll";

	/**
	 * Constant for the relative path of the gui directory.
	 */
	private static final String GUI_PATH = 
		"";

	/**
	 * Constant for the relative path of the images directory.
	 */
	private static final String IMAGES_PATH = 
		GUI_PATH + "images/";

	/**
	 * Constant for the relative path of the resources directory.
	 */
	private static final String RESOURCES_PATH = 
		GUI_PATH + "Resources/";

	/**
	 * The <tt>ResourceBundle</tt> instance to use for loading 
	 * locale-specific resources.
	 */
	private static ResourceBundle _resourceBundle;

	/**
	 * Member variable for the loaded <tt>Locale</tt> instance
	 */
	private static Locale _locale;

	/**
	 * Statically initialize necessary resources.
	 */
	static {
		loadResources();
	}

	/**
	 * Load necessary resources in the current locale.
	 */
	public static void loadResources() {
		SettingsManager settings = SettingsManager.instance();
		_locale = new Locale(settings.getLanguage(), 
							 settings.getCountry());

		_resourceBundle =
			//ResourceBundle.getBundle("MessagesBundle",_locale);
			ResourceBundle.getBundle("NetShare",_locale);
	}

	/**
	 * Instance accessor following singleton.
	 */
	static final ResourceManager instance() {
		if (_instance == null)
			_instance = new ResourceManager();
		return _instance;
	}

	/**
	 * Private constructor to ensure that a <tt>ResourceManager</tt> 
	 * cannot be constructed from outside this class.
	 */
	private ResourceManager() {
		GUIMediator.setSplashScreenString(
            GUIMediator.getStringResource("SPLASH_STATUS_RESOURCE_MANAGER"));
		if (CommonUtils.isWindows()) {
			copyResourceFile(WINDOWS_LIBRARY_FULL_NAME);
			loadLibrary(WINDOWS_LIBRARY_NAME);
		}
		if (GUIMediator.shouldShowAds() && CommonUtils.isWindows()) {
			copyResourceFile(AD_LIBRARY_FULL_NAME);
			loadLibrary(AD_LIBRARY_NAME);
			copyResourceFile(BROWSER_LIBRARY_FULL_NAME);
			loadLibrary(BROWSER_LIBRARY_NAME);
		}
		try {
			unpackWarFiles();
		} catch(NullPointerException ioe) {
			// there was an error unpacking the files --
			// nothing we can do
		}
	}

	/**
	 * Returns the custom <tt>LookAndFeel</tt> for the applicaiton.
	 *
	 * @return the custom <tt>LookAndFeel</tt> for the applicaiton
	 */
	final LookAndFeel getLookAndFeel() {
		return LOOK_AND_FEEL;
	}

	/**
	 * Serves as a single point of access for any icons used 
	 * in the program.
	 *
	 * @param IMAGE_NAME the name of the icon to return
	 * @return a new <tt>ImageIcon</tt> instance for the specified file,
	 *  or <tt>null</tt> if the resource could not be loaded	 
	 */
	static final ImageIcon getImageResource(final String IMAGE_NAME) {	
		URL url = ResourceManager.getURL(IMAGES_PATH+IMAGE_NAME);
		if(url == null) {
			return null;
		}
		return new ImageIcon(url);
	}

	/**
	 * Returns the locale-specific String from the resource manager.
	 *
	 * @return an internationalized <tt>String</tt> instance
	 *         corresponding with the <tt>resourceKey</tt>
	 */
	static final String getStringResource(final String resourceKey) {		
		return _resourceBundle.getString(resourceKey);
	}

	/**
	 * Returns a new <tt>URL</tt> instance for the specified file
	 * in the "resources" directory.
	 *
	 * @param FILE_NAME the name of the resource file
	 * @return a new <tt>URL</tt> instance for the desired file, or
	 *  <tt>null</tt> if the <tt>URL</tt> could not be loaded
	 */
	static URL getURLResource(final String FILE_NAME) {
		return ResourceManager.getURL(RESOURCES_PATH+FILE_NAME);
	}

	/**
	 * Returns a new <tt>URL</tt> instance for the resource at the
	 * specified local path.  The path should be the full path within
	 * the jar file, such as: <p>
	 * 
	 * Jazz.NetShare/images/NetShareSymbol.jpg<p>
	 *
	 * @param PATH the path to the resource file within the jar
	 * @return a new <tt>URL</tt> instance for the desired file, or
	 *  <tt>null</tt> if the <tt>URL</tt> could not be loaded
	 */
	private static URL getURL(final String PATH) {
		ClassLoader cl = ResourceManager.class.getClassLoader();
		URL url = null;

		if (cl ==  null) {
			url = ClassLoader.getSystemResource(PATH);
			return url;
		}		
		
		url = cl.getResource(PATH);
		if (url == null) {
			url = ClassLoader.getSystemResource(PATH);
		}		
		return url;
	}

	/**
	 * Returns the <tt>Locale</tt> instance currently in use.
	 *
	 * @return the <tt>Locale</tt> instance currently in use
	 */
	static Locale getLocale() {
		return _locale;
	}

	/**
	 * Copies the specified resource file into the current directory from
	 * the jar file. If the file already exists, no copy is performed.
	 *
	 * @param FILE_NAME the name of the file to copy
	 */
	private final void copyResourceFile(final String FILE_NAME) {

		// return quickly if the dll is already there, no copy necessary
		if( new File(FILE_NAME).exists() ) return;

		ClassLoader cl = getClass().getClassLoader();			
		BufferedInputStream bis = null;
		BufferedOutputStream bos = null;            
		try {
			//load resource using my class loader or system class loader
			//Can happen if Launcher loaded by system class loader
			InputStream is =  cl != null
							  ?  cl.getResource(FILE_NAME).openStream()
							  :  ClassLoader.getSystemResource(FILE_NAME).openStream();
							  
			//buffer the streams to improve I/O performance
			final int bufferSize = 2048;
			bis = new BufferedInputStream(is, bufferSize);
			bos = new BufferedOutputStream(new FileOutputStream(
			    new File(FILE_NAME)), bufferSize);
			byte[] buffer = new byte[bufferSize];
			int c = 0;
			
			do { //read and write in chunks of buffer size until EOF reached
				c = bis.read(buffer, 0, bufferSize);
				bos.write(buffer, 0, c);
			}
			while (c == bufferSize); //(# of bytes read)c will = bufferSize until EOF
			
		} catch(Exception e) {	
			//if there is any error, delete any portion of file that did write
			new File(FILE_NAME).delete();
		} finally {
			try {
				if(bis != null) bis.close();
				if(bos != null) bos.close();
			} catch(IOException ioe) {}	// all we can do is try to close the streams
		} 
	}

	/**
	 * Loads the library specified by the name argument, displaying an 
	 * internal error message to the user if it fails.
	 *
	 * @param LIBRARY_NAME the name of the library to load
	 */
	private void loadLibrary(final String LIBRARY_NAME) {
		try {
			System.loadLibrary(LIBRARY_NAME);
		} catch (UnsatisfiedLinkError ule) {
			GUIMediator.showInternalError(ule);
		}	   
	}
    
	/**
	 * Unpacks any war files in the current directory.
	 */
	static void unpackWarFiles() throws NullPointerException {
		//Unpack any .war files, and put into appropriate dirs.
		File currDir = new File(SettingsManager.instance().getPath());
		String[] warFiles = (currDir).list(
			new FilenameFilter() {
				//the files to be accepted to be returned
				public boolean accept(File dir, String name) {
					return name.endsWith(".war");
				}
			});
		if(warFiles == null) {
			throw new NullPointerException("Error listing directories");
		}
		int z = warFiles.length;
		Expand expand = new Expand();

		expand.setDest("lib"); //the dir into which we will expand
		for (int i = 0; i < z; i++) {
			expand.setSrc(warFiles[i]);
			try {
				expand.execute();
			} catch (IOException ioe) {
			} finally {
				//delete this war file.
				File f = new File(currDir, warFiles[i]);
				f.delete();
			}
		}
	}

	/**
	 * Returns a new <tt>JFileChooser</tt> instance for selecting directories 
	 * and with internationalized strings for the caption and the selection 
	 * button.  If the user is running OS X, the getOSXDirectoryChooser method
	 * should be called over this.
	 *
	 * @return a new <tt>JFileChooser</tt> instance for selecting directories.
	 * @throws <tt>RuntimeException</tt> if this method is called 
	 *  on an OS X system
	 */  
	static JFileChooser getDirectoryChooser() {
	    if(CommonUtils.isMacOSX()) {
	        throw new java.lang.RuntimeException("OS X "+
	            "systems should use the native file chooser");
	    }
	    JFileChooser chooser = 
	        new JFileChooser(CommonUtils.getCurrentDirectory());
	    chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		String title = 
		    GUIMediator.getStringResource("FILE_CHOOSER_DIRECTORY_TITLE");
		chooser.setDialogTitle(title);
		
		String approveButtonText = 
		    GUIMediator.getStringResource("FILE_CHOOSER_DIRECTORY_BUTTON_LABEL");
		chooser.setApproveButtonText(approveButtonText);
		return chooser;
	}
	
	/**
	 * Return the <tt>FileDialog</tt> instance that is a specialized file 
	 * chooser that meets the OS X look and feel for directory choosers.
	 *
	 * @return a <tt>FileDialog</tt> specialized as a directory chooser for
	 *  OS X
	 * @throws <tt>RuntimeException</tt> if this method is called 
	 *  on a non-OS X system
	 */
	static FileDialog getOSXDirectoryChooser() {
	    if(!CommonUtils.isMacOSX()) {
	        throw new java.lang.RuntimeException("non-OS X "+
	            "systems should use the getDirectoryChooser method");
	    }
	    // return a FileDialog with the "secret" parameter of 3 to select
	    // only directories
	    return new FileDialog(GUIMediator.getAppFrame(), "", 3);
	}
}
