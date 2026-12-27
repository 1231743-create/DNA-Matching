package algorithm;

import java.util.ArrayList;

import model.ComparisonResult;
import model.Suspect;

public class DNAMatcher {

	private double calculateSimilarity(int lcsLength, int length1, int length2) {
		return (2.0*lcsLength)/(length1+length2)*100;
	}
	
	public ArrayList<ComparisonResult> compareAll(String crimeDNA,ArrayList<Suspect> suspects) {
		ArrayList<ComparisonResult> result =new ArrayList<>();
		LCS algorithm=new LCS();
		
		for (int i=0;i< suspects.size();i++) {
			Suspect suspect = suspects.get(i);
			algorithm.computeLCS(crimeDNA, suspect.getDnaSequence());
			int length =algorithm.lcs.length();
			double similarity =calculateSimilarity(length, crimeDNA.length(),
					suspect.getDnaSequence().length());
			result.add(new ComparisonResult(suspect.getId(), algorithm.lcs, length, similarity));
		}
		return result;
	}
	
	public boolean isValidDNA(String dna) {
		if(dna.isEmpty())
			return false;
		for(int i=0;i<dna.length();i++) {
			char ch =dna.charAt(i);
			if(ch != 'A' && ch != 'C' && ch != 'G' && ch != 'T' )
				return false;
		}
		return true;
	}
}
