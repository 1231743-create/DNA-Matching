package screens;

import java.io.File;
import java.util.ArrayList;

import algorithm.DNAMatcher;
import algorithm.SuspectRanker;
import file.DNAFileManager;
import model.ComparisonResult;
import model.Suspect;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class MainScreen extends VBox {

	private TextArea crimeDNA = new TextArea();

	private Button loadCrimeBtn = new Button("Load Crime DNA");
	private Button loadSuspectsBtn = new Button("Load Suspects");
	private Button compareBtn = new Button("Compare DNA");

	private Label status = new Label("Enter or load Crime Scene DNA.");

	private ArrayList<Suspect> suspects = new ArrayList<>();

	private DNAFileManager fileManager = new DNAFileManager();
	private DNAMatcher matcher = new DNAMatcher();
	private SuspectRanker ranker = new SuspectRanker();

	private ResultsPanel resultsPanel = new ResultsPanel();
	private DPVisualizationPanel dpPanel = new DPVisualizationPanel();

	private String crimeSequence = "";

	public MainScreen() {

		setStyle(Styles.PAGE);

		Label title = new Label("Forensic DNA Matching System");
		title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

		VBox header = new VBox(3);
		header.setPadding(new Insets(15));
		header.setStyle(Styles.HEADER);
		header.getChildren().addAll(title);

		Label inputTitle = new Label("Crime Scene DNA");
		inputTitle.setStyle(Styles.CARD_TITLE);

		crimeDNA.setPromptText("Type the DNA sequence (A, C, G, T) or load it from a text file");
		crimeDNA.setPrefRowCount(2);
		crimeDNA.setWrapText(true);

		loadCrimeBtn.setStyle(Styles.BUTTON);
		loadSuspectsBtn.setStyle(Styles.BUTTON);
		compareBtn.setStyle(Styles.PRIMARY_BUTTON);

		status.setStyle(Styles.HINT);

		HBox buttons = new HBox(10);
		buttons.getChildren().addAll(loadCrimeBtn, loadSuspectsBtn, compareBtn);

		VBox inputCard = new VBox(10);
		inputCard.setPadding(new Insets(15));
		inputCard.setStyle(Styles.CARD);
		inputCard.getChildren().addAll(inputTitle, crimeDNA, buttons, status);

		// results (left) and DP table (right)
		HBox bottomPanel = new HBox(15);
		resultsPanel.setPrefWidth(540);
		dpPanel.setPrefWidth(640);

		bottomPanel.getChildren().addAll(resultsPanel, dpPanel);

		VBox content = new VBox(15);
		content.setPadding(new Insets(15));
		content.getChildren().addAll(inputCard, bottomPanel);

		VBox.setVgrow(content, Priority.ALWAYS);

		getChildren().addAll(header, content);

		loadCrimeBtn.setOnAction(e -> loadCrimeDNA());
		loadSuspectsBtn.setOnAction(e -> loadSuspects());
		compareBtn.setOnAction(e -> compareDNA());

		crimeDNA.textProperty().addListener((observable, oldValue, newValue) -> {

			crimeSequence = newValue.trim();

			clearResults();
			updateCompareButton();

		});

		resultsPanel.getResultTable().getSelectionModel().selectedItemProperty()
				.addListener((observable, oldValue, newValue) -> {

					if (newValue == null) {
						return;
					}

					Suspect selected = findSuspect(newValue.getSuspectId());

					if (selected != null) {
						dpPanel.showDPTable(crimeSequence, selected);
					}
				});

		loadSuspectsBtn.setDisable(true);
		compareBtn.setDisable(true);
	}

	private void loadCrimeDNA() {

		FileChooser chooser = new FileChooser();
		chooser.setTitle("Select Crime DNA File");
		chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

		File file = chooser.showOpenDialog(getScene().getWindow());

		if (file == null) {
			return;
		}

		try {

			String loadedDNA = fileManager.loadCrimeDNA(file);

			if (!matcher.isValidDNA(loadedDNA)) {
				showError("Invalid DNA", "The file contains an invalid DNA sequence.");
				return;
			}

			crimeDNA.setText(loadedDNA);
			crimeSequence = loadedDNA.trim();

			status.setText("Crime DNA loaded successfully. Length: " + crimeSequence.length());

			updateCompareButton();

		} catch (Exception e) {

			showError("File Error", e.getMessage());

		}
	}

	private void loadSuspects() {

		FileChooser chooser = new FileChooser();
		chooser.setTitle("Select Suspects File");
		chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text and CSV Files", "*.txt", "*.csv"));

		File file = chooser.showOpenDialog(getScene().getWindow());

		if (file == null) {
			return;
		}

		try {

			ArrayList<Suspect> loadedSuspects = fileManager.loadSuspects(file);

			if (loadedSuspects.isEmpty()) {
				showError("No Suspects", "No valid suspects were found in the file.");
				return;
			}

			suspects = loadedSuspects;

			int shortest = suspects.get(0).getDnaSequence().length();
			int longest = shortest;

			for (int i = 1; i < suspects.size(); i++) {

				int length = suspects.get(i).getDnaSequence().length();

				if (length < shortest) {
					shortest = length;
				}
				if (length > longest) {
					longest = length;
				}
			}

			status.setText(suspects.size() + " suspects loaded ");

			clearResults();
			updateCompareButton();

		} catch (Exception e) {
			showError("File Error", e.getMessage());

		}
	}

	private void updateCompareButton() {

		boolean validDNA = matcher.isValidDNA(crimeSequence);

		loadSuspectsBtn.setDisable(!validDNA);
		compareBtn.setDisable(!validDNA || suspects.isEmpty());

	}

	private void clearResults() {

		resultsPanel.clear();
		dpPanel.clear();

	}

	private void compareDNA() {

		crimeSequence = crimeDNA.getText().trim();
		if (!matcher.isValidDNA(crimeSequence)) {
			showError("Invalid DNA", "Please enter a valid DNA sequence.");
			return;
		}
		if (suspects.isEmpty()) {
			showError("No Suspects", "Please load the suspects file first.");
			return;
		}
		ArrayList<ComparisonResult> results = matcher.compareAll(crimeSequence, suspects);

		if (results.isEmpty()) {
			showError("No Results", "No comparison results were generated.");
			return;
		}

		ranker.mergeSort(results, 0, results.size() - 1);
		int topCount = ranker.countTopCandidates(results);

		// showResults selects the first row, and that selection shows its DP table
		resultsPanel.showResults(results, topCount, suspects);
		status.setText("Suspects: "+ suspects.size());

	}

	private Suspect findSuspect(String suspectId) {
		for (int i = 0; i < suspects.size(); i++) {
			if (suspects.get(i).getId().equals(suspectId)) {
				return suspects.get(i);
			}
		}
		return null;
	}

	private void showError(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.ERROR);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();

	}
}