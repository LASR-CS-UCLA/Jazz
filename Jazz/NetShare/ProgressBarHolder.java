/**
 * this is a sort of place holder for a
 * prgress bar.  This way. the upload and
 * download view don't need to contain actual
 * JProgressBars, so maybe we can save a little
 * memory this way?
 */

package Jazz.NetShare;

public class ProgressBarHolder {
	
	private int _percentComplete;
	
	public ProgressBarHolder() 
	{
		_percentComplete = 0;
	}

	public void setValue(int percent) 
	{
		_percentComplete = percent;
	}

	public int getValue() 
	{
		return _percentComplete;
	}

}
