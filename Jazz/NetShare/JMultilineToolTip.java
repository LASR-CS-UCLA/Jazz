package Jazz.NetShare;

import javax.swing.*;


public class JMultilineToolTip extends JToolTip {
    
    private String[] tipArray;
    private static JMultilineToolTip instance = new JMultilineToolTip();
    
    public static JMultilineToolTip instance(){
        instance.initialize();//re-initialize
        return instance;
    }
    
    private void initialize(){
        //System.out.println("Sumeet: JMultilineToolTip:initialize");
        tipArray = new String[0];
        setUI(MultilineToolTipUI.instance());
    }

    //private constructor
    private JMultilineToolTip() {
        initialize();
    }
    
    public void setToolTipArray(String[] s){
        String[] oldArray = tipArray;
        this.tipArray = s;
        firePropertyChange("tipArraySize", oldArray.length, tipArray.length);
    }

    public String[] getTipArray(){
        //System.out.println("Sumeet: JMultilineToolTip::getTipArray");
        return tipArray;
    }
}
