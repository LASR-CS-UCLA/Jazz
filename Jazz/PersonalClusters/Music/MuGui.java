package Jazz.PersonalClusters.Music;


import javax.swing.*;
import javax.swing.table.*;
import javax.swing.text.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;


public class MuGui extends JFrame {


  private MuController _controller;


  public MuGui(String title,
               MuController cont,
               TableModel tableModel,
               Document nymModel,
               Document statusModel)
  {
    super(title);
    _controller = cont;
    initGui(tableModel, nymModel, statusModel);
    setDefaultCloseOperation(EXIT_ON_CLOSE);

    pack();
    setVisible(true);
  }


  private void initGui(TableModel tableModel,
                       Document nymModel,
                       Document statusModel) 
  {

    JPanel controlPanel = createControlPanel(nymModel);
    JPanel tablePanel = createTablePanel(tableModel);
    JPanel statusPanel = createStatusPanel(statusModel);


    getContentPane().add(controlPanel, BorderLayout.NORTH);
    getContentPane().add(statusPanel, BorderLayout.SOUTH);
    getContentPane().add(tablePanel, BorderLayout.CENTER);
  }


  private JPanel createStatusPanel(Document statusModel) {
    JPanel panel = new JPanel();
    panel.setLayout(new GridLayout(1,1));
    panel.add(new JTextField(statusModel, "", 80));
    return(panel);
  }


  private JPanel createControlPanel(Document nymModel) {
    JPanel panel = new JPanel();
    panel.setLayout(new BorderLayout());
    //    panel.add(new JLabel(" Nym: "), BorderLayout.WEST);
    JButton b = new JButton("Broadcast");
    b.addActionListener
      (new ActionListener() {
          public void actionPerformed(ActionEvent e) {
            handleBroadcastPress();
          }
        });
        
    panel.add(b, BorderLayout.EAST);    
    //    panel.add(new JTextField(nymModel, "", 25), BorderLayout.CENTER);
    return(panel);
  }



  //  private ListSelectionModel _rowSM;

  private JPanel createTablePanel(TableModel tableModel) {

    JPanel tPanel = new JPanel();

    JTable table = new JTable(tableModel);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    table.addMouseListener
      (new MouseAdapter() {
          public void mouseClicked(MouseEvent e) {
            JTable t = (JTable) e.getSource();
            ListSelectionModel m = t.getSelectionModel();
            int x = m.getMinSelectionIndex();
            if (x >= 0) {
              handleRowSelected(x);
            }
          }
        });
    

    tPanel.setLayout(new BorderLayout());
    JScrollPane pane = new JScrollPane(table);
    tPanel.add(pane, BorderLayout.CENTER);

    return(tPanel);
  }



  private void handleRowSelected(int row) {
    _controller.performPermutePreflevel(row);
  }


  private void handleBroadcastPress() {
    _controller.performSendBroadcast();
  }


}//end class





