package cryptography;

import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Formatter;
import java.util.Locale;
import java.util.Map;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.event.*;

public class DictionaryCompositionDialog extends JDialog implements ChangeListener{
	private static final int keywordsMinAmount = 0;
	private static final int keywordsMaxAmount = 999999;
	private static final int keywordsInitAmount = 5000;
	private static final int keywordMinLength = 0;
	private static final int keywordMaxLength = 26;
	private static final int keywordInitLength = 26;	
	private JLayeredPane dialogRootPane;
	private JPanel dialogPanel;
	private GridBagConstraints gridConstraints;
	protected static JDialog dictionaryCompositionDialog;
	protected static JLabel dictionaryVolumeLabel;
	protected static JLabel keywordLengthLabel;
	protected static JLabel informationLabel;
	protected static JSlider dictionaryVolumeSlider;
	protected static JSlider keywordLengthSlider;
	protected static JButton dictionaryCompositionLaunchButton;
	protected static boolean compositionSeqeunce;
	private Timer dialogOpenStateQuiryTimer;
	
	public DictionaryCompositionDialog() {
		compositionSeqeunce = false;
		gridConstraints = new GridBagConstraints();
		dictionaryCompositionDialog = new JDialog();
		dictionaryCompositionDialog.setTitle("Dictionary composition module");
		dictionaryCompositionDialog.setIconImage(VigenereCipher.img);
		dictionaryCompositionDialog.setResizable(false);					
		dictionaryCompositionDialog.setLayout(new GridBagLayout());		
		dictionaryCompositionDialog.setCursor(VigenereCipher.customCursor);
		dictionaryCompositionDialog.addWindowListener(new WindowAdapter() {
			public void windowClosing(WindowEvent evt){
				exitForm(evt);
			}
		});		
		
		dialogRootPane = new JLayeredPane();
		dialogRootPane.setPreferredSize(new Dimension(400, 350));
		dialogRootPane.setBackground(Color.MAGENTA);
		dialogRootPane.setLayout(new GridBagLayout());
		gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		dictionaryCompositionDialog.add(dialogRootPane, gridConstraints);
		
		
		dialogPanel = new DialogPanel();
		dialogPanel.setPreferredSize(new Dimension(400, 350));		
		dialogPanel.setLayout(new GridBagLayout());
		gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		dialogRootPane.setLayer(dialogPanel, 1);
		dialogRootPane.add(dialogPanel, gridConstraints);		
				
		dictionaryVolumeSlider = new JSlider(JSlider.VERTICAL, keywordsMinAmount,
				keywordsMaxAmount, keywordsInitAmount);
		dictionaryVolumeSlider.addMouseWheelListener(new MouseAdapter() {
				public void mouseWheelMoved(MouseWheelEvent e) {
					int initialValue = dictionaryVolumeSlider.getValue();
						int notches = e.getWheelRotation();
						int finalValue = 0;
						if (notches < 0) {
							finalValue = initialValue + Math.abs(notches*100);
							if (finalValue > 999999) {
								finalValue = 999999;
							}
						} else {
							finalValue = initialValue - notches*100;
							if (finalValue < 0) {
								finalValue = 0;
							}
						}		
						dictionaryVolumeSlider.setValue(finalValue);
						dictionaryVolumeLabel.setText(String.valueOf(finalValue));
					}	
			});
		
		dictionaryVolumeSlider.addChangeListener(this);		
		dictionaryVolumeSlider.setMajorTickSpacing(999999);
		dictionaryVolumeSlider.setMinorTickSpacing(50000);
		dictionaryVolumeSlider.setPreferredSize(new Dimension(90, 250));
		dictionaryVolumeSlider.setPaintTicks(true);
		dictionaryVolumeSlider.setPaintLabels(true);		
		dictionaryVolumeSlider.setForeground(Color.WHITE);		
		dictionaryVolumeSlider.setOpaque(false);
		dictionaryVolumeSlider.setBackground(new Color(0x050505));
		dictionaryVolumeSlider.setBorder(
                BorderFactory.createEmptyBorder(0, 10, 0, 0));
        Font font = new Font("Serif", Font.ITALIC, 15);
        dictionaryVolumeSlider.setFont(font);      
        gridConstraints = new GridBagConstraints();
        gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		gridConstraints.insets = new Insets(0, 0, 0, 280);
		dialogRootPane.setLayer(dictionaryVolumeSlider, 2);
		dialogRootPane.add(dictionaryVolumeSlider, gridConstraints);		
		
		keywordLengthSlider = new JSlider(JSlider.VERTICAL, keywordMinLength,
				keywordMaxLength, keywordInitLength);
		keywordLengthSlider.addMouseWheelListener(new MouseAdapter() {
				public void mouseWheelMoved(MouseWheelEvent e) {
					int initialValue = keywordLengthSlider.getValue();
						int notches = e.getWheelRotation();
						int finalValue = 0;
						if (notches < 0) {
							finalValue = initialValue + Math.abs(notches);
							if (finalValue > 26) {
								finalValue = 26;
							}
						} else {
							finalValue = initialValue - notches;
							if (finalValue < 0) {
								finalValue = 0;
							}
						}
						keywordLengthSlider.setValue(finalValue);
				}	
		});
		
		keywordLengthSlider.addChangeListener(this);
		keywordLengthSlider.setMajorTickSpacing(13);
		keywordLengthSlider.setMinorTickSpacing(1);
		keywordLengthSlider.setPaintTicks(true);
		keywordLengthSlider.setPaintLabels(true);
		keywordLengthSlider.setForeground(Color.WHITE);		
		keywordLengthSlider.setOpaque(false);
		keywordLengthSlider.setBackground(new Color(0x050505));
		keywordLengthSlider.setBorder(
                BorderFactory.createEmptyBorder(0, 20 ,0 ,0 ));        
		keywordLengthSlider.setFont(font);
        gridConstraints = new GridBagConstraints();
        gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		gridConstraints.insets = new Insets(0, 300, 0, 0);
		dialogRootPane.setLayer(keywordLengthSlider, 5);
		dialogRootPane.add(keywordLengthSlider, gridConstraints);
		
		dictionaryVolumeLabel = new JLabel(String.valueOf(keywordsInitAmount));
		dictionaryVolumeLabel.setFont(new Font("Gabriola", Font.BOLD, 42));		
		dictionaryVolumeLabel.setForeground(Color.WHITE);
		gridConstraints = new GridBagConstraints();
        gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		gridConstraints.insets = new Insets(0, 0, 20, 0);
		dialogRootPane.setLayer(dictionaryVolumeLabel, 3);
		dialogRootPane.add(dictionaryVolumeLabel, gridConstraints);
		dictionaryVolumeLabel.addMouseWheelListener(new MouseAdapter() {
			public void mouseWheelMoved(MouseWheelEvent e) {
				int initialValue = Integer.parseInt(dictionaryVolumeLabel.getText());
					int notches = e.getWheelRotation();
					int finalValue = 0;
					if (notches < 0) {
						finalValue = initialValue + Math.abs(notches);
						if (finalValue > 999999) {
							finalValue = 999999;
						}
					} else {
						finalValue = initialValue - notches;
						if (finalValue < 0) {
							finalValue = 0;
						}
					}		
					dictionaryVolumeSlider.setValue(finalValue);
					dictionaryVolumeLabel.setText(String.valueOf(finalValue));
				}	
	});
		
		keywordLengthLabel = new JLabel(String.valueOf(keywordInitLength));
		keywordLengthLabel.setFont(new Font("Gabriola", Font.BOLD, 30));		
		keywordLengthLabel.setForeground(Color.WHITE);
		gridConstraints = new GridBagConstraints();
        gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		gridConstraints.insets = new Insets(70, 0, 0, 0);
		dialogRootPane.setLayer(keywordLengthLabel, 4);
		dialogRootPane.add(keywordLengthLabel, gridConstraints);
		
		informationLabel = new JLabel("Time left:\s\s\s" + "00\s:\s00\s:\s00");
		informationLabel.setForeground(new Color(0xFF8F00));
		informationLabel.setFont(new Font("Gabriola", Font.BOLD, 20));	
		gridConstraints = new GridBagConstraints();
        gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		gridConstraints.insets = new Insets(310, 0, 0, 200);
		dialogRootPane.setLayer(informationLabel, 6);
		dialogRootPane.add(informationLabel, gridConstraints);
		
		dictionaryCompositionLaunchButton = new JButton("Launch");
		dictionaryCompositionLaunchButton.setPreferredSize(new Dimension(70, 25));
		dictionaryCompositionLaunchButton.setFont(new Font("Ebrima", Font.BOLD, 12));
		dictionaryCompositionLaunchButton.setBackground(Color.BLACK);
		dictionaryCompositionLaunchButton.setForeground(new Color(0xFF8F00));		
		dictionaryCompositionLaunchButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, 
				Color.WHITE, Color.BLACK));
		dictionaryCompositionLaunchButton.setOpaque(false);
		dictionaryCompositionLaunchButton.setFocusable(false);
		gridConstraints = new GridBagConstraints();
        gridConstraints.gridx = 0;
		gridConstraints.gridy = 0;
		gridConstraints.insets = new Insets(300, 300, 0, 0);
		dialogRootPane.setLayer(dictionaryCompositionLaunchButton, 5);
		dialogRootPane.add(dictionaryCompositionLaunchButton, gridConstraints);
		dictionaryCompositionLaunchButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dictionaryCompositionLaunchButtonActionPerformed(e);				
			}
		});
		
		dictionaryCompositionDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		dictionaryCompositionDialog.pack();	
		dictionaryCompositionDialog.setLocation(determineWindowLocation()); 				
		dictionaryCompositionDialog.setVisible(true);
		
		dialogOpenStateQuiryTimer = new Timer(1000, new ActionListener() {			
			public void actionPerformed(ActionEvent ae) {
				if (!VigenereCipher.dictionaryCompositionCheckBox.isSelected()) {
					super.getClass().getClassLoader().clearAssertionStatus();
					dictionaryCompositionDialog.dispose();
					dialogOpenStateQuiryTimer.stop();
				} 
			}	    	   
	    }); dialogOpenStateQuiryTimer.start();
	}
	
	private void exitForm(WindowEvent evt) {
		VigenereCipher.dictionaryCompositionCheckBox.setSelected(false);
		DialogPanel.dialogActive = false;
		this.dispose();						
	}	
	
	public void stateChanged(ChangeEvent e) {               
        int newValue = (int)((JSlider)e.getSource()).getValue();
        if (e.getSource().equals(dictionaryVolumeSlider)) {
        	dictionaryVolumeLabel.setText(String.valueOf(newValue));
		} else {
			keywordLengthLabel.setText(String.valueOf(newValue));
		}
    }
	
	public void dictionaryCompositionLaunchButtonActionPerformed(ActionEvent e) {		
		int dictionarySize = dictionaryVolumeSlider.getValue();
		int wordLength = keywordLengthSlider.getValue();		
			if (dictionarySize != 0 & wordLength != 0) {
				new KeyWordGenerator(65, 26, wordLength, dictionarySize);				
			}
	}	
	
	public Point determineWindowLocation() {
		Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
		Point dialogWindowCornerPoint = new Point();
		if(VigenereCipher.mainFrame.getLocation().getX() +  
				VigenereCipher.mainFrame.getWidth() + dictionaryCompositionDialog.getWidth() < screenSize.getWidth()) {
			dialogWindowCornerPoint.setLocation(VigenereCipher.mainFrame.getLocation().getX()
					+ VigenereCipher.mainFrame.getWidth(), VigenereCipher.mainFrame.getLocation().getY());
		} else {
			dialogWindowCornerPoint.setLocation(VigenereCipher.mainFrame.getLocation().getX()
					- dictionaryCompositionDialog.getWidth(), VigenereCipher.mainFrame.getLocation().getY());
		}
		return dialogWindowCornerPoint;
	}
}

