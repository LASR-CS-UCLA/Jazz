// Jaideep Dharap (jaideep@cs.ucla.edu)
// Bluetooth Network Interface class for the Jazz Architecture

// Class to represent IP network to Jazz
// Functionality - TBW

package Jazz.Network.Bluetooth;
import java.util.*;
import java.io.*;
import java.net.*;
import java.net.*;

import javax.bluetooth.*;
import javax.obex.*;
import javax.microedition.io.*;

import Jazz.Util.*;
import Jazz.Message.Message;
import Jazz.Network.*;

public class BluetoothNetworkInterface extends Jazz.Network.NetworkInterface implements DiscoveryListener{
  String userName;
    /**
     * The DiscoveryAgent for the local Bluetooth device.
     */
    private DiscoveryAgent agent;

    /**
     * The device for the local Bluetooth device.
     */
    LocalDevice local=null;

    /**
     * The max number of service searches that can occur at any one time.
     */
    private int maxServiceSearches = 0;

    /**
     * The number of service searches that are presently in progress.
     */
    private int serviceSearchCount;

    /**
     * Keeps track of the transaction IDs returned from searchServices.
     */
    private int transactionID[];

    /**
     * The service record to a jazz service that can print the message
     * provided at the command line.
     */
    private ServiceRecord record;
    private ServiceRecord clusterHead;
    private String clusterHeadURL;

    /**
     * Keeps track of the devices found during an inquiry.
     */
    private Vector deviceList;

    /**
     * Bluetooth Specifications
     */
    private BluetoothSpecifications btSpecs;

  // Initializer function 
  // Sets port number on which the channel should be opened 
  public void init(String userClass){
        Utilities.status("BlueTooth Init : " + userName );
        /*
         * Set up our side of the Peer point
         */
         setupAsClusterPeer(CLUSTER_PEER);
        /*
         * Retrieve the DiscoveryAgent object that allows us to perform device
         * and service discovery.
         */
        agent = local.getDiscoveryAgent();

        /*
         * Retrieve the max number of concurrent service searches that can
         * exist at any one time.
         */
        transactionID = new int[maxServiceSearches];

        // Initialize the transaction list
        for (int i = 0; i < maxServiceSearches; i++) {
            transactionID[i] = -1;
        }
        record = null;
        deviceList = new Vector();
  }

  /// Clean up after the sockets
  public void finalize()
  {
  }
 
  // Generic send message method
  // accepts message in byte array form and destination address and port pair 
  public void sendMessage(byte []data, String netAddr, String secondAddr) {
        L2CAPConnection con = null;
        int index = 0;
        byte[] temp = null;

        try {
            /*
             * Create a connection to the server
             */
            con = (L2CAPConnection)Connector.open(netAddr);

            /*
             * Determine the maximum amount of data I can send to the server.
             */
            int MaxOutBufSize = con.getTransmitMTU();
            temp = new byte[MaxOutBufSize];

            /*
             * Send as many packets as are needed to send the data
             */

            while (index < data.length) {

                /*
                 * Determine if this is the last packet to send or if there
                 * will be additional packets
                 */
                if ((data.length - index) < MaxOutBufSize) {
                    temp = new byte[data.length - index];
                    System.arraycopy(data, index, temp, 0, data.length - index);                } else {
                    temp = new byte[MaxOutBufSize];
                    System.arraycopy(data, index, temp, 0, MaxOutBufSize);
                }

                con.send(temp);

                index += MaxOutBufSize;
            }
            /*
             * Close the connection to the server
             */
            con.close();
        } catch (BluetoothConnectionException e) {
            System.out.println("Failed to print message");
            System.out.println("\tBluetoothConnectionException: " + e.getMessage());
            System.out.println("\tStatus: " + e.getStatus());
        } catch (IOException e) {
            System.out.println("Failed to print message");
            System.out.println("\tIOException: " + e.getMessage());
        }

        Utilities.status("BlueTooth sendMessage : " + netAddr + ":" + secondAddr + "--  " + data );
    
  }

  // Send message method - used Class Jazz.Message.Message
  // accepts message in byte array form and destination address and port pair 
  public void sendMessage( Message msg) {
    Utilities.status("BlueTooth sendMessage : " + msg.toString());
  }

  // Generic receive message method
  // returns message in byte array form 
  public byte [] receiveMessage() {
    byte []message=null;
    Utilities.status("BlueTooth receiveMessage : ");
    return message;
  }

  // convert address:port pair into bytes
  // netString is in string format
  //     for e.g. "sacajawea.cs.ucla.edu:9000"

  public byte[] getAddressBytes(String netString){
    byte []address=null;
    Utilities.status("BlueTooth getAddressBytes: ");
    return address; 
  }

  public byte[] getAddressBytes(){
    byte []address=null;
    Utilities.status("BlueTooth getAddressBytes: localhost");
    return address; 
  }

  public String getAddressString(){
     String address= new String ("localhost");
     Utilities.status("BlueTooth getAddressBytes: localhost");
     return address; 
  }
  
  public void detectNetworkPeers(){
    findJazzService(-1);
  }

  public void detectClusterHead(){
    clusterHead = findJazzService(CLUSTER_HEAD);
    clusterHeadURL = clusterHead.getConnectionURL(
                ServiceRecord.NOAUTHENTICATE_NOENCRYPT, false);

  }

  // --------------------------------------------------------------------
  // ********************************************************************
  // These are the javax.bluetooth.DiscoveryListener interface methods  
  // ********************************************************************
  // --------------------------------------------------------------------

  /*  Called when a device is found during an inquiry. An inquiry searches 
      for devices that are discoverable. The same device may be returned
      multiple times.
      Parameters:
              btDevice - the device that was found during the inquiry
              cod - the service classes, major device class, and minor 
                    device class of the remote device
  */
  public void deviceDiscovered(RemoteDevice btDevice, DeviceClass cod) {

        System.out.println("Found device = " + btDevice.getBluetoothAddress());

        /*
         * Since service search takes time and we are already forced to
         * complete an inquiry, we will not do a service
         * search on any device that is not an Imaging device.
         * The device class of 0x600 is Imaging as
         * defined in the Bluetooth Assigned Numbers document.
         */
//        if (cod.getMajorDeviceClass() == 0x600) {
            /*
             * Imaging devices could be a display, camera, scanner, or
             * printer. If the imaging device is a printer,
             * then bit 7 should be set from its minor device
             * class according to the Bluetooth Assigned
             * Numbers document.
             */
//            if ((cod.getMinorDeviceClass() & 0x80) != 0) {
                /*
                 * Now we know that it is a printer.  Now we will verify that
                 * it has a rendering service on it.  A rendering service may
                 * allow us to print.  We will have to do a service search to
                 * get more information if a rendering service exists. If this
                 * device has a rendering service then bit 18 will be set in
                 * the major service classes.
                 */
//                if ((cod.getServiceClasses() & 0x40000) != 0) {
                    deviceList.addElement(btDevice);
//                }
//            }
//        }
  }

  /* Called when an inquiry is completed. The discType will be 
     INQUIRY_COMPLETED if the inquiry ended normally or 
     INQUIRY_TERMINATED if the inquiry was canceled by a call 
     to DiscoveryAgent.cancelInquiry(). 
     The discType will be INQUIRY_ERROR if an error occurred while
     processing the inquiry causing the inquiry to end abnormally.
       Parameters:
              discType - the type of request that was completed; 
                         either INQUIRY_COMPLETED, 
                                INQUIRY_TERMINATED, 
                                 or INQUIRY_ERROR 
  
  */ 
  public void inquiryCompleted(int discType) { 
        synchronized (this) {
            try {
                this.notifyAll();
            } catch (Exception e) {
            }
        }
  } 

  /* Called when service(s) are found during a service search.
     Parameters:
             transID - the transaction ID of the service search that 
                       is posting the result
             service - a list of services found during the search request
  */
  public void servicesDiscovered(int transID, ServiceRecord[] servRecord) {
        /*
         * If this is the first record found, then store this record
         * and cancel the remaining searches.
         */
        if (record == null) {
           System.out.println("Found a service " + transID);
           System.out.println("Length of array = " + servRecord.length);
           if (servRecord[0] == null) {
               System.out.println("The service record is null");
           }
           record = servRecord[0];
           System.out.println("After this");
           if (record == null) {
               System.out.println("THe Seocnd try was null");
           }
           /*
            * Cancel all the service searches that are presently
            * being performed.
           */
           for (int i = 0; i < transactionID.length; i++) {
                if (transactionID[i] != -1) {
                     System.out.println(agent.cancelServiceSearch(transactionID[i]));
                }
            }
        }
  }
 
  /* Called when a service search is completed or was terminated because of 
     an error. 
     Legal status values in the respCode argument include
       SERVICE_SEARCH_COMPLETED, 
       SERVICE_SEARCH_TERMINATED, 
       SERVICE_SEARCH_ERROR, 
       SERVICE_SEARCH_NO_RECORDS and
       SERVICE_SEARCH_DEVICE_NOT_REACHABLE. 
     The following table describes when each respCode will be used: 
     Parameters:
            transID - the transaction ID identifying the request which 
                      initiated the service search
            respCode - the response code that indicates the status of 
                       the transaction
  */
  public void serviceSearchCompleted(int transID, int respCode) {

       System.out.println("serviceSearchCompleted(" + transID + ", " + respCode + ")");

       /*
        * Removes the transaction ID from the transaction table.
        */
        removeFromTransactionTable(transID);
        serviceSearchCount--;
        synchronized (this) {
            this.notifyAll();
        }
  }
  

    /**
     * Adds the transaction table with the transaction ID provided.
     *
     * @param trans the transaction ID to add to the table
     */
    private void addToTransactionTable(int trans) {
        for (int i = 0; i < transactionID.length; i++) {
            if (transactionID[i] == -1) {
                transactionID[i] = trans;
                return;
            }
        }
    }

    /**
     * Removes the transaction from the transaction ID table.
     *
     * @param trans the transaction ID to delete from the table
     */
    private void removeFromTransactionTable(int trans) {
        for (int i = 0; i < transactionID.length; i++) {
            if (transactionID[i] == trans) {
                transactionID[i] = -1;
                return;
            }
        }
    }
  
    /**
     * Completes a service search on each remote device in the list until all
     * devices are searched or until a Jazz Service is found 
     *
     * @param devList the list of remote Bluetooth devices to search
     *        serviceType = -1 if searching all services. otherwise specifies
                            0  if PANU_SVCLASS_ID
                            1  if GN_SVCLASS_ID
                            2  if NAP_SVCLASS_ID
     * @return true if a Jazz service is found; otherwise false if
     * no Jazz  service was found on the devList provided
     */
    private boolean searchServices(RemoteDevice[] devList,int serviceType) {
        UUID[] searchList;
        int counter=0;
        if (serviceType < 0 )
           searchList = new UUID[4];
        else 
           searchList = new UUID[2];

        /*
         * Add the UUID for PAN  to make sure that the service record
         * found will support PAN.  This value is defined in the
         * Bluetooth Assigned Numbers document.
         */
         switch(serviceType){
                case -1:
                      searchList[counter++] = new UUID(btSpecs.PANU_SVCLASS_ID);
                      searchList[counter++] = new UUID(btSpecs.NAP_SVCLASS_ID);
                      searchList[counter++] = new UUID(btSpecs.GN_SVCLASS_ID);
                      break;
                case 0:
                      searchList[counter++] = new UUID(btSpecs.PANU_SVCLASS_ID);
                      break;
                case 1:
                      searchList[counter++] = new UUID(btSpecs.GN_SVCLASS_ID);
                      break;
                case 2:
                      searchList[counter++] = new UUID(btSpecs.NAP_SVCLASS_ID);
                      break;
         }
        /*
         * Add the UUID for the Jazz service that we are going to use to
         * the list of UUIDs to search for. (a fictional Jazz service UUID)
         */
        searchList[counter] = new UUID("11111111111111111111111111111111", false);

        /*
         * Start a search on as many devices as the system can support.
         */
        for (int i = 0; i < devList.length; i++) {
                System.out.println("Length = " + devList.length);

            /*
             * If we found a service record for the Jazz service, then
             * we can end the search.
             */
            if (record != null) {
                System.out.println("Record is not null");
                return true;
            }

            try {
                System.out.println("Starting Service Search on " + devList[i].getBluetoothAddress());
                int trans = agent.searchServices(null, searchList, devList[i],
                    this);
                System.out.println("Starting Service Search " + trans);
                addToTransactionTable(trans);
            } catch (BluetoothStateException e) {
                    System.out.println("BluetoothStateException: " + e.getMessage());
                /*
                 * Failed to start the search on this device, try another
                 * device.
                 */
            }

            /*
             * Determine if another search can be started.  If not, wait for
             * a service search to end.
             */
            synchronized (this) {
                serviceSearchCount++;
                    System.out.println("maxServiceSearches = " + maxServiceSearches);
                    System.out.println("serviceSearchCount = " + serviceSearchCount);
                if (serviceSearchCount == maxServiceSearches) {
                    System.out.println("Waiting");
                    try {
                        this.wait();
                    } catch (Exception e) {
                    }
                }
                System.out.println("Done Waiting " + serviceSearchCount);
            }
        }


        /*
         * Wait until all the service searches have completed.
         */
        while (serviceSearchCount > 0) {
            synchronized (this) {
                try {
                    this.wait();
                } catch (Exception e) {
                }
            }
        }

        if (record != null) {
            System.out.println("Record is not null");
            return true;
        } else {
            System.out.println("Record is null");
            return false;
        }
    }


    /**
     * Finds Jazz Services
     *
     * @return the service record of the Jazz Service that was found; null if no
     * Jazz service was found
     */
    public ServiceRecord findJazzService(int serviceType){

        /*
         * If there are any devices that have been found by a recent inquiry,
         * we don't need to spend the time to complete an inquiry.
         */
        RemoteDevice[] devList = agent.retrieveDevices(DiscoveryAgent.CACHED);
        if (devList != null) {
            if (searchServices(devList,serviceType)) {
                return record;
            }
        }

        /*
         * Did not find any Jazz services from the list of cached devices.
         * Will try to find a jazz service in the list of pre-known
         * devices.
         */
        devList = agent.retrieveDevices(DiscoveryAgent.PREKNOWN);
        if (devList != null) {
            if (searchServices(devList,serviceType)) {
                return record;
            }
        }

        /*
         * Did not find a jazz service in the list of pre-known or cached
         * devices.  So start an inquiry to find all devices that could be a
         * jazz service and do a search on those devices.
         */
        /* Start an inquiry to find a jazz service   */
        try {

            agent.startInquiry(DiscoveryAgent.GIAC, this);

            /*
             * Wait until all the devices are found before trying to start the
             * service search.
             */
            synchronized (this) {
                try {
                    this.wait();
                } catch (Exception e) {
                }
            }

        } catch (BluetoothStateException e) {

            System.out.println("Unable to find devices to search");
        }

        if (deviceList.size() > 0) {
        devList = new RemoteDevice[deviceList.size()];
        deviceList.copyInto(devList);
            if (searchServices(devList,serviceType)) {
                return record;
            }
        }

        return null;
    }


    // Set up our side of the peer service.
    
    public void setupAsClusterPeer(int peerType) {
        L2CAPConnectionNotifier server = null;
        String message = "";
        String uuidString=null;
        byte[] data = null;
        int length;

        try {
            local = LocalDevice.getLocalDevice();
            local.setDiscoverable(DiscoveryAgent.GIAC);
        } catch (BluetoothStateException e) {
            System.err.println("Failed to start service");
            System.err.println("BluetoothStateException: " + e.getMessage());
            return;
        }

        try {
                switch(peerType){
                case 0:
                    uuidString = new String(new Long(btSpecs.PANU_SVCLASS_ID).toString());
                    break;
                case 1:
                    uuidString = new String(new Long(btSpecs.NAP_SVCLASS_ID).toString());
                    break;
                case 2:
                    uuidString = new String(new Long(btSpecs.GN_SVCLASS_ID).toString());
                    break;
                }
            server = (L2CAPConnectionNotifier)Connector.open(
                "btl2cap://localhost:" + uuidString);
        } catch (IOException e) {
            System.err.println("Failed to start service");
            System.err.println("IOException: " + e.getMessage());
            return;
        }

        System.out.println("Starting L2CAP Jazz Cluster Peer");

        while (!(message.equals("Stop Server"))) {

            message = "";
            L2CAPConnection conn = null;

            try {
                conn = server.acceptAndOpen();

                length = conn.getReceiveMTU();
                data = new byte[length];

                length = conn.receive(data);

                while (length != -1) {
                    message += new String(data, 0, length);

                    try {
                        length = conn.receive(data);
                    } catch (IOException e) {
                        break;
                    }
                }

                System.out.println(message);

            } catch (IOException e) {
                System.out.println("IOException: " + e.getMessage());
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (IOException e) {
                    }
                }
            }
        }

        try {
            server.close();
        } catch (IOException e) {

        }
    }
} 


