package cryptography;

import java.util.*;
import java.util.List;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import javax.imageio.ImageIO;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

public class VigenereCipher extends Component implements ActionListener {
		//Logic
		private File tmp;
		private String keyWord;
		private int shift;	
		private int engStartIndex;
		private int engLength;
		private TreeMap<Integer, Character> plainAlphabet;
		private SortedMap<Integer, Character> tempMap;
		private char[][] vigenereSquare;
		private String plainText;
		private String cipher;	
		private int cipherCharsSequencer;
		private Timer cipherPrintTimer;
		private static Thread gameSoundThread;
		private static Thread backgroundSoundThread;
		
		//GUI	
		public int tempPassHash;
		protected static JFrame mainFrame;
		private JPanel mainPanel;
		private JPanel imagePanel;
		protected static BufferedImage img;
		private BufferedImage img0;
		private JPasswordField passwordField;
		private JButton okayButton;
		private JPanel passwordPane;
		private JLabel label;
		private JPanel adjustmentsPane;
		private JPanel keywordGenerationPanel;
		protected static JCheckBox dictionaryCompositionCheckBox;
		private JPanel actionPane;	
		protected static JTextField keywordTextField;
		protected static JButton keywordGenerateButton;
		private JLabel shiftSpinnerLabel;
		private JLabel keywordLengthLabel;
		private JSpinner shiftSpinner;
		private JSpinner keywordLengthSetSpinner;		
		private JPanel infoPanel;
		protected static JLabel informationLabel;
		private JScrollPane textCipherScrollPane;
		private JTextArea textCipherTextArea;
		private JButton cipherButton;
		private JButton decipherButton;
		private JButton readFileButton;
		private JButton writeFileButton;
		private JButton equalizeButton;
		private JButton clearScreenButton;
		private JButton exitButton;	
		private Random random;
		private Border messageLabelBeveledBorder;
		private int incrementR;
		private int incrementG;
		private int incrementB;	
		private int printRate;
		private Timer workPanelShowTimer;
		private Formatter form;
		private long lastKeyFiredTime;
		private long currentKeyFiredTime;
		protected static Cursor customCursor;
		private Cursor textEditorCursor;
		private Point[] dragOffset;		
		private Timer imageTransitionTimer;
		private Timer bgChangeTimer;		
		private String transitAlpha;
		private String decrement;
		private int imageArrayIndex;
		private int bgTransitionDelay;		
		private String [] systemFontsList;
				
		public VigenereCipher() {				
		if(!Files.isRegularFile(Path.of("files\\.tmp"))) {
			tmp = new File("files\\.tmp");
			try {
				tmp.createNewFile();
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			keyWord = "shark";
			shift = 0;	
			engStartIndex = 97;
			engLength = 26;
			plainText = "";	
			cipher = "";		
			tempPassHash = 1477914;			
			random = new Random();
			incrementR = 255;
			incrementG = 255;
			incrementB = 255;
			printRate = 5;	
			lastKeyFiredTime = System.currentTimeMillis();
			dragOffset = new Point[1];		
			imageArrayIndex = 0;
			bgTransitionDelay = 60000;
			systemFontsList = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(Locale.ENGLISH);
			
			mainFrame = new JFrame("VigenereCipher");
			mainFrame.setResizable(false);
			
			try {
	    	    img = ImageIO.read(new File("image\\Emblem.jpg"));	    	    
	    	} catch (IOException e) {
	    		e.printStackTrace();
	    	} 
			
			mainPanel = new ImagePanel();			
			imagePanel = new ImagePanel();			
			mainPanel.setLayout(new GridBagLayout());			
			mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			mainFrame.addWindowListener(new WindowAdapter() {
				public void windowClosing(WindowEvent e) {
					tmp.delete();
					System.exit(0);
				}
			});
			mainFrame.setIconImage(img);
			mainPanel.setPreferredSize(new Dimension(1024,768));
			//Custom cursor implementation
			// 1. Get the default toolkit
	        Toolkit toolkit = Toolkit.getDefaultToolkit();
	        // 2. Load the cursor image (Replace "cursor.png" with your file path or resource)
	        // Note: For a reliable production path, use getClass().getResource("/cursor.png")
	        Image cursorImage = toolkit.getImage("image\\cursor\\cursor.png");
	        // 3. Define the hotspot (the exact pixel click-point, usually top-left 0,0)
	        Point hotSpot = new Point(0, 0);
	        // 4. Create the custom cursor
	        customCursor = toolkit.createCustomCursor(cursorImage, hotSpot, "MyCustomCursor");	        
			mainFrame.setCursor(customCursor);
			imagePanel.setPreferredSize(new Dimension(1024,768));			
			mainFrame.add(mainPanel, BorderLayout.CENTER);
			mainFrame.addMouseListener(new MouseAdapter() {
				@Override
				public void mousePressed(MouseEvent e) {
					dragOffset[0] = e.getPoint();
				}					
			});
			
			mainFrame.addMouseMotionListener(new MouseAdapter() {
				public void mouseMoved(MouseEvent e) {
					if(!passwordPane.isVisible())workPanelShowTimer.restart();
					informationLabel.setForeground(new Color(0x2374FF));
					String hours = String.format("%tH", Calendar.getInstance());
					String minutes = String.format("%tM", Calendar.getInstance());
					if(Integer.parseInt(minutes) + 2 < 10)informationLabel.setText("Logout\s" + hours + ":" + "0" + 
							(Integer.parseInt(minutes) + 2));
					else if (Integer.parseInt(minutes) + 2 > 60) {
						int h = (Integer.parseInt(hours) + 1) % 24;
						int m = Integer.parseInt(minutes) + 2 - 60;
						informationLabel.setText("Logout\s" + h + ":" + m);
					}
					else if (Integer.parseInt(minutes) + 2 == 60) {
						int h = (Integer.parseInt(hours) + 1) % 24;
						String m = String.valueOf("00");
						informationLabel.setText("Logout\s" + h + ":" + m);
					}
					else informationLabel.setText("Logout\s" + hours + ":" + (Integer.parseInt(minutes)+2));					
				}
				
				@Override
                public void mouseDragged(MouseEvent e) {
                    if (dragOffset[0] != null) {
                        Point current = e.getLocationOnScreen();
                        mainFrame.setLocation(
                            current.x - dragOffset[0].x,
                            current.y - dragOffset[0].y
                        );
                    }
                }
			});				
			
			imagePanel.setLayout(new GridBagLayout());
			//imagePanel.setVisible(true);
			imagePanel.setVisible(false);	
			
			//Custom cursor implementation
			// 1. Get the default toolkit
	        Toolkit textToolkit = Toolkit.getDefaultToolkit();
	        // 2. Load the cursor image (Replace "cursor.png" with your file path or resource)
	        // Note: For a reliable production path, use getClass().getResource("/cursor.png")
	        Image textCursorImage = textToolkit.getImage("image\\cursor\\textCursor.png");
	        // 3. Define the hotspot (the exact pixel click-point, usually top-left 0,0)
	        Point textHotSpot = new Point(17, 0);
	        // 4. Create the custom cursor
	        textEditorCursor = textToolkit.createCustomCursor(textCursorImage, textHotSpot, "MyCustomCursor");
			
			passwordField = new JPasswordField(10);
			passwordField.setActionCommand("Ok");
			passwordField.setPreferredSize(new Dimension(200,22));			
			passwordField.setCaretColor(Color.BLUE);
			passwordField.setBackground(new Color(0x080808));
			passwordField.setForeground(Color.WHITE);
			passwordField.setHorizontalAlignment(JTextField.CENTER);
			passwordField.setFont(new Font("Aerial", Font.BOLD, 14));
			passwordField.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x461215)));
			passwordField.setCursor(textEditorCursor);
			passwordField.addActionListener(this);
			passwordField.addKeyListener(new KeyAdapter() {
				public void keyPressed(KeyEvent ke) {
					String keyLabel = ke.getKeyText(ke.getKeyCode());
	        		if (keyLabel == "Escape") {
	        			tmp.delete();
	        			System.exit(0);
	        		}
					char echoChar;
					int r = random.nextInt(   00255);
					int g = random.nextInt(255);
					int b = random.nextInt(255);
					int echoCodePoint = random.nextInt(Character.MAX_VALUE);					
					if (echoCodePoint >= 1155) echoChar = (char)(echoCodePoint);
					else echoChar = (char)1155;
					passwordField.setForeground(new Color(r, g, b));
					passwordField.setEchoChar(echoChar);
				}
			});
			
			okayButton = new JButton("Ok");
			okayButton.setPreferredSize(new Dimension(50,22));
			okayButton.setBackground(new Color(0x18181A));
			okayButton.setForeground(new Color(0x4EA0DC));
			okayButton.setFocusable(false);
			okayButton.setBorder(BorderFactory.createSoftBevelBorder(0, Color.DARK_GRAY, new Color(0x461215)));
			okayButton.addActionListener(this);
			okayButton.setActionCommand("Ok");
			
			label = new JLabel("Password");
			label.setForeground(Color.WHITE);
			label.setFont(new Font("Times New Roman", Font.ITALIC, 18));
			label.setLabelFor(passwordField);
			passwordPane = new JPanel(new FlowLayout(FlowLayout.TRAILING));
			passwordPane.setOpaque(false);
			passwordPane.add(label);
			passwordPane.add(passwordField);
			passwordPane.add(okayButton);
			//passwordPane.setVisible(false);
			passwordPane.setVisible(true);		
	        GridBagConstraints gbc;
	        gbc = new GridBagConstraints();	        
			gbc.gridx = 0;
			gbc.gridy = 0;
			gbc.insets = new Insets(620,0,0,0);
			mainPanel.add(passwordPane, gbc);			
			
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 0;		
			mainPanel.add(imagePanel, gbc);
					
			adjustmentsPane = new JPanel();
			adjustmentsPane.setPreferredSize(new Dimension(1024,135));			
			adjustmentsPane.setOpaque(false);
			adjustmentsPane.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 0;
			gbc.gridwidth = 6;
			imagePanel.add(adjustmentsPane, gbc);
			
			keywordTextField= new JTextField(keyWord, 13);			
			keywordTextField.setCaretColor(new Color(0x2374FF));	
			keywordTextField.setBackground(new Color(0x080808));
			keywordTextField.setForeground(new Color(0x00970E));
			keywordTextField.setFont(new Font("Aerial", Font.BOLD, 18));		
			keywordTextField.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 1, new Color(0x174DA5)));
			keywordTextField.setCursor(textEditorCursor);
			keywordTextField.setHorizontalAlignment(JTextField.CENTER);
			ToolTipManager.sharedInstance().setInitialDelay(1000);
			ToolTipManager.sharedInstance().setDismissDelay(15000);
			keywordTextField.setToolTipText(keywordTextField.getText());
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 0;
			gbc.insets = new Insets(20, 250, 0, 0);
			adjustmentsPane.add(keywordTextField, gbc);			
			
			shiftSpinner = new JSpinner();
			shiftSpinner.setModel(new SpinnerNumberModel(0, 0, null, 1));	
			//editor implementation
			JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) shiftSpinner.getEditor();
			JTextField shiftSpinnerTextField = editor.getTextField();
			shiftSpinnerTextField.setBackground(new Color(0x080808));			
			shiftSpinnerTextField.setForeground(new Color(0x00970E));
			shiftSpinner.setFont(new Font("Aerial", Font.BOLD, 16));
			shiftSpinner.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
			shiftSpinner.setFocusable(false);
			shiftSpinnerTextField.setCursor(textEditorCursor);
			shiftSpinnerTextField.addMouseWheelListener(new MouseAdapter() {
				public void mouseWheelMoved(MouseWheelEvent e) {
					int initialValue = (int)shiftSpinner.getValue();
					int notches = e.getWheelRotation();
					int finalValue = 0;
					if (notches < 0) {
						finalValue = initialValue + Math.abs(notches);
					} else {
						finalValue = initialValue - notches;
						if (finalValue < 0) {
							finalValue = 0;
						}
					}					
					shiftSpinner.setValue(finalValue);
				}
			});
			
			gbc = new GridBagConstraints();
			gbc.gridx = 1;
			gbc.gridy = 0;
			gbc.ipadx = 20;
			gbc.insets = new Insets(20, 20, 0, 0);
			adjustmentsPane.add(shiftSpinner, gbc);			
			
			shiftSpinnerLabel = new JLabel("Shift");
			shiftSpinnerLabel.setForeground(new Color(0x9E9E9E));
			shiftSpinnerLabel.setFont(new Font("Aerial", Font.ITALIC, 16));
			gbc = new GridBagConstraints();
			gbc.gridx = 2;
			gbc.gridy = 0;
			gbc.insets = new Insets(20, 10, 0, 30);
			adjustmentsPane.add(shiftSpinnerLabel, gbc);
			
			keywordGenerationPanel = new JPanel();
			keywordGenerationPanel.setLayout(new FlowLayout(FlowLayout.TRAILING));
			keywordGenerationPanel.setPreferredSize(new Dimension(250, 35));
			keywordGenerationPanel.setOpaque(false);
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 1;
			gbc.insets = new Insets(15, 210, 0, 0);
			adjustmentsPane.add(keywordGenerationPanel, gbc);
			
			dictionaryCompositionCheckBox = new JCheckBox("Dictionary");
			dictionaryCompositionCheckBox.setHorizontalTextPosition(SwingConstants.LEFT);
			dictionaryCompositionCheckBox.setFont(new Font("Blackadder ITC", Font.PLAIN, 18));
			dictionaryCompositionCheckBox.setForeground(Color.WHITE);
			dictionaryCompositionCheckBox.setOpaque(false);
			dictionaryCompositionCheckBox.setFocusable(false);
			keywordGenerationPanel.add(dictionaryCompositionCheckBox);
			dictionaryCompositionCheckBox.addItemListener(new ItemListener() {
				public void itemStateChanged(ItemEvent e) {
					if(dictionaryCompositionCheckBox.isSelected()) {
						if (KeyWordGenerator.assessedEndTime > 0) {
							DictionaryCompositionDialog.dictionaryCompositionDialog.setVisible(true);
						} else {
							keywordGenerateButton.setForeground(Color.WHITE);
							keywordGenerateButton.setFont(new Font("Blackadder ITC", Font.PLAIN, 18));
							keywordGenerateButton.setText("Compose");
							keywordGenerateButton.setEnabled(false);
							keywordLengthSetSpinner.setEnabled(false);
							DialogPanel.dialogActive = true;
							new DictionaryCompositionDialog();
						}												
					} else {
						if (KeyWordGenerator.assessedEndTime > 0) {
							DictionaryCompositionDialog.dictionaryCompositionDialog.setVisible(false);
						} else {
							keywordGenerateButton.setForeground(new Color(0x4EA0DC));
							keywordGenerateButton.setFont(new Font("Verdana", Font.BOLD, 12));
							keywordGenerateButton.setText("Generate");
							keywordGenerateButton.setEnabled(true);
							keywordLengthSetSpinner.setEnabled(true);
							DialogPanel.dialogActive = false;
							DialogPanel.bgChangeTimer.stop();
						}
												
					}			
				}
			});
			
			keywordGenerateButton = new JButton("Generate");					
			keywordGenerateButton.setPreferredSize(new Dimension(100, 25));
			keywordGenerateButton.setFont(new Font("Verdana", Font.BOLD, 12));
			keywordGenerateButton.setBackground(new Color(0x18181A));
			keywordGenerateButton.setForeground(new Color(0x4EA0DC));
			keywordGenerateButton.setFocusable(false);
			keywordGenerateButton.setOpaque(false);
			keywordGenerateButton.setBorder(BorderFactory.createSoftBevelBorder(0, Color.DARK_GRAY, new Color(0x461215)));							
			keywordGenerationPanel.add(keywordGenerateButton);
			keywordGenerateButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					// TODO Auto-generated method stub
					if (e.getActionCommand() == "Generate") {
						keywordGenerateButtonActionPerformed(e);
					} 				
				}
			});
			keywordGenerateButton.setActionCommand(keywordGenerateButton.getName());
			
			keywordLengthLabel = new JLabel("Length");
			keywordLengthLabel.setForeground(new Color(0x9E9E9E));
			keywordLengthLabel.setFont(new Font("Aerial", Font.ITALIC, 16));
			gbc = new GridBagConstraints();
			gbc.gridx = 2;
			gbc.gridy = 1;
			gbc.insets = new Insets(20, 5, 0, 10);
			adjustmentsPane.add(keywordLengthLabel, gbc);
			
			keywordLengthSetSpinner = new JSpinner();
			keywordLengthSetSpinner.setModel(new SpinnerNumberModel(0, 0, null, 1));						
			editor = (JSpinner.DefaultEditor)keywordLengthSetSpinner.getEditor();
			JTextField keywordLengthSetSpinnerTextField = editor.getTextField();
			keywordLengthSetSpinnerTextField.setBackground(new Color(0x080808));			
			keywordLengthSetSpinnerTextField.setForeground(new Color(0x4EA0DC));
			keywordLengthSetSpinner.setFont(new Font("Aerial", Font.BOLD, 16));
			keywordLengthSetSpinner.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
			keywordLengthSetSpinner.setFocusable(false);
			keywordLengthSetSpinnerTextField.setCursor(textEditorCursor);
			keywordLengthSetSpinnerTextField.addMouseWheelListener(new MouseAdapter() {
				public void mouseWheelMoved(MouseWheelEvent e) {
					if (!dictionaryCompositionCheckBox.isSelected()) {
						int initialValue = (int)keywordLengthSetSpinner.getValue();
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
						keywordLengthSetSpinner.setValue(finalValue);
					}					
				}
			});
			gbc = new GridBagConstraints();
			gbc.gridx = 1;
			gbc.gridy = 1;
			gbc.ipadx = 20;
			gbc.insets = new Insets(20, 20, 0, 0);
			adjustmentsPane.add(keywordLengthSetSpinner, gbc);	
			
			
			Border infoPanelBaseBorder = BorderFactory.createBevelBorder(BevelBorder.LOWERED, Color.BLACK, Color.DARK_GRAY);
			TitledBorder infoPanelBorder = BorderFactory.createTitledBorder(infoPanelBaseBorder, "Info", TitledBorder.CENTER, 
					TitledBorder.DEFAULT_POSITION, new Font("Aerial", Font.ITALIC, 14), Color.WHITE);
			
			infoPanel = new JPanel();
			infoPanel.setPreferredSize(new Dimension(350,90));		
			infoPanel.setBorder(infoPanelBorder);
			infoPanel.setLayout(new GridBagLayout());
			infoPanel.setOpaque(false);
			gbc = new GridBagConstraints();
			gbc.gridx = 3;
			gbc.gridy = 0;	
			gbc.gridheight = 3;	
			gbc.insets = new Insets(0, 0 , 15, 10);
			adjustmentsPane.add(infoPanel, gbc);	
			
			messageLabelBeveledBorder = BorderFactory.createMatteBorder(0,1,0,1, Color.DARK_GRAY);
			TitledBorder messageLabelBorder = BorderFactory.createTitledBorder(messageLabelBeveledBorder, "Message", TitledBorder.RIGHT, 
					TitledBorder.DEFAULT_POSITION, new Font("Aerial", Font.ITALIC, 14), Color.WHITE);
							
			String s = String.format("%tH:%tM", Calendar.getInstance(), Calendar.getInstance());
			informationLabel = new JLabel(s);
			informationLabel.setFont(new Font("Times New Roman", Font.BOLD, 20));
			informationLabel.setForeground(new Color(0xFFFFFF));
			informationLabel.setBorder(BorderFactory.createEmptyBorder());
			informationLabel.setFocusable(false);
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 0;		
			gbc.insets = new Insets(0,0,10,0);
			infoPanel.add(informationLabel, gbc);		
			
			textCipherTextArea = new JTextArea(
					"28.\sSummary of Text Aids.\r\n"
					+ "J-----J = Stress Mark\r\n"
					+ "X = Period\r\n"
					+ "Y = Comma\r\n"
					+ "UD = Question Mark\r\n"
					+ "XX = Colon\r\n"
					+ "XY = Semicolon\r\n"
					+ "KK------KK = Parenthesis \r\n"
					+ "YY = Hyphen, Dash, Slant\r\n");
			textCipherTextArea.setColumns(80);
			textCipherTextArea.setLineWrap(true);
			textCipherTextArea.setRows(5);
			textCipherTextArea.setWrapStyleWord(true);		
			textCipherTextArea.setBackground(new Color(0x080808));
			textCipherTextArea.setForeground(new Color(0x8F0011));
			textCipherTextArea.setSelectedTextColor(new Color(0x91FFF4));
			textCipherTextArea.setSelectionColor(new Color(20,20,20));		
			textCipherTextArea.setFont(new Font("Aerial", Font.BOLD, 18));
			textCipherTextArea.setTabSize(3);		
			textCipherTextArea.setBorder(BorderFactory.createCompoundBorder(messageLabelBorder, 
					BorderFactory.createEmptyBorder(10, 25, 10, 50)));	
			textCipherTextArea.setCursor(textEditorCursor);
			textCipherTextArea.addMouseMotionListener(new MouseAdapter() {
				public void mouseMoved(MouseEvent e) {
					workPanelShowTimer.restart();
					informationLabel.setForeground(new Color(0x2374FF));
					String hours = String.format("%tH", Calendar.getInstance());
					String minutes = String.format("%tM", Calendar.getInstance());
					if(Integer.parseInt(minutes) + 2 < 10) informationLabel.setText("Logout\s" + hours + ":" + "0" + (Integer.parseInt(minutes)+2));
					else if (Integer.parseInt(minutes) + 2 > 60) {
						int h = (Integer.parseInt(hours) + 1) % 24;
						int m = Integer.parseInt(minutes) + 2 - 60;
						if(Integer.parseInt(minutes)+2<10) informationLabel.setText("Logout\s" + hours + ":" + "0" + (Integer.parseInt(minutes)+2));
						else informationLabel.setText("Logout\s" + h + ":" + m);
					}
					else if (Integer.parseInt(minutes) + 2 == 60) {
						int h = (Integer.parseInt(hours) + 1) % 24;
						String m = String.valueOf("00");
						informationLabel.setText("Logout\s" + h + ":" + m);
					}
					else informationLabel.setText("Logout\s" + hours + ":" + (Integer.parseInt(minutes)+2));
				}
			});
			
			textCipherTextArea.addKeyListener(new KeyAdapter() {
				public void keyPressed(KeyEvent ke) {
					String keyLabel = ke.getKeyText(ke.getKeyCode());
					if (keyLabel == "Escape") {						
						clearScreenButton.doClick();
						keywordTextField.setText("shark");
						shiftSpinner.setValue(0);
						keywordLengthSetSpinner.setValue(0);
						passwordPane.setVisible(true);            
		            	imagePanel.setVisible(false);
		            	workPanelShowTimer.stop();
	        		}
					currentKeyFiredTime = System.currentTimeMillis();
					workPanelShowTimer.restart();
					if(currentKeyFiredTime>lastKeyFiredTime + 5000) {							
						informationLabel.setForeground(new Color(0x2374FF));
						String hours = String.format("%tH", Calendar.getInstance());
						String minutes = String.format("%tM", Calendar.getInstance());
						if(Integer.parseInt(minutes) + 2 < 10)informationLabel.setText("Logout\s" + hours + ":" + "0" + (Integer.parseInt(minutes)+2));
						else if (Integer.parseInt(minutes) + 2 > 60) {
							int h = (Integer.parseInt(hours) + 1) % 24;
							int m = Integer.parseInt(minutes) + 2 - 60;
							informationLabel.setText("Logout\s" + h + ":" + m);
						}
						else if (Integer.parseInt(minutes)+2 == 60) {
							int h = (Integer.parseInt(hours)+1) % 24;
							String m = String.valueOf("00");
							informationLabel.setText("Logout\s" + h + ":" + m);
						}
						else informationLabel.setText("Logout\s" + hours + ":" + (Integer.parseInt(minutes)+2));
					}
					lastKeyFiredTime = currentKeyFiredTime;
				}
			});
	        
	        textCipherScrollPane = new JScrollPane(textCipherTextArea);
			textCipherScrollPane.setPreferredSize(new Dimension(950,540));
			textCipherScrollPane.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
			textCipherScrollPane.setOpaque(false);				
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 1;
			gbc.gridwidth = 6;
			imagePanel.add(textCipherScrollPane, gbc);
			
			actionPane = new JPanel();
			actionPane.setPreferredSize(new Dimension(900,83));
			actionPane.setOpaque(false);
			actionPane.setBorder(BorderFactory.createMatteBorder(2,0,0,0,
					new Color(incrementR, incrementG, incrementB)));
			actionPane.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 2;
			gbc.gridwidth = 6;
			imagePanel.add(actionPane, gbc);
			
			cipherButton = new JButton("Cipher");
			cipherButton.setFont(new Font("Verdana", Font.BOLD, 12));
			cipherButton.setBackground(new Color(20,20,20));
			cipherButton.setForeground(Color.LIGHT_GRAY);
			cipherButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(80,80,80), Color.BLACK));
			cipherButton.setFocusable(true);
			cipherButton.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 0;
			gbc.gridy = 0;
			gbc.ipadx = 25;
			gbc.ipady = 10;
			gbc.insets = new Insets(0, 0, 0, 10);
			actionPane.add(cipherButton, gbc);
			cipherButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					cipherButtonActionPerformed(e);				
				}
			});
			
			decipherButton = new JButton("Decipher");
			decipherButton.setFont(new Font("Verdana", Font.BOLD, 12));
			decipherButton.setBackground(new Color(20,20,20));
			decipherButton.setForeground(Color.LIGHT_GRAY);
			decipherButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(80,80,80), Color.BLACK));
			decipherButton.setFocusable(true);
			decipherButton.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 1;
			gbc.gridy = 0;
			gbc.ipadx = 10;
			gbc.ipady = 10;
			gbc.insets = new Insets(0, 0, 0, 50);
			actionPane.add(decipherButton, gbc);
			decipherButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					decipherButtonActionPerformed(e);				
				}
			});
			
			readFileButton = new JButton("ReadFile");
			readFileButton.setFont(new Font("Verdana", Font.BOLD, 12));
			readFileButton.setBackground(new Color(20,20,20));
			readFileButton.setForeground(Color.LIGHT_GRAY);
			readFileButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(80,80,80), Color.BLACK));
			readFileButton.setFocusable(false);
			readFileButton.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 2;
			gbc.gridy = 0;
			gbc.ipadx = 10;
			gbc.ipady = 10;
			gbc.insets = new Insets(0, 0, 0, 10);
			actionPane.add(readFileButton, gbc);
			readFileButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					readFileButtonActionPerformed(e);				
				}
			});
			
			writeFileButton = new JButton("WriteFile");
			writeFileButton.setToolTipText("Write blank screen to erase file");
			writeFileButton.setFont(new Font("Verdana", Font.BOLD, 12));
			writeFileButton.setBackground(new Color(20,20,20));
			writeFileButton.setForeground(Color.LIGHT_GRAY);
			writeFileButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(80,80,80), Color.BLACK));
			writeFileButton.setFocusable(false);
			writeFileButton.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 3;
			gbc.gridy = 0;
			gbc.ipadx = 10;
			gbc.ipady = 10;
			gbc.insets = new Insets(0, 0, 0, 50);
			actionPane.add(writeFileButton, gbc);
			writeFileButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e){				
						writeFileButtonActionPerformed(e);							
				}
			});
			
			equalizeButton = new JButton("Equalize");
			equalizeButton.setToolTipText("Flattens letters appearance frequency. Currently anavailable");
			equalizeButton.setFont(new Font("Verdana", Font.BOLD, 12));
			equalizeButton.setBackground(new Color(0x7F0000));
			equalizeButton.setForeground(Color.LIGHT_GRAY);
			equalizeButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(80,80,80), Color.BLACK));
			equalizeButton.setFocusable(false);
			equalizeButton.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 4;
			gbc.gridy = 0;
			gbc.ipadx = 20;
			gbc.ipady = 8;
			gbc.insets = new Insets(0, 0, 0, 10);
			actionPane.add(equalizeButton, gbc);
			equalizeButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					equalizeButtonActionPerformed(e);				
				}
			});
			
			clearScreenButton = new JButton("CLS");
			clearScreenButton.setToolTipText("Clear screen");
			clearScreenButton.setFont(new Font("Verdana", Font.BOLD, 12));
			clearScreenButton.setBackground(new Color(0x001BCE));
			clearScreenButton.setForeground(Color.WHITE);
			clearScreenButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, Color.WHITE, Color.BLACK));
			clearScreenButton.setFocusable(false);
			clearScreenButton.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 5;
			gbc.gridy = 0;
			gbc.ipadx = 10;
			gbc.ipady = 8;
			gbc.insets = new Insets(0, 0, 0, 10);
			actionPane.add(clearScreenButton, gbc);
			clearScreenButton.setActionCommand(clearScreenButton.getName());
			clearScreenButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					clearScreenButtonActionPerformed(e);				
				}
			});
			
			exitButton = new JButton("EXIT");
			exitButton.setFont(new Font("Verdana", Font.BOLD, 12));
			exitButton.setBackground(new Color(20,20,20));
			exitButton.setForeground(Color.WHITE);
			exitButton.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(0,75,14),Color.BLACK));
			exitButton.setFocusable(false);
			exitButton.setLayout(new GridBagLayout());
			gbc = new GridBagConstraints();
			gbc.gridx = 6;
			gbc.gridy = 0;
			gbc.ipadx = 10;
			gbc.ipady = 5;
			gbc.insets = new Insets(0, 50, 0, 0);
			actionPane.add(exitButton, gbc);
			exitButton.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					try {
						exitButtonActionPerformed(e);
					} catch (InterruptedException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}				
				}
			});		
			
			mainFrame.pack();
			mainFrame.setLocationRelativeTo(null);
			mainFrame.setVisible(true);
			
			GUIBorderFlash(); 
			try {
				BGIImageFlash();				
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			
			workPanelShowTimer = new Timer(120000, new ActionListener() {
				public void actionPerformed(ActionEvent ae) {					
					clearScreenButton.doClick();
					keywordTextField.setText("shark");
					shiftSpinner.setValue(0);
					keywordLengthSetSpinner.setValue(0);
					keywordTextField.setToolTipText("");
					DictionaryCompositionDialog.dictionaryCompositionDialog.setVisible(false);
					passwordPane.setVisible(true);					
	            	imagePanel.setVisible(false);
	            	workPanelShowTimer.stop();
	            }
			});
		}else {System.exit(0);}
	}	
	
	public static void main(String[] args) throws UnsupportedAudioFileException, IOException, LineUnavailableException{
		new VigenereCipher();
		
		BackgroundMusicPlayback bgmp = new BackgroundMusicPlayback();
		
		backgroundSoundThread = new Thread(bgmp);
		backgroundSoundThread.setDaemon(true);
		backgroundSoundThread.start();
		
		GameSoundPlayback gsp = new GameSoundPlayback();
		gameSoundThread = new Thread(gsp);
		gameSoundThread.setDaemon(true);
		gameSoundThread.start();
	}

	@Override
	//Password frame
	public void actionPerformed(ActionEvent e) {
		// TODO Auto-generated method stub
		String cmd = e.getActionCommand();
		String pass = "";
		//Process the password.
		if (cmd == okayButton.getActionCommand()) { 			
			char[] input = passwordField.getPassword();
            for (int i = 0; i < input.length; i++) {
				if (Character.isDigit(input[i])) pass+=input[i];
			}
            if (pass.hashCode()==tempPassHash) {
            	GameSoundPlayback.secureUplinkSoundClip.stop();
            	GameSoundPlayback.welcomeSoundClip.setFramePosition(0);
            	GameSoundPlayback.welcomeSoundClip.start();
    			passwordField.setText("");
    			for (int i = 0; i < input.length; i++) {
    				input[i]=0;
    			}
            	passwordPane.setVisible(false);            
            	imagePanel.setVisible(true);
            	if (dictionaryCompositionCheckBox.isSelected()) {
            		DictionaryCompositionDialog.dictionaryCompositionDialog.setVisible(true);
            	}
            	workPanelShowTimer.start();
            	textCipherTextArea.grabFocus();
            }
            //Zero out the possible password, for security.
            Arrays.fill(input, '0');

            passwordField.selectAll();
            resetFocus();
        } 
	}
	
	protected void resetFocus() {
        passwordField.requestFocusInWindow();
    }	
	
	protected void vigenereSquareGenerator() {
		plainAlphabet = new TreeMap<Integer, Character>();		
		int charCounter=0;
		for(int i=0; i<engLength-shift%engLength; i++) {			
			plainAlphabet.put(Integer.valueOf(i), Character.valueOf((char)(engStartIndex+shift%engLength+charCounter)));
			charCounter++;
		}			
		charCounter=0;
		for(int i=engLength-shift%engLength; i<engLength; i++) {
			plainAlphabet.put(Integer.valueOf(i), Character.valueOf((char)(engStartIndex+charCounter)));
			charCounter++;
		}					
		vigenereSquare = new char[plainAlphabet.size()][plainAlphabet.size()];
		tempMap = new TreeMap<Integer, Character>();		
			int iterator = 1;
			int columnCounter = 0;
			int rawCounter = 0;
			do {
				tempMap = plainAlphabet.tailMap(iterator);
				for(int k = 0; k < plainAlphabet.size(); k++) {
					if(tempMap.get(k)!=null) {
						vigenereSquare[rawCounter][columnCounter]=tempMap.get(k);
						columnCounter++;
					}
				}
				tempMap = plainAlphabet.headMap(iterator);
				for(int l = 0; l < plainAlphabet.size(); l++) {
					if(tempMap.get(l)!=null) {
						vigenereSquare[rawCounter][columnCounter]=tempMap.get(l);
						columnCounter++;
					}
				}
				columnCounter=0;
				rawCounter++;
				iterator++;					
			}
			while(rawCounter!=vigenereSquare.length);			
	}
	
	protected String cipheringEngine() {
		vigenereSquareGenerator();
		char cipherTempChar;
    	int keyWordIterator=0;
    	int charCounter=0;
    	int columnCounter = 0;
		int rawCounter = 0;
    	for (int i = 0; i < plainText.length(); i++) {
			cipherTempChar = Character.toLowerCase(plainText.charAt(i));
			if(!Character.isLetter(cipherTempChar)) {
				continue;
			}
			if(cipherTempChar>engStartIndex+engLength||cipherTempChar<engStartIndex) {
				informationLabel.setText("English letters only");
				break;
			} 
			if(Character.toLowerCase(keyWord.charAt(keyWordIterator%keyWord.length()))>engStartIndex+engLength||
					Character.toLowerCase(keyWord.charAt(keyWordIterator%keyWord.length()))<engStartIndex) {
				informationLabel.setText("English letters only");
				break;
			} else if(Character.isLetter(cipherTempChar)) {
				for (int j = 0; j < vigenereSquare.length; j++) {
					if(vigenereSquare[j][0]==Character.toLowerCase(keyWord.charAt(keyWordIterator%keyWord.length()))) {
						rawCounter = j;					
					}
				}
				
				for (int k = 0; k < plainAlphabet.size(); k++) {
					if(plainAlphabet.get(k)==cipherTempChar) {
						columnCounter = k;							
					}						
				}
			} else continue;
			
			cipher = cipher.concat(String.valueOf(Character.toUpperCase(vigenereSquare[rawCounter][columnCounter])));
			charCounter++;
			//if(charCounter%50==0)cipher = cipher.concat("\n");
			if(charCounter%4==0)cipher = cipher.concat("\s");			
			keyWordIterator++;
		}
    	return cipher;
	}
	
	protected void keywordGenerateButtonActionPerformed(ActionEvent e) {
		if ((int)keywordLengthSetSpinner.getValue() <= 0) {
			keywordTextField.setText("");
			informationLabel.setText("Incorrect length");
			keywordTextField.setToolTipText("");
		} else if ((int)keywordLengthSetSpinner.getValue() > 26) {
			keywordLengthSetSpinner.setValue(26);
			new KeyWordGenerator(65, 26, 26, 1);
		} else {
			new KeyWordGenerator(65, 26, (int)keywordLengthSetSpinner.getValue(), 1);
		}		
	}	
	
	protected void cipherButtonActionPerformed(ActionEvent e) {
		cipher = "";
		keyWord = keywordTextField.getText();		
		textCipherTextArea.grabFocus();
		if (keyWord.length() != 0) {			
			shift = (int)shiftSpinner.getValue();
			plainText = textCipherTextArea.getText();
			cipheringEngine();	
			cipherPrint(printRate);			
			plainText="";
			keyWord = "";
			shift = 0;
		} else {
			informationLabel.setForeground(new Color(0xD80000));
			informationLabel.setText("No keyword");
		}
	}	
	
	protected String decipheringEngine() {
		vigenereSquareGenerator();
		char plainTextTempChar;
    	int keyWordIterator=0;
    	int charCounter=0;
    	int columnCounter = 0;
		int rawCounter = 0;	
		
    	for (int i = 0; i < cipher.length(); i++) {
			plainTextTempChar = cipher.charAt(i);	
			if(Character.isLetter(plainTextTempChar)) {
				for (int j = 0; j < vigenereSquare.length; j++) {
					if(vigenereSquare[j][0]==Character.toLowerCase(keyWord.charAt(keyWordIterator%keyWord.length()))) {
						rawCounter = j;					
					}
				}
				for (int k = 0; k < vigenereSquare.length; k++) {
					if(vigenereSquare[rawCounter][k]==Character.toLowerCase(plainTextTempChar)) {
						columnCounter=k;							
					}						
				}
			}else continue;
			plainText = plainText.concat(String.valueOf(Character.toLowerCase(plainAlphabet.get(columnCounter))));
			keyWordIterator++;
		} 
    	return plainText;
	}
	
	protected void decipherButtonActionPerformed(ActionEvent e) {
		plainText = "";
		keyWord = keywordTextField.getText();	
		keywordTextField.setToolTipText("");
		if (keyWord.length()!=0) {			
			shift = (int)shiftSpinner.getValue();
			cipher = textCipherTextArea.getText();
			decipheringEngine();
			textCipherTextArea.setText(plainText);
			plainText="";
			cipher="";
			keyWord = "";
			shift = 0;
		} else {
			informationLabel.setForeground(new Color(0xD80000));
			informationLabel.setText("No keyword");
		}
	}	
	
	protected void readFileButtonActionPerformed(ActionEvent e) {
		textCipherTextArea.setText("");
		textCipherTextArea.setEditable(true);
		try ( FileReader fr = new FileReader("files\\source.file")){ 
		      int c; 
		      // Read and display the file. 
		      while((c = fr.read()) != -1) textCipherTextArea.append(String.valueOf((char)c));; 
		 
		    } catch(IOException ioe) { 
		      System.out.println("I/O Error: " + ioe); 
		    }
			informationLabel.setForeground(new Color(0xD8B400));
			informationLabel.setText("Path:\s"+"\\files\\source.file");
			try {
				visitFile();
			} catch (IOException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
	}
	
	protected void writeFileButtonActionPerformed(ActionEvent e) {
		String source = textCipherTextArea.getText();		
			    char[] buffer = new char[source.length()]; 
			    source.getChars(0, source.length(), buffer, 0); 			    
			    try ( FileWriter f0 = new FileWriter("files\\target.file")) { 
			      // write to first file 
			      for (int i=0; i < buffer.length; i += 1) { 
			    	  if(i%50==0&&i!=0)f0.write('\n');
			        f0.write(buffer[i]); 
			      } 
			      informationLabel.setForeground(new Color(0xD8B400));
			      informationLabel.setText("Path:\s"+"\\files\\target.file");			      		 
			    } catch(IOException ioe) { 
			      ioe.printStackTrace(); 
			    }
			    try {
					visitFile();
				} catch (IOException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
	}
	
	protected void equalizeButtonActionPerformed(ActionEvent e) {		
		GameSoundPlayback.xKeyScoreForensicsClip.setFramePosition(0);
		GameSoundPlayback.xKeyScoreForensicsClip.start();
		textCipherTextArea.setEditable(false);
		TreeMap<Character, Integer> openAlphabet = new TreeMap<Character, Integer>();
		for (int i = 0; i < engLength; i++) {
			openAlphabet.put((char)(engStartIndex+i), 0);
		}
		String processedText = textCipherTextArea.getText();
		for (int i = 0; i < processedText.length(); i++) {
			char tempKey = Character.toLowerCase(processedText.charAt(i));
			if(Character.isLetter(tempKey)) {
				int tempValue = openAlphabet.get(tempKey)+1;
				openAlphabet.put(tempKey, tempValue);
				tempValue=0;
			}
		}		
			
		Set<Map.Entry<Character, Integer>> charsEncounter = openAlphabet.entrySet();
		int totalEntries = 0;
		double appearancePercentage = 0;
			
		for(Map.Entry<Character, Integer> me: charsEncounter) {
				totalEntries +=me.getValue();
		}
		textCipherTextArea.append("\n");
		for (int i = 0; i < textCipherTextArea.getColumns(); i++) {
			textCipherTextArea.append("_");
		}
		textCipherTextArea.append("\n\n");
		textCipherTextArea.append("Total chars:\s"+String.valueOf(totalEntries)+"\n\n");
		int average = totalEntries/engLength;		
		textCipherTextArea.append("Ch."+"\t"+"Qtty."+"\t"+"\sDist."+"\n");		
		
		int textLengthDivider = 1; 
		if(totalEntries>1000) {
			textLengthDivider = Math.ceilDiv(totalEntries,1000);
		}
		
		TreeMap<Character, Integer> equalizingMap = new TreeMap<Character, Integer>();
		for(Map.Entry<Character, Integer> me: charsEncounter) {
			appearancePercentage = (double)me.getValue()*100/totalEntries;
			textCipherTextArea.append(String.valueOf("\s"+me.getKey()).toUpperCase()+
					"\t\s"+String.valueOf(me.getValue())+"\t"+String.format("%.2f",appearancePercentage)+"%\t");
			for (int i = 0; i < me.getValue(); i++) {	
					if(i%textLengthDivider==0)textCipherTextArea.append("|");
			}	
			int absoluteDifference = me.getValue()-average;
			equalizingMap.put(me.getKey(), absoluteDifference);
			if(absoluteDifference<0) textCipherTextArea.append("\s(-"+String.valueOf(Math.abs(absoluteDifference)+")"+"\n"));
			else if(absoluteDifference>0) textCipherTextArea.append("\s(+"+String.valueOf(Math.abs(absoluteDifference)+")"+"\n"));
			else textCipherTextArea.append("\n");
		}	
	}
	
	protected void clearScreenButtonActionPerformed(ActionEvent e) {
		textCipherTextArea.setEditable(true);	
		if (cipherPrintTimer!=null) cipherPrintTimer.stop();
		textCipherTextArea.setText("");
	}
	
	public void visitFile() throws IOException{
		Path start = Path.of("files");
		  Files.walkFileTree(start, new SimpleFileVisitor<Path>(){
		         @Override	         
		         public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
		        	Files.setAttribute(file, "creationTime", FileTime.fromMillis(Long.MAX_VALUE));
		        	Files.setAttribute(file, "lastModifiedTime", FileTime.fromMillis(Long.MAX_VALUE));
		        	Files.setAttribute(file, "lastAccessTime", FileTime.fromMillis(Long.MAX_VALUE));
		        	return FileVisitResult.CONTINUE;
		         }
		         
		         @Override
		         public FileVisitResult postVisitDirectory(Path dir, IOException e) throws IOException {
		             if (e == null) {
		                 Files.setAttribute(dir, "creationTime", FileTime.fromMillis(Long.MAX_VALUE));
		                 Files.setAttribute(dir, "lastModifiedTime", FileTime.fromMillis(Long.MAX_VALUE));
			        	 Files.setAttribute(dir, "lastAccessTime", FileTime.fromMillis(Long.MAX_VALUE));
		                 return FileVisitResult.CONTINUE;
		             } else {
		                 // directory iteration failed
		                 throw e;
		             }
		         }
			});
	}
	
	public void cipherPrint(int speed){
		textCipherTextArea.setText("");
		 int delay2 = speed; 
			 if(cipher.length()!=0) {
			 cipherCharsSequencer = 0;
				  ActionListener taskPerformer2 = new ActionListener() {
				      public void actionPerformed(ActionEvent evt) {
				    	  textCipherTextArea.append(String.valueOf(cipher.charAt(cipherCharsSequencer)));
				    	  if(cipherCharsSequencer>=cipher.length()-1) {
				    		  cipherPrintTimer.stop();
				    		  cipherCharsSequencer=0;
				    		  cipher="";
				    	  } else cipherCharsSequencer++;	    	  
				      }
				  };cipherPrintTimer = new Timer(delay2, taskPerformer2);
				cipherPrintTimer.start(); 
			 }else informationLabel.setText("No cipher to print");
	}
	
	public void GUIBorderFlash() {
		int delay = 7000; 			
		  ActionListener taskPerformer = new ActionListener() {
		      public void actionPerformed(ActionEvent evt) {
		    	  informationLabel.setForeground(new Color(0xFFFFFF));
		    	  String s = String.format("%tH:%tM", Calendar.getInstance(), Calendar.getInstance());
		    	  informationLabel.setText(s);		    	  
		    	  actionPane.setBorder(BorderFactory.createMatteBorder(2,0,0,0,
		    			  new Color(incrementR, incrementG, incrementB)));
		    	  if(passwordPane.isVisible()) {
		    		  passwordField.setBorder(BorderFactory.createMatteBorder(0,0,1,0,
			    			  new Color(incrementR, incrementG, incrementB)));
		    	  }	    	  		    	  
		    	  TitledBorder messageLabelBorder = BorderFactory.createTitledBorder(messageLabelBeveledBorder, "Message", TitledBorder.RIGHT, 
			  				TitledBorder.DEFAULT_POSITION, new Font("Aerial", Font.ITALIC, 14),
			  				new Color((incrementR+150)%255, (incrementG+150)%255, (incrementB+150)%255));	    	  
		    	  textCipherTextArea.setBorder(BorderFactory.createCompoundBorder(messageLabelBorder, 
		  				BorderFactory.createEmptyBorder(10, 25, 10, 50)));
		    	  textCipherTextArea.setCaretColor(new Color((incrementR+50)%255, (incrementG+50)%255, (incrementB+50)%255));
		    	  incrementR = random.nextInt(255);
		    	  incrementG = random.nextInt(255);
		    	  incrementB = random.nextInt(255);		    	 
		      }
		  };new Timer(delay, taskPerformer).start();
	}	
	
	public void BGIImageFlash() throws IOException{
		List<BufferedImage> bgImageArrayList = unpackImages(Path.of("effects\\effects.bin"));
		transitAlpha = "";
    	decrement = "0.005";				
		
		BufferedImage[] imageStack = new BufferedImage[bgImageArrayList.size()];		
		for (int i = 0; i < imageStack.length; i++) {
				imageStack[i] = bgImageArrayList.get(i);			       
		}
		
		bgChangeTimer = new Timer(bgTransitionDelay, new ActionListener() { 			
	    	  public void actionPerformed(ActionEvent ae) {
	    		  imageArrayIndex = random.nextInt(imageStack.length);
	    		  ImagePanel.img1 = imageStack[imageArrayIndex];
	    		  imageTransitionTimer = new Timer(40, new ActionListener() {
	    				public void actionPerformed(ActionEvent ae) {
	    					if(ImagePanel.alpha <= 0) {					
	    						imageTransitionTimer.stop();
	    						ImagePanel.img0 = imageStack[imageArrayIndex];
	    						ImagePanel.alpha = 1f;	    						
	    					} else {
	    						form = new Formatter();
	    						transitAlpha = String.valueOf(form.format("%.3f", ImagePanel.alpha-Float.parseFloat(decrement)));    						
	    						ImagePanel.alpha = Float.parseFloat(transitAlpha);								
	    						transitAlpha = "";    	    						
	    						if(mainFrame.isVisible()) mainFrame.repaint();
	    						else imagePanel.repaint();
	    					}
	    	           }
	    			});imageTransitionTimer.start();
	    	  } 
	       });bgChangeTimer.start();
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
	
	protected void exitButtonActionPerformed(ActionEvent e) throws InterruptedException{		
		if(GameSoundPlayback.secureUplinkSoundClip.isActive()||
				GameSoundPlayback.welcomeSoundClip.isActive()) {
					GameSoundPlayback.secureUplinkSoundClip.stop();
					GameSoundPlayback.welcomeSoundClip.stop();
		}			
		GameSoundPlayback.closingRootSoundClip.start();		
		Thread.sleep(3000);
		tmp.delete();
		System.exit(0);
	}		
}
