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



  private RecoActionInterface _controller;


  public MainWin(RecoActionInterface action,
                 String title,
                 Document helloModel,
                 Document addrModel,
                 Document domainModel,
                 Document preflevelModel,
                 Document xpreflevelModel,
                 Document sourceModel,
                 Document xsourceModel,
                 Document sourcePreflevelModel,
                 Document xsourcePreflevelModel,
                 Document artistModel,
                 Document songModel)

  {
    super(title + ":Reco Tester");
    _controller = action;
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);    


    _tabber = new JTabbedPane();
    Component query = initQueryPanel(helloModel,
                                     addrModel,
                                     domainModel,
                                     preflevelModel,
                                     xpreflevelModel,
                                     sourceModel,
                                     xsourceModel,
                                     sourcePreflevelModel,
                                     xsourcePreflevelModel);

    _tabber.addTab("Query", null, query, "Send a query");
    
    Component bcast = initBcastPanel(helloModel, 
                                     domainModel,
                                     preflevelModel,
                                     artistModel,
                                     songModel);

    _tabber.addTab("B'Cast", null, bcast, "Send a broadcast");

    _tabber.setSelectedIndex(0);

    getContentPane().add(_tabber, BorderLayout.CENTER);

    pack();
    setVisible(true);
  }


  private Component initQueryPanel(Document helloModel,
                                   Document addrModel,
                                   Document domainModel,
                                   Document preflevelModel,
                                   Document xpreflevelModel,
                                   Document sourceModel,
                                   Document xsourceModel,
                                   Document sourcePreflevelModel,
                                   Document xsourcePreflevelModel)
  {
    JPanel p = new JPanel();
    
    GridBagLayout gridbag = new GridBagLayout();
    GridBagConstraints c = new GridBagConstraints();
    p.setLayout(gridbag);

    JLabel[] labels = 
      {
        new JLabel("My Nym: "),
        new JLabel("Target: "),
        new JLabel("Domain: "),
        new JLabel("Preflevel: "),
        new JLabel("XPreflevel: "),

        new JLabel("Source: "),
        new JLabel("XSource: "),
        new JLabel("Source-Preflevel: "),
        new JLabel("XSource-Preflevel: "),        
      };

    JTextField[] textFields = 
      {
        new JTextField(helloModel, null, 10),
        new JTextField(addrModel, null, 10),
        new JTextField(domainModel, null, 10),
        new JTextField(preflevelModel, null, 3),
        new JTextField(xpreflevelModel, null, 3),

        new JTextField(sourceModel, null, 10),
        new JTextField(xsourceModel, null, 10),
        new JTextField(sourcePreflevelModel, null, 10),
        new JTextField(xsourcePreflevelModel, null, 10),
      };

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


  private Component initBcastPanel(Document helloModel, 
                                   Document domainModel,
                                   Document prefModel,
                                   Document artistModel,
                                   Document songModel) 
  {
    JPanel p = new JPanel();

    GridBagLayout gridbag = new GridBagLayout();
    GridBagConstraints c = new GridBagConstraints();
    p.setLayout(gridbag);

    JLabel[] labels = 
      {
        new JLabel("My Nym: "),
        new JLabel("Domain: "),
        new JLabel("Pref: "),
        new JLabel("Artist: "),
        new JLabel("Song: ")
      };


    JTextField[] textFields = 
      {
        new JTextField(helloModel, null, 10),
        new JTextField(domainModel, null, 10),
        new JTextField(prefModel, null, 10),
        new JTextField(artistModel, null, 10),
        new JTextField(songModel, null, 10)
      };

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
