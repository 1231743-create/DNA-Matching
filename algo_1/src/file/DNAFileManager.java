package file;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

import algorithm.DNAMatcher;
import model.Suspect;

public class DNAFileManager {

	private DNAMatcher matcher = new DNAMatcher();
	
	public String loadCrimeDNA(File file) throws IOException {
		
		StringBuilder dna = new StringBuilder();
		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
			String line;
			while ((line = reader.readLine()) != null) {
				dna.append(line.trim());
			}
		}
		
		String sequence = dna.toString();
		if (!matcher.isValidDNA(sequence)) {
			throw new IllegalArgumentException("Invalid crime scene DNA file");
		}
		return sequence;
	}

	public ArrayList<Suspect> loadSuspects(File file) throws IOException {
		
		ArrayList<Suspect> suspects = new ArrayList<>();
		ArrayList<String> ids = new ArrayList<>();
		
		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
			
			String line;
			int lineNumber = 0;
			
			while ((line = reader.readLine()) != null) {
			
				lineNumber++;
				if (line.trim().isEmpty()) {
					continue;
				}
				
				String[] data = line.split(",", -1);
				if (data.length != 2) {
					continue;
				}
				
				String id = data[0].trim();
				String dna = data[1].trim();
				if (id.isEmpty()||!matcher.isValidDNA(dna)) {
					continue;
				}
				if (ids.contains(id)) {
					continue;
				}
				
				ids.add(id);
				suspects.add(new Suspect(id, dna));
			}
		}

		if(suspects.isEmpty()) {
			throw new IllegalArgumentException("Empty !\nNo valid suspect found");
		}
		return suspects;
	}
}
