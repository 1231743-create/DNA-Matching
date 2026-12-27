package screens;

import algorithm.LCS;
import model.Suspect;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class DPVisualizationPanel extends VBox {

	// colors
	private static final String CURRENT = "#FFB74D";
	private static final String USED = "#CFE8FF";
	private static final String MATCH = "#FFF0C2";
	private static final String PATH = "#A9D8C9";
	private static final String HEADER = "#E3EAF0";
	private static final String HEADER_ACTIVE = "#FFE082";

	private GridPane dpGrid = new GridPane();
	private Label title = new Label("DP Table");
	private Label stepLabel = new Label("");

	private Button prevBtn = new Button("Previous");
	private Button nextBtn = new Button("Next");

	private Label[][] cells;
	private Label[] rowHeaders;
	private Label[] colHeaders;

	// data of the selected comparison
	private LCS lcs;
	private String x = "";
	private String y = "";
	private int m;
	private int n;

	//empty table,then m*n = fill the table, then one step for each traceback cell
	private int step;
	private int fillSteps;
	private int totalSteps;

	private int[] pathI;
	private int[] pathJ;
	private int pathLength;
	
	public DPVisualizationPanel() {

		setSpacing(10);
		setPadding(new Insets(15));

		title.setStyle(Styles.CARD_TITLE);

		Label arrows = new Label(" ↖ diag+1 = characters equal   ,   ↑ max = Up is the max   ,   ← max = Left is the max");
		arrows.setStyle(Styles.HINT);

		HBox controls = new HBox(10);
		controls.setAlignment(Pos.CENTER_LEFT);
		controls.getChildren().addAll(prevBtn, nextBtn, stepLabel);

		prevBtn.setStyle(Styles.BUTTON);
		nextBtn.setStyle(Styles.PRIMARY_BUTTON);
	
		ScrollPane scrollPane = new ScrollPane(dpGrid);
		VBox.setVgrow(scrollPane, Priority.ALWAYS);

		getChildren().addAll(title, arrows, controls, scrollPane);

		prevBtn.setOnAction(e -> goToStep(step - 1));
		nextBtn.setOnAction(e -> goToStep(step + 1));
		clear();
	}

	// ----------------------------------------------------------------

	public void showDPTable(String crimeDNA, Suspect suspect) {

		x = crimeDNA;
		y = suspect.getDnaSequence();
		m = x.length();
		n = y.length();

		lcs = new LCS();
		lcs.computeLCS(x, y);

		findTracebackPath();

		fillSteps = m * n;
		totalSteps = fillSteps + pathLength;
		step = 0;

		title.setText("DP Table" );

		buildGrid();
		refresh();
		
	}

	public void startVis() {
		
	}
	public void clear() {

		dpGrid.getChildren().clear();

		lcs = null;
		step = 0;
		fillSteps = 0;
		totalSteps = 0;
		title.setText("DP Table");
		updateButtons();
	}

	// follows the arrows from the last cell back to the first, and remembers the cells it visits
	private void findTracebackPath() {

		pathI = new int[m + n];
		pathJ = new int[m + n];
		pathLength = 0;

		int i = m;
		int j = n;

		while (i > 0 && j > 0) {

			pathI[pathLength] = i;
			pathJ[pathLength] = j;
			pathLength++;

			if (lcs.b[i][j] == 'D') {
				i--;
				j--;
			} else if (lcs.b[i][j] == 'U') {
				i--;
			} else {
				j--;
			}
		}
	}

	// creates all the labels once; refresh() only changes their text and color
	private void buildGrid() {

		dpGrid.getChildren().clear();

		cells = new Label[m + 1][n + 1];
		rowHeaders = new Label[m + 1];
		colHeaders = new Label[n + 1];

		dpGrid.add(makeCell(), 0, 0);

		for (int j = 0; j <= n; j++) {

			colHeaders[j] = makeCell();

			if (j == 0) {
				colHeaders[j].setText("0");
			} else {
				colHeaders[j].setText(y.charAt(j - 1) + " (" + j + ")");
			}

			dpGrid.add(colHeaders[j], j + 1, 0);
		}

		for (int i = 0; i <= m; i++) {

			rowHeaders[i] = makeCell();

			if (i == 0) {
				rowHeaders[i].setText("0");
			} else {
				rowHeaders[i].setText(x.charAt(i - 1) + " (" + i + ")");
			}

			dpGrid.add(rowHeaders[i], 0, i + 1);

			for (int j = 0; j <= n; j++) {

				cells[i][j] = makeCell();
				dpGrid.add(cells[i][j], j + 1, i + 1);
			}
		}
	}

	private Label makeCell() {

		Label cell = new Label(" ");

		cell.setPrefWidth(75);
		cell.setMinWidth(75);
		cell.setMaxWidth(75);
		cell.setPrefHeight(46);
		cell.setStyle("-fx-text-alignment: center;");
		cell.setAlignment(Pos.CENTER);

		return cell;
	}

	// ----------------------------------------------------------------

	private void goToStep(int newStep) {

		if (lcs == null) {
			return;
		}
		if (newStep < 0 || newStep > totalSteps) {
			return;
		}
	
		step = newStep;
		refresh();
	}

	// draws the table as it looks at the current step
	private void refresh() {

		int filled = Math.min(step, fillSteps); // how many cells are already calculated
		int traced = Math.max(0, step - fillSteps); // how many cells of the path are already shown
		

		int curI = -1;
		int curJ = -1;

		if (step >= 1 && step <= fillSteps) {
			curI = (step - 1) / n + 1;
			curJ = (step - 1) % n + 1;
		}

		// the cells that were used to calculate it
		int use1I = -1;
		int use1J = -1;
		int use2I = -1;
		int use2J = -1;

		if (curI > 0) {

			if (x.charAt(curI - 1) == y.charAt(curJ - 1)) {
				use1I = curI - 1; // diagonal
				use1J = curJ - 1;
			} else {
				use1I = curI; // left
				use1J = curJ - 1;
				use2I = curI - 1; // up
				use2J = curJ;
			}
		}


		int activeI = curI;
		int activeJ = curJ;

		if (traced > 0) {
			activeI = pathI[traced - 1];
			activeJ = pathJ[traced - 1];
		}

		boolean[][] onPath = new boolean[m + 1][n + 1];

		for (int t = 0; t < traced; t++) {
			onPath[pathI[t]][pathJ[t]] = true;
		}

		// headers
		for (int j = 0; j <= n; j++) {
			colHeaders[j].setStyle(cellStyle(j == activeJ ? HEADER_ACTIVE : HEADER));
		}

		for (int i = 0; i <= m; i++) {
			rowHeaders[i].setStyle(cellStyle(i == activeI ? HEADER_ACTIVE : HEADER));
		}

		// cells
		for (int i = 0; i <= m; i++) {
			for (int j = 0; j <= n; j++) {

				String text = "";
				String color = "#FFFFFF";

				if (i == 0 || j == 0) {

					text = "0";
					color = "#F7F9FA";

				} else if ((i - 1) * n + (j - 1) < filled) {

					text = lcs.c[i][j] + "\n" + cellTag(lcs.b[i][j]);

					if (lcs.b[i][j] == 'D') {
						color = MATCH;
					}
				}

				if (onPath[i][j]) {
					color = PATH;
				}

				if ((i == use1I && j == use1J) || (i == use2I && j == use2J)) {
					color = USED;
				}

				if (i == activeI && j == activeJ) {
					color = CURRENT;
				}

				cells[i][j].setText(text);
				cells[i][j].setStyle(cellStyle(color));
			}
		}
		updateButtons();
	}

	private void updateButtons() {

	    boolean loaded = lcs != null;

	    prevBtn.setDisable(!loaded || step == 0);
	    nextBtn.setDisable(!loaded || step >= totalSteps);

	
	}

	private String lcsSoFar(int traced) {

		String result = "";

		for (int t = 0; t < traced; t++) {

			int i = pathI[t];
			int j = pathJ[t];

			if (lcs.b[i][j] == 'D') {
				result = x.charAt(i - 1) + result;
			}
		}
		return result;
	}

	// ---------------------------------------------------------------


	private String cellTag(char direction) {

		if (direction == 'D') {
			return "↖ diag+1";
		} else if (direction == 'U') {
			return "↑ max";
		} else if (direction == 'L') {
			return "← max";
		}
		return "";
	}

	private String arrow(char direction) {

		if (direction == 'D') {
			return " ↖";
		} else if (direction == 'U') {
			return " ↑";
		} else if (direction == 'L') {
			return " ←";
		}
		return "";
	}

	private String cellStyle(String color) {

		return "-fx-border-color: #B8C5CE; -fx-border-width: 0.5; -fx-font-weight: bold; "
				+ "-fx-text-alignment: center; -fx-background-color: " + color + ";";
	}

	private Label legendItem(String text, String color) {

		Label label = new Label(text);
		label.setPadding(new Insets(5));
		label.setStyle("-fx-background-color: " + color + "; -fx-border-color: #B8C5CE; -fx-font-size: 11px;");

		return label;
	}
}