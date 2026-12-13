package cryptography;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class ImagePanel extends JPanel{
	protected static BufferedImage img0;
	protected static BufferedImage img1;	
	protected static float alpha;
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
        g2.drawImage(img0,
                0, 0, img0.getWidth(null), img0.getHeight(null),
                0, 0, img0.getWidth(null), img0.getHeight(null),
                null);
        if (img1 != null) {
            if (alpha1 != null) g2.setComposite(alpha1);            
            g2.drawImage(img1, 0, 0, img1.getWidth(null), img1.getHeight(null),
            		0, 0, img1.getWidth(null), img1.getHeight(null),
                    null);
        }
        g2.setComposite(origComposite);
		//g.drawImage(img, 0, 0, null);
	}
	
//	public void setImage(Image newImage) {
//		this.img = newImage;
//		repaint();
//	}	
}
