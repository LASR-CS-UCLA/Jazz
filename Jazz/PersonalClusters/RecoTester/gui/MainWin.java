package Jazz.PersonalClusters.RecoTester.gui;

import java.awt.event.*;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

import Jazz.PersonalClusters.RecoTester.RecoActionInterface;


/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class MainWin extends JFrame {

  private JTabbedPane _tabber;
  private RecvWin _recvWin;

  private Document _helloModel;
  private Document _nymModel;
  private Document _preflevelModel;
  private Document _domainModel;

  private RecoActionInterface _controller;


  public MainWin(RecoActionInterface action,
                 Document helloModel,
                 Document nymModel,
                 Document preflevelModel,
                 Document domainModel) 
  {
    super("Reco Tester");
    _controller = action;
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);    

    _domainModel = domainModel;
    _helloModel = helloModel;
    _nymModel = nymModel;
    _preflevelModel = _preflevelModel;

    _tabber = new JTabbedPane();
    Component query = initQueryPanel();
    _tabber.addTab("Query", null, query, "Send a query");
    
    Component bcast = initBcastPanel();
    _tabber.addTab("B'Cast", null, bcast, "Send a broadcast");

    _tabber.setSelectedIndex(0);

    getContentPane().add(_tabber, BorderLayout.CENTER);

    pack();
    setVisible(true);
    System.err.println("mainwin created");
  }


  private Component initQueryPanel() {
    JPanel p = new JPanel();

    JLabel helloLabel = new JLabel("My Nym: ");
    JTextField helloField = new JTextField(_helloModel, null, 10);

    JLabel nymLabel = new JLabel("Nym: ");
    JTextField nymField = new JTextField(_nymModel, null, 10);

    JLabel preflevelLabel = new JLabel("Preflevel: ");
    JTextField preflevelField = new JTextField(_preflevelModel, null, 3);
    
    JLabel domainLabel = new JLabel("Domain: ");
    JTextField domainField = new JTextField(_domainModel, null, 10);
    
    GridBagLayout gridbag = new GridBagLayout();
    GridBagConstraints c = new GridBagConstraints();
    p.setLayout(gridbag);

    JLabel[] labels = 
      {helloLabel,
       nymLabel, 
       preflevelLabel,
       domainLabel};

    JTextField[] textFields = 
      {helloField,
       nymField,
       preflevelField,
       domainField};

    addLabelTextRows(labels, textFields, gridbag, p);

    JButton button = new JButton("send");
    button.addActionListener
      (new ActionListener() {
          public void actionPerformed(ActionEvent e) {
            sendQuery();
          }
        });
        
    p.setBorder
      (BorderFactory.createCompoundBorder
       (BorderFactory.createTitledBorder("Parameters"),
        BorderFactory.createEmptyBorder(5,5,5,5)));

    c.gridwidth = GridBagConstraints.REMAINDER; //last
    c.anchor = GridBagConstraints.EAST;
    c.weightx = 1.0;
    gridbag.setConstraints(button, c);
    p.add(button);
    
    return(p);
  }    


  private Component initBcastPanel() {
    JPanel p = new JPanel();

    JLabel helloLabel = new JLabel("My Nym: ");
    JTextField helloField = new JTextField(_helloModel, null, 10);

    JLabel domainLabel = new JLabel("Domain: ");
    JTextField domainField = new JTextField(_domainModel, null, 10);

    GridBagLayout gridbag = new GridBagLayout();
    GridBagConstraints c = new GridBagConstraints();
    p.setLayout(gridbag);

    JLabel[] labels = 
      {helloLabel,
       domainLabel};

    JTextField[] textFields = 
      {helloField,
       domainField};

    addLabelTextRows(labels, textFields, gridbag, p);

    JButton button = new JButton("send");
    button.addActionListener
      (new ActionListener() {
          public void actionPerformed(ActionEvent e) {
            sendBcast();
          }
        });
        
    p.setBorder
      (BorderFactory.createCompoundBorder
       (BorderFactory.createTitledBorder("Parameters"),
        BorderFactory.createEmptyBorder(5,5,5,5)));

    c.gridwidth = GridBagConstraints.REMAINDER; //last
    c.anchor = GridBagConstraints.EAST;
    c.weightx = 1.0;
    gridbag.setConstraints(button, c);
    p.add(button);
    
    return(p);    
  }



  /*
   * Copied from swing tutorial at Sun's site.
   */
  private void addLabelTextRows(JLabel[] labels,
                                JTextField[] textFields,
                                GridBagLayout gridbag,
                                Container container) 
    {
      
      GridBagConstraints c = new GridBagConstraints();
      c.anchor = GridBagConstraints.EAST;
      int numLabels = labels.length;
      
      for (int i = 0; i < numLabels; i++) {
        c.gridwidth = GridBagConstraints.RELATIVE; //next-to-last
        c.fill = GridBagConstraints.NONE;      //reset to default
        c.weightx = 0.0;                       //reset to default
        gridbag.setConstraints(labels[i], c);
        container.add(labels[i]);
        
        c.gridwidth = GridBagConstraints.REMAINDER;     //end row
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        gridbag.setConstraints(textFields[i], c);
        container.add(textFields[i]);
      }
    }



  private void sendQuery() {
    _controller.performSendQuery();
  }


  private void sendBcast() {
    _controller.performSendBroadcast();
  }


}
