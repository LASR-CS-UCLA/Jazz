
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

public interface Callback {

   public abstract void handleQueryReply( QueryResponse qr );

}



