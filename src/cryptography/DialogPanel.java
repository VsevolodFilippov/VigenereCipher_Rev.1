package cryptography;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;
import java.util.Random;

public class DialogPanel extends JPanel {
	protected static BufferedImage img0;
	protected static BufferedImage img1;
	private static BufferedImage img2;
	protected static float alpha;
	protected Composite alpha0 = null, alpha1 = null;
	private String transitAlpha;
	private String decrement;
	protected static Timer imageTransitionTimer;
	protected static Timer bgChangeTimer;
	private int bgTransitionDelay;
	private Formatter form;
	private int imageArrayIndex;
	private Random random;
	protected static boolean dialogActive = false;	
	
	public DialogPanel() {		
		random = new Random();
		alpha = Float.parseFloat("1.0");	
		try {
			img0 = ImageIO.read(new File("image\\dialogBackground.jpg"));
			img1 = ImageIO.read(new File("image\\dialogBackground.jpg"));
			img2 = ImageIO.read(new File("effects\\shadeBackground.png"));
		} catch (Exception e) {
			// TODO: handle exception
		}				
		
		try {
			BGIImageFlash();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public void paint(Graphics g) {
		Graphics2D g2 = (Graphics2D)g;   	
    	alpha0 = AlphaComposite.getInstance(AlphaComposite.SRC_IN, alpha);
        alpha1 = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1-alpha);        
    	Composite origComposite;
    	origComposite = g2.getComposite();
    	if (alpha0 != null) g2.setComposite(alpha0);    		
        g2.drawImage(img0, 0, 0, getWidth(), getHeight(),
        		0, 0, img0.getWidth(), img0.getHeight(), null);	
        if (img1 != null) {
            if (alpha1 != null) g2.setComposite(alpha1);            
            g2.drawImage(img1, 0, 0, getWidth(), getHeight(),
            		0, 0, img1.getWidth(), img1.getHeight(), null);              
        }
        g2.setComposite(origComposite);	
        g2.drawImage(img2, 0, 0, getWidth(), getHeight(),
        		0, 0, img2.getWidth(), img2.getHeight(), null);
	}
	
	public void BGIImageFlash() throws IOException {
		List<BufferedImage> bgImageArrayList = unpackImages(Path.of("effects\\effects1.bin"));
		transitAlpha = "";
    	decrement = "0.005";
    	bgTransitionDelay = 20000;
		
		BufferedImage[] imageStack = new BufferedImage[bgImageArrayList.size()];		
		for (int i = 0; i < imageStack.length; i++) {
				imageStack[i] = bgImageArrayList.get(i);			       
		}
		
		bgChangeTimer = new Timer(bgTransitionDelay, new ActionListener() {			
	    	  public void actionPerformed(ActionEvent ae) {
	    		  if(!dialogActive) bgChangeTimer.stop();
	    		  System.out.println("Outer timer trigger");
	    		  imageArrayIndex = random.nextInt(imageStack.length);
	    		  img1 = imageStack[imageArrayIndex];
	    		  imageTransitionTimer = new Timer(40, new ActionListener() {
	    				public void actionPerformed(ActionEvent ae) {	    					
	    					if(alpha <= 0) {					
	    						imageTransitionTimer.stop();
	    						img0 = imageStack[imageArrayIndex];
	    						alpha = 1f;	    						
	    					} else {
	    						form = new Formatter();
	    						transitAlpha = String.valueOf(form.format("%.3f", alpha-Float.parseFloat(decrement)));    						
	    						alpha = Float.parseFloat(transitAlpha);								
	    						transitAlpha = "";    	    						
	    						repaint();
	    					}
	    	           }
	    			}); if(dialogActive) {
	    				imageTransitionTimer.start();	    				
	    			}
	    	  } 
	       }); bgChangeTimer.start();	       
	}			
	
	public static List<BufferedImage> unpackImages(Path bundleFile) throws IOException {
        List<BufferedImage> images = new ArrayList<>();

        try (DataInputStream dis = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(bundleFile)))) {
            
            // 1. Read total image count
            int count = dis.readInt();

            // 2. Read each image using its stored byte length
            for (int i = 0; i < count; i++) {
                int length = dis.readInt();
                byte[] imageBytes = new byte[length];
                dis.readFully(imageBytes); // Ensures all bytes are read

                // Convert byte[] back to BufferedImage
                try (ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes)) {
                    images.add(ImageIO.read(bais));
                }
            }
        }
        return images;
    }	
}