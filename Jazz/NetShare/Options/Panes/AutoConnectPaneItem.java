package Jazz.NetShare.Options.Panes;

import Jazz.NetShare.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.event.*;
import java.io.*;
import com.sun.java.util.collections.*;

/**
 * This class defines the panel in the options window that allows the user
 * to add and remove hosts to automatically connect to on startup.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class AutoConnectPaneItem extends AbstractPaneItem {

	/**
	 * Constant handle to the <tt>StandardListEditor</tt> that adds and removes
	 * remove hosts to aumotically connect to.
	 */
	private final StandardListEditor HOST_LIST = 
		new StandardListEditor("OPTIONS_AUTO_CONNECT_INPUT_FIELD_LABEL");

	public AutoConnectPaneItem(final String key) {
		super(key);
		add(HOST_LIST.getComponent());
	}

	public void initOptions() {
		Vector data = new Vector();
		String[] hosts = SETTINGS.getQuickConnectHosts();
		for (int i=0; i<hosts.length; i++) 
			data.add(hosts[i]);
		HOST_LIST.setListData(data);
	}

	public void applyOptions() throws IOException {
		//SETTINGS.setQuickConnectHosts(HOST_LIST.getDataAsStringArray());
	}
}
