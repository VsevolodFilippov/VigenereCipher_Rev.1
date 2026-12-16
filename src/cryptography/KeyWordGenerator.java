package cryptography;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class KeyWordGenerator {
	private final int initialCodePoint;
	private final int alphabetLength;	
	private TreeMap<Integer, String> unicodeCharsMap;
	private TreeMap<Integer, String> charSequenceExceptionMap;	
	private TreeMap<Integer, String> dictionaryMap;
	private int maxWordLength;
	private Set<Map.Entry<Integer, String>> charSequenceExceptionSet;
	private Set<Map.Entry<Integer, String>> unicodeCharsSet;
	private Set<Map.Entry<Integer, String>> dictionarySet;
	private ArrayList baseAlphabetArrayList;	
	private ArrayList vowelsArrayList;
	private ArrayList consonantsArrayList;		
	private String keyWord;
	private Random r;
	long totalDuration;
	
	public KeyWordGenerator(int initialCodePoint, int alphabetLength, int maxWordLength) {
		this.initialCodePoint = initialCodePoint;
		this.alphabetLength = alphabetLength;
		//up to twenty six letters 
		this.maxWordLength = maxWordLength;		
		dictionaryMap = new TreeMap<Integer, String>();	
		charSequenceExceptionMap = new TreeMap<Integer, String>();
		unicodeCharsMap = new TreeMap<Integer, String>();		
		unicodeEntriesFileReader();	
		long startTime = System.currentTimeMillis();
		dictionaryBuilder();			
		long endTime = System.currentTimeMillis();
		totalDuration = endTime - startTime;		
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
			if(me.getKey()>=initialCodePoint&&me.getKey()<=initialCodePoint+alphabetLength-1) {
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
		int key = 1;
		int match = 0;
		for (;;) {
			wordGenerator();			
			if(!dictionaryMap.containsValue(keyWord)) {
				dictionaryMap.put(key, keyWord);
				key++;
			} else {
				match++;
				System.out.println("Match #:\s"+match);
				continue;
			}
			if(key == 2) break;
		}
		VigenereCipher.keywordTextField.setText(dictionaryMap.get(1));
		VigenereCipher.informationLabel.setText("KeyWord created");		
		dictionaryMap.clear();			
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
			if (keyWord.length()==0) {
				keyWord+=tempKey;
				tempKey = "";
			}else if(keyWord.length()>0) {
				pat = Pattern.compile("[" + meta.concat(exceptionString) + "]");
				mat = pat.matcher(tempKey);
				b = mat.matches();	
				if(!b) {
					keyWord+=tempKey;
					tempKey = "";
				}
			}else continue;					
		}while(keyWord.length()!=maxWordLength);	
		return keyWord;
	}
}
