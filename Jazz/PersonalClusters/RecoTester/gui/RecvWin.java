package Jazz.PersonalClusters.RecoTester.gui;


import javax.swing.*;
import javax.swing.text.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;


import Jazz.PersonalClusters.RecoTester.RecoActionInterface;




/**
 * 
 * @author mathiask@cs.ucla.edu 
 */
public class RecvWin extends JFrame {


  private JScrollPane _scrollPane;
  private JTextArea _text;
  private RecoActionInterface _controller;
  
  private Dimension _size;


  public RecvWin(RecoActionInterface action, String title, Document model) {
    super(title + ":Received Data");
    _size = new Dimension(300,200);
    _controller = action;
    setDefaultCloseOperation(HIDE_ON_CLOSE);    

    _text = new JTextArea(model);
    _text.setLineWrap(false);
    _text.setEditable(false);

    _scrollPane = new JScrollPane(_text);
    _scrollPane.setVerticalScrollBarPolicy
      (JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

    getContentPane().add(_scrollPane, BorderLayout.CENTER);

    pack();
    setVisible(true);
  }


  public Dimension getPreferredSize() {
    return(_size);
  }

}

