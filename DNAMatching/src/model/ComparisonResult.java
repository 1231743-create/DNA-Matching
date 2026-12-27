package model;

public class ComparisonResult {

	private String suspectId;
	private String lcs;
	private int lcsLength;
	private double similarity;
	
	public ComparisonResult(String suspectId, String lcs, int lcsLength, double similarity) {
		super();
		this.suspectId = suspectId;
		this.lcs = lcs;
		this.lcsLength = lcsLength;
		this.similarity = similarity;
	}

	public String getSuspectId() {
		return suspectId;
	}
	public String getLcs() {
		return lcs;
	}
	public int getLcsLength() {
		return lcsLength;
	}
	public double getSimilarity() {
		return similarity;
	}
}
