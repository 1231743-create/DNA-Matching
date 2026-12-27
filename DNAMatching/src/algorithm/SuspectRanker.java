package algorithm;

import java.util.ArrayList;
import model.ComparisonResult;

public class SuspectRanker {

	public void mergeSort(ArrayList<ComparisonResult> list, int left, int right) {
		if (left < right) {
			int mid = (left + right) / 2;
			mergeSort(list, left, mid);
			mergeSort(list, mid + 1, right);
			merge(list, left, mid, right);
		}
	}

	private void merge(ArrayList<ComparisonResult> list, int left, int mid, int right) {
		ArrayList<ComparisonResult> temp = new ArrayList<>();
		int i = left;
		int j = mid + 1;
		while (i <= mid && j <= right) {

			if (list.get(i).getSimilarity() >= list.get(j).getSimilarity()) {
				temp.add(list.get(i));
				i++;
			} else {
				temp.add(list.get(j));
				j++;
			}
		}
		while (i <= mid) {
			temp.add(list.get(i));
			i++;
		}
		while (j <= right) {
			temp.add(list.get(j));
			j++;
		}

		for (int k = 0; k < temp.size(); k++) {
			list.set(left + k, temp.get(k));
		}
	}

	public int countTopCandidates(ArrayList<ComparisonResult> sorted) {
		int count = Math.min(3, sorted.size());// 2 or 1
		while (count < sorted.size() && 
				sorted.get(count).getSimilarity() == sorted.get(count - 1).getSimilarity()) {
			count++;
		}
		return count;
	}
	
}
