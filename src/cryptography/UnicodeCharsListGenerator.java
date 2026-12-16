package cryptography;

import java.io.FileWriter;
import java.nio.file.Files;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

public class UnicodeCharsListGenerator {
		//TreeMap for the natural order integrity
		private static TreeMap<Integer, String> unicodeTreeMap = new TreeMap<Integer, String>();	
		//SortedMap created to put TreeMap's submap in calling tailMap() method from SortedMap<K, V> class;
		private static SortedMap<Integer, String> eTreeMap = new TreeMap<Integer, String>();
		//Set created to be able to iterate over the Map's entries since SortedMap is not Iterable;
		private static Set<Map.Entry<Integer, String>> unicodeSet;
		
		public UnicodeCharsListGenerator() {			
			unicodCharsGeneratorEngine();
		}
		
		public void unicodCharsGeneratorEngine() {
			for(int i = 0; i<=Character.MAX_VALUE; i++) {
	    		unicodeTreeMap.put((Integer)i, Character.getName(i));
	    	} 
			
			eTreeMap = unicodeTreeMap.headMap(unicodeTreeMap.size()+1);
			unicodeSet = eTreeMap.entrySet();
			
			try (FileWriter fr = new FileWriter(PathsReferenceList.unicodeCharSetPath.toString())) {
	    		for(Map.Entry<Integer, String> me: unicodeSet) {
	        		fr.write(me.getKey() + "=" + me.getValue() + "\r");
	    		}
			} catch (Exception e) {
				
			}
			unicodeSet.clear();
		}
}
