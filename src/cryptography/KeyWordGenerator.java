package cryptography;

import java.awt.Color;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JLabel;

public class KeyWordGenerator implements Runnable {
	private final int initialCodePoint;
	private final int alphabetLength;	
	private TreeMap<Integer, String> unicodeCharsMap;
	private TreeMap<Integer, String> charSequenceExceptionMap;	
	protected static TreeMap<Integer, String> dictionaryMap;
	private int maxWordLength;
	private Set<Map.Entry<Integer, String>> charSequenceExceptionSet;
	private Set<Map.Entry<Integer, String>> unicodeCharsSet;
	private Set<Map.Entry<Integer, String>> dictionarySet;
	private ArrayList baseAlphabetArrayList;	
	private ArrayList vowelsArrayList;
	private ArrayList consonantsArrayList;		
	private String keyWord;
	private int dictionaryEntries;
	private Random r;
	private long totalDuration;
	private Thread keyWordGeneratorThread;
	private long startTime;
	private long timeElapsed;
	protected static long assessedEndTime;
	
	public KeyWordGenerator(int initialCodePoint, int alphabetLength, int maxWordLength, int dictionaryEntries) {
		keyWordGeneratorThread = new Thread(this, "kwgThread");
		keyWordGeneratorThread.setDaemon(true);
		keyWordGeneratorThread.start();
		this.initialCodePoint = initialCodePoint;
		this.alphabetLength = alphabetLength;
		//up to twenty six letters 
		this.maxWordLength = maxWordLength;		
		dictionaryMap = new TreeMap<Integer, String>();	
		charSequenceExceptionMap = new TreeMap<Integer, String>();
		unicodeCharsMap = new TreeMap<Integer, String>();	
		this.dictionaryEntries = dictionaryEntries;
	}
	
	public void run() {				
		if (dictionaryEntries > 1) {
			startTime = System.currentTimeMillis();	
			DictionaryCompositionDialog.compositionSeqeunce = true;			
			DictionaryCompositionDialog.dictionaryCompositionLaunchButton.setEnabled(false);	
			DictionaryCompositionDialog.dictionaryVolumeSlider.setVisible(false);
			DictionaryCompositionDialog.keywordLengthSlider.setVisible(false);
			unicodeEntriesFileReader();
			dictionaryBuilder();
			writeDictionary();
			try {
				visitFile();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			DictionaryCompositionDialog.dictionaryVolumeLabel.setText("Complete");
			try {
				keyWordGeneratorThread.sleep(2000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}		
			long endTime = System.currentTimeMillis();
			totalDuration = endTime - startTime;
			DictionaryCompositionDialog.compositionSeqeunce = false;
			DictionaryCompositionDialog.dictionaryVolumeLabel.setText(String.valueOf(dictionaryEntries));
			DictionaryCompositionDialog.keywordLengthLabel.setText(String.valueOf((int)Math.round(totalDuration/1000)) + "\ssec.");			
			DictionaryCompositionDialog.dictionaryCompositionLaunchButton.setEnabled(true);	
			DictionaryCompositionDialog.dictionaryVolumeSlider.setVisible(true);
			DictionaryCompositionDialog.keywordLengthSlider.setVisible(true);
		} else {			
			unicodeEntriesFileReader();
			dictionaryBuilder();								
		}			
	}
	
	public void unicodeEntriesFileReader() {
		if(!Files.isRegularFile(PathsReferenceList.unicodeCharSetPath)) {
			new UnicodeCharsListGenerator();
		}		
		String key = "";
		String value = "";
		String tempKey = "";		
		// Obtain channel to the file within a try-with-resources block. 
		try (FileChannel fChan = (FileChannel)Files.newByteChannel(PathsReferenceList.unicodeCharSetPath)) { 
			// Get the size of the file. 
			long fSize = fChan.size(); 
			// Now, map the file into a buffer. 
			MappedByteBuffer mBuf = fChan.map(FileChannel.MapMode.READ_ONLY, 0, fSize); 
			// Read and display bytes from buffer. 
			for(int i=0; i < fSize; i++) { 			
				char c = (char)mBuf.get();
				if (c!='='&&c!='\r')tempKey = tempKey.concat(String.valueOf(c));				
				if(c=='=') {					
					key=tempKey;					
					tempKey = "";
				}
				if(c=='\r') {					
					value=tempKey;
					tempKey = "";
					unicodeCharsMap.put(Integer.parseInt(key), value);
				}			
			}	     	
		} catch(InvalidPathException e) { 
			System.out.println("Path Error " + e); 
		}catch (IOException e) { 
			System.out.println("I/O Error " + e); 
		}					
	}
	
	public void dictionaryBuilder() {				
		unicodeCharsSet=unicodeCharsMap.entrySet();	
		baseAlphabetArrayList = new ArrayList();
		for (Map.Entry<Integer, String> me : unicodeCharsSet) {
			if(me.getKey() >= initialCodePoint && me.getKey() <= initialCodePoint+alphabetLength-1) {
				baseAlphabetArrayList.add((char)Character.codePointOf(me.getValue().toString()));
			}			
		}
		String tempPattern = "";
		for (int i = 0; i < baseAlphabetArrayList.size(); i++) {
			for (int j = 0; j < 3; j++) {
				tempPattern+=baseAlphabetArrayList.get(i);
			}						
			charSequenceExceptionMap.put(i, tempPattern);			
			tempPattern = "";
		}
		charSequenceExceptionSet = charSequenceExceptionMap.entrySet();
		// Exclusion Patterns
		char[] vowelsArray = {'A','E','I','O','U','Y'};
		vowelsArrayList = new ArrayList();
		for (int i = 0; i < vowelsArray.length; i++) vowelsArrayList.add(vowelsArray[i]);
		for (int i = 0; i < vowelsArray.length; i++) vowelsArray[i] = 0;			
		consonantsArrayList = new ArrayList();
		consonantsArrayList.addAll(baseAlphabetArrayList);
		consonantsArrayList.removeAll(vowelsArrayList);
		int key = 0;
		int match = 0;
		for (;;) {
			wordGenerator();			
			if(!dictionaryMap.containsValue(keyWord)) {
				dictionaryMap.put(key, keyWord);
				key++;				
				if (dictionaryEntries > 1) {
					timeElapsed = (System.currentTimeMillis() - startTime) / 1000;					
					if(timeElapsed > 0) {
						assessedEndTime = (dictionaryEntries - key) / (key / timeElapsed);
						String hours = "";
						String minutes = "";
						String seconds = "";
						int totalSeconds = (int)assessedEndTime;
						int h = (int)Math.abs(totalSeconds / 3600);
						int m = (int)Math.abs((totalSeconds - h * 3600) / 60);
						int s = (int)(totalSeconds - h * 3600 - m * 60);
						if(h < 10) {
							hours = String.valueOf("0" + h);
						} else {
							hours = String.valueOf(h);
						}
						if(m < 10) {
							minutes = String.valueOf("0" + m);
						} else {
							minutes = String.valueOf(m);
						}
						if(s < 10) {
							seconds = String.valueOf("0" + s);
						} else {
							seconds = String.valueOf(s);
						}
						DictionaryCompositionDialog.informationLabel.setText("Time left:\s" +
								hours + "\s:\s" + minutes + "\s:\s" + seconds);						
					}
					DictionaryCompositionDialog.dictionaryVolumeLabel.setText(String.valueOf(key));
					DictionaryCompositionDialog.keywordLengthLabel.
						setText(String.valueOf((key*100/dictionaryEntries) + "\s%"));
				}				
				if (dictionaryEntries <= 5000) {
					try {
						keyWordGeneratorThread.sleep(1);
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}				
			} else {
				match++;
				System.out.println("Match #:\s" + match);
				continue;
			}
			if(key == dictionaryEntries || DialogPanel.dialogActive == false) break;			
		}
		if (dictionaryEntries == 1) {
			VigenereCipher.keywordTextField.setText(dictionaryMap.get(0));				
			VigenereCipher.keywordTextField.setToolTipText(dictionaryMap.get(0));
			VigenereCipher.informationLabel.setText("KeyWord created");		
			dictionaryMap.clear();
		}					
	}
	
	public String wordGenerator() {
		keyWord = "";	
		r = new Random();		
		String tempKey;
		String meta = "^";
		String exceptionString = "";		
		Pattern pat;
		Matcher mat;				
		boolean b;		
		do {
			tempKey = String.valueOf(baseAlphabetArrayList.get(r.nextInt(baseAlphabetArrayList.size())));			
			if(!exceptionString.contains(tempKey))exceptionString+=tempKey;
			else continue;			
			if (keyWord.length() == 0) {
				keyWord+=tempKey;
				tempKey = "";
			}else if(keyWord.length() > 0) {
				pat = Pattern.compile("[" + meta.concat(exceptionString) + "]");
				mat = pat.matcher(tempKey);
				b = mat.matches();	
				if(!b) {
					keyWord += tempKey;
					tempKey = "";
				}
			}else continue;					
		}while(keyWord.length() != maxWordLength);	
		return keyWord;
	}
	
	public void writeDictionary() {
		dictionarySet = dictionaryMap.entrySet();
		try (FileWriter fr = new FileWriter(PathsReferenceList.dictionaryPath.toString() + ".txt")) {
    		for(Map.Entry<Integer, String> me: dictionarySet) {
        		fr.write(me.getKey()+1 + ":\s" + me.getValue() + "\r");
    		}
		} catch (Exception e) {
			e.printStackTrace();
		}
		dictionarySet.clear();		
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
}
