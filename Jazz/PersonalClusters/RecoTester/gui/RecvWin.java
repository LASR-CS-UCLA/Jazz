package Jazz.PersonalClusters.RecoTester.gui;


import javax.swing.*;
import javax.swing.text.*;
import java.awt.BorderLayout;
import java.awt.Color;


import Jazz.PersonalClusters.RecoTester.RecoActionInterface;




/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class RecvWin extends JFrame {


  private JScrollPane _scrollPane;
  private JTextArea _text;
  private RecoActionInterface _controller;


  public RecvWin(RecoActionInterface action, Document model) {
    super("Received Data");
    _controller = action;
    setDefaultCloseOperation(HIDE_ON_CLOSE);    

    _text = new JTextArea(model);
    _text.setLineWrap(false);

    _scrollPane = new JScrollPane(_text);
    _scrollPane.setVerticalScrollBarPolicy
      (JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

    getContentPane().add(_scrollPane, BorderLayout.CENTER);

    pack();
    setVisible(true);
  }

}

