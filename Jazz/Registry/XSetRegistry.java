/**
 ** Jaideep Dharap (jaideep@cs.ucla.edu)
 ** Wrapper Registry Class for the XSetRegistry 
 **
 **/

package Jazz.Registry;

import java.io.*;
import java.util.*;
import ninja.xset.XSetServiceLocal;
import Jazz.Util.Utilities;

/**
 ** A sample client class for the XSet project
 **/
public class XSetRegistry extends RegistryInterface{
  XSetServiceLocal XSetService;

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
      AddFiles("/home/jaideep/researchCode/xset2.0/printers");
      simplequery();  
  }

  private boolean simplequery() {
    Vector results;
    try {
      results = XSetService.Query(query);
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
      results = XSetService.Query(query, v);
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
    XSetService = new XSetServiceLocal(path);
    //test (); //testing ......
  }

  // Send message method
  public  void addRegistration(String registration) {
       AddDocument(registration); 
  }


  public void getStoreDir() {
     XSetService.getStoreDir();
  }

  public void AddDocument(String xmlstring) {
     XSetService.AddDocument(xmlstring);
  }
 
  public void AddFiles(String path)  {
     Utilities.debug("Add files in path = " + path + "  Xsetregistry = " + XSetService);
     XSetService.AddFiles(path);
  }

  public void AddFile(String filename)  {
     XSetService.AddFile(filename);
  }

  public void ClearAll()  {
     XSetService.ClearAll();
  }

  public void QuerySE(String xmlQuery) {
     XSetService.QuerySE(xmlQuery);
  }

  public Vector Query( String query) {
       Vector results;
       results = XSetService.Query(query);
       return results;
  }

  public Vector Query(String xmlQuery, Vector tagVector) {
     Vector results;
     results = XSetService.Query(xmlQuery,tagVector);
     return results;
  }

  public void EnumerateTag(String [] pathArray)  {
     XSetService.EnumerateTag(pathArray);
  }
  
  //public void RemoveDocument(Document d)  {
  //   XSetService.RemoveDocument(d);
  //}

  public void RemoveDocument(String xml)  {
     XSetService.RemoveDocument(xml);
  }

  public void Checkpoint()  {
     XSetService.Checkpoint();
  }

  public void ForceSync()  {
     XSetService.ForceSync();
  }

  public void Shutdown(boolean backup)  {
     XSetService.Shutdown(backup);
  }

}
