package Jazz.Resource.Gift;

import java.net.*;
import java.io.*;
import java.util.StringTokenizer;

public class GiftServer
{
  private Socket listener = null;
  InetAddress address = null;
  PrintWriter output = null;
  BufferedReader in = null;

  /** Start the server.*/
  public GiftServer()
  {
    System.out.println("New GiftServer created...");

    try
    {
	//Initialize the socket and the in/out stream readers
	address = InetAddress.getByName("localhost");
    	listener = new Socket(address,1213,address,1218);
	output = new PrintWriter(listener.getOutputStream());
	in = new BufferedReader(new InputStreamReader(listener.getInputStream()));
    }
    catch(IOException e)
    {
      System.err.println(e); System.exit(1);
    }

    System.out.println("Socket opened on "+listener);
  }

  public String send(String msg)
  {
	System.out.println("Sending " + msg + " to giFT server...");

	//Write message to the output stream
	output.write(msg);
	output.flush();
	
	//The end case of a search on the giFT network returns "ITEM(sessionID);", so search for this string
	int lastIndex = msg.indexOf(")");
	int id = Integer.parseInt(msg.substring(8,lastIndex));
	String endCase = "ITEM(" + msg.substring(8,lastIndex) + ");";
	String sendBack = "";

	try {
		String userInput;
		int stop = 0;

		//While the number of files is less than 10, and the end case hasn't been reached, loop
		while (stop < 10 && (userInput = in.readLine()) != null && userInput.indexOf(endCase) == -1) {

			//If this specific string has the name of the file being returned, starting with "url"
			if (userInput.indexOf("url(") != -1) {
				
				//Record the string and id into one long string to return
				//sendBack = sendBack + userInput + " " + id + " ";
				stop++;
			}
				sendBack = sendBack + userInput + " ";
				//System.out.println(userInput);
			
		}
	} catch(IOException e) { System.out.println(e); }

	//Send back the string containing the 10 files and id numbers
	return sendBack;
  }

  public void connect(String msg)
  {
	System.out.println("Connecting to Gift Server...");

	//Output the connect message to the stream
	output.write(msg);
	output.flush();

	try {
		char userInput;

		//The end of the connect message from the server ends with a ';', so check for it
		while ((userInput = (char)in.read()) != ';') {
			System.out.print(userInput);
		}
		System.out.println("\n");
	} catch(IOException e) { System.out.println(e); }
  }

  public void close()
  {
	try {
		listener.close();
		in.close();
		output.close();
	} catch (IOException e) { System.out.println(e); }

	return;
  }
}
