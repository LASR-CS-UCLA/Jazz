/**
 ** Jaideep Dharap (jaideep@cs.ucla.edu)
 ** Wrapper Registry Class for the XSetRegistry 
 **
 **/

package Jazz.Registry;

import java.io.*;
import java.util.*;
import org.w3c.dom.*;
import ninja.xset.XSetServiceLocal;
import Jazz.Util.Utilities;

/**
 * An implementation of the RegsitryInterface that uses the
 * xset system.
 *
 * <p>
 * Properties used:
 * <ul>
 * <li><tt>XSetRegistryStoreDir</tt>
 * </ul>
 *
 **/
public class XSetRegistry
  extends RegistryInterface
{
  XSetServiceLocal 	x_set_service;

  String hostname = null;
  String path = null;
  final String query = "<?xml version=\"1.0\"?><PRINTCAP><COLOR>YES</COLOR></PRINTCAP>";
  /**
   ** simple constructor that initializes two fields according to 
   ** cmdline arguments
   **/
  public XSetRegistry() {
          init();
  }
  
  private  void test() {
      // AddFiles("/home/jaideep/researchCode/xset2.0/printers");
      simplequery();  
  }

  private boolean simplequery() {
    Vector results;
    try {
      results = x_set_service.Query(query);
      Utilities.debug("Result: "+results.toString());
    } catch (Exception re) {
      re.printStackTrace(System.err);
    }
    return true;
  }
  
  private boolean querytags() {
    Vector results;
    Vector v = new Vector();
    v.addElement("NAME");
    try {
      results = x_set_service.Query(query, v);
      if (results.size() == 0) Utilities.debug("No Matches.");
      else {
	Utilities.debug("Matches:");
	Hashtable ht = (Hashtable) results.elementAt(0);
	String out = (String) ((Vector) ht.get("NAME")).toString();
	Utilities.debug("Match: "+out);
      }
    } catch (Exception re) {
      re.printStackTrace(System.err);
    }
    return true;
  }
  
  public void init() {
    path = Utilities.getProperty("XSetRegistryStoreDir");
    if(path==null)
         Utilities.status("XSetRegistry error: storeDir not specified !");
    x_set_service = new XSetServiceLocal(path);
    //test (); //testing ......
  }

  // Send message method
  public  void addRegistration(String registration) {
       AddDocument(registration); 
  }


  public void getStoreDir() {
     x_set_service.getStoreDir();
  }

  public void AddDocument(String xmlstring) {
     x_set_service.AddDocument(xmlstring);
  }
 
  public void AddFiles(String path)  {
     Utilities.debug("Add files in path = " + path + "  Xsetregistry = " + x_set_service);
     // x_set_service.AddFiles(path);
  }

  public void AddFile(String filename)  {
     x_set_service.AddFile(filename);
  }

  public void ClearAll()  {
     x_set_service.ClearAll();
  }

  public void QuerySE(String xmlQuery) {
     x_set_service.QuerySE(xmlQuery);
  }

  public Vector Query( String query) {
       Vector results;
       results = x_set_service.Query(query);
       return results;
  }

  public Vector Query(String xmlQuery, Vector tagVector) {
     Vector results;
     results = x_set_service.Query(xmlQuery,tagVector);
     return results;
  }

  public void EnumerateTag(String [] pathArray)  {
     x_set_service.EnumerateTag(pathArray);
  }
  
  public void RemoveDocument(Document d)  {
     x_set_service.RemoveDocument(d);
  }

  public void RemoveDocument(String xml)  {
     x_set_service.RemoveDocument(xml);
  }

  public void Checkpoint()  {
     x_set_service.Checkpoint();
  }

  public void ForceSync()  {
     x_set_service.ForceSync();
  }

  public void Shutdown(boolean backup)  {
     x_set_service.Shutdown(backup);
  }

}
