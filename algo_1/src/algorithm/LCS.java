package algorithm;

public class LCS {

	public int[][] c;
	public char[][] b;
	public String lcs;

	public void computeLCS(String x, String y) {

		int m = x.length();
		int n = y.length();

		c = new int[m + 1][n + 1];
		b = new char[m + 1][n + 1];

		for (int i = 1; i <= m; i++) {
			c[i][0] = 0;
		}
		for (int j = 1; j <= n; j++) {
			c[0][j] = 0;
		}

		for (int i = 1; i <= m; i++) {
			for (int j = 1; j <= n; j++) {

				if (x.charAt(i - 1) == y.charAt(j - 1)) {
					c[i][j] = c[i - 1][j - 1] + 1;
					b[i][j] = 'D';

				} else {

					if (c[i][j - 1] > c[i - 1][j]) {
						c[i][j] = c[i][j - 1];
						b[i][j] = 'L';
					} else {
						c[i][j] = c[i - 1][j];
						b[i][j] = 'U';
					}
				}
			}
		}

		StringBuilder result = new StringBuilder();
		printLCS(b, x, m, n, result);
		lcs = result.toString();
	}

	public void printLCS(char[][] b, String x, int i, int j, StringBuilder result) {

		if (i == 0 || j == 0) {
			return;
		}

		if (b[i][j] == 'D') {
			printLCS(b, x, i - 1, j - 1, result);
			result.append(x.charAt(i - 1));
		} else if (b[i][j] == 'U') {
			printLCS(b, x, i - 1, j, result);
		} else {
			printLCS(b, x, i, j - 1, result);

		}
	}
}
