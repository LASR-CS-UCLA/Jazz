package Jazz.NetShare;

import javax.swing.*;
import java.awt.*;
import java.net.URL;


/**
 *  This class serves as a holder for any static gui convenience
 *  methods.
 */
//2345678|012345678|012345678|012345678|012345678|012345678|012345678|012345678|
public final class GUIUtils {

	/**
	 * make sure the constructor is never called. 
	 */
	private GUIUtils() {}
	

	/**
	 * This static method converts the passed in number of bytes into a 
	 * kilobyte string separated by commas and with "KB" at the end.
	 * 
	 * @param bytes the number of bytes to convert to a kilobyte String.
	 *
	 * @return a String representing the number of kilobytes that the 
	 *         <code>bytes</code> argument evaluates to, with "KB" 
	 *         appended at the end.  if the input value is negative, the string
     *         returned will be "? KB?
	 */
	public static String toKilobytes(int bytes) {
        if (bytes < 0)
            return "? KB";
		try {
			double d = (double)bytes/(double)1024;
			if(d < 1 && d > 0)
				d = 1;
			StringBuffer sb = new StringBuffer(Integer.toString((int)d));
			if(d >= 1000) {
				sb.insert(sb.length() - 3, ",");
				if(d >= 1000000) {
					sb.insert(sb.length() - 7, ",");
				}
			}
			sb.append("KB");
			return sb.toString();
		} catch(StringIndexOutOfBoundsException e) {
			throw new StringIndexOutOfBoundsException(
		        "toKilobytes exception: bytes: "+bytes);
		}
	}
	

	/**
	 * Returns a label with multiple lines that is sized according to 
	 * the string parameter.
	 *
	 * @param msg the string that will be contained in the label.
	 *
	 * @return a MultiLineLabel sized according to the passed
	 *  in string.
	 */
	public static MultiLineLabel getSizedLabel(String msg) {
		Dimension dim = new Dimension();
		MultiLineLabel label = new MultiLineLabel(msg);
		FontMetrics fm = label.getFontMetrics(label.getFont());
		int width = fm.stringWidth(msg);
		dim.setSize(Integer.MAX_VALUE, width/9);
		label.setPreferredSize(dim);
		return label;
	}

    /** 
	 * Converts the following bandwidth value, in kbytes/second, to 
     * a human readable.
	 */
    public static String speed2name(int rate) {
        if (rate <= NetShareConstants.MODEM_SPEED_INT)
            return GUIConstants.MODEM_SPEED;
        else if (rate <= NetShareConstants.CABLE_SPEED_INT)
            return "Cable";
        else if (rate <= NetShareConstants.T1_SPEED_INT)
            return GUIConstants.T1_SPEED;
        else 
            return "T3";
    }

	// Unit tests		
	/*
	private static void main(String[] args) {

		// test toKilobytes
		System.out.println("TESTING toKilobytes METHOD..."); 
		int[] ints = {
			1000,		
			1024000,
			1024000000,
			1024,
			999,		
			1024001,
			1023999999,
			1023,
			-1,
			-1000000,
			50761620,
			51446216,
			0
		};
		try {
			for(int i=0; i<ints.length; i++) {
				String str = GUIUtils.toKilobytes(ints[i]);
				System.out.println("test "+i+" success: "+str); 
			}

			System.out.println();
			System.out.println("toKilobytes METHOD TEST PASSED"); 
		} catch(Exception e) {
			System.out.println("toKilobytes METHOD TEST FAILED"); 
			e.printStackTrace();
		}
	}
	*/
	
}


