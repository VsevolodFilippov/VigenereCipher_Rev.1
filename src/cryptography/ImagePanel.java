package cryptography;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.File;

public class ImagePanel extends JPanel{
	protected static BufferedImage img0;
	protected static BufferedImage img1;	
	protected static float alpha;
	protected static final float[] SHARPEN3x3 = { // sharpening filter kernel
	        0.f, -1.f,  0.f,
	       -1.f,  5.f, -1.f,
	        0.f, -1.f,  0.f
	    };
	protected static final float[] BLUR3x3 = {
	        0.1f, 0.1f, 0.1f,    // low-pass filter kernel
	        0.1f, 0.2f, 0.1f,
	        0.1f, 0.1f, 0.1f
	    };
	protected Composite alpha0 = null, alpha1 = null;	
	
	public ImagePanel() {		
		alpha = Float.parseFloat("1.0");		
		try {
			img0 = ImageIO.read(new File("image\\frameBackground.jpg"));
			img1 = ImageIO.read(new File("image\\frameBackground.jpg"));			
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	
	public void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D)g;    	
    	alpha0 = AlphaComposite.getInstance(AlphaComposite.SRC_IN, alpha);
        alpha1 = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1-alpha);        
    	Composite origComposite;
    	origComposite = g2.getComposite();
    	if (alpha0 != null) g2.setComposite(alpha0);    		
        g2.drawImage(img0, new ConvolveOp(new Kernel(3, 3, BLUR3x3)), 0, 0);	
        if (img1 != null) {
            if (alpha1 != null) g2.setComposite(alpha1);            
            g2.drawImage(img1, new ConvolveOp(new Kernel(3, 3, BLUR3x3)), 0, 0);              
        }
        g2.setComposite(origComposite);		
	}	
}
