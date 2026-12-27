package screens;

import java.util.ArrayList;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import model.ComparisonResult;
import model.Suspect;

public class ResultsPanel extends VBox {

	private TableView<ComparisonResult> resultTable = new TableView<>();

	private Label countLabel = new Label("No comparison yet.");
	private Label tieLabel = new Label("");

	private int topCount = 0;

	private ArrayList<Suspect> suspects = new ArrayList<>();

	public ResultsPanel() {

		setSpacing(10);
		setPadding(new Insets(15));

		Label title = new Label("Comparison Results");
		title.setStyle(Styles.CARD_TITLE);

		tieLabel.setWrapText(true);
		tieLabel.setStyle("-fx-text-fill: #B26A00; -fx-font-weight: bold;");

		createTable();

		VBox.setVgrow(resultTable, Priority.ALWAYS);

		getChildren().addAll(title, countLabel, resultTable, tieLabel);
	}

	private void createTable() {

		TableColumn<ComparisonResult, String> rankColumn = new TableColumn<>("Rank");
		rankColumn.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(rankOf(data.getValue()))));

		TableColumn<ComparisonResult, String> idColumn = new TableColumn<>("Suspect ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("suspectId"));

		TableColumn<ComparisonResult, String> dnaLengthColumn = new TableColumn<>("DNA Length");
		dnaLengthColumn.setCellValueFactory(
				data -> new SimpleStringProperty(String.valueOf(lengthOf(data.getValue().getSuspectId()))));

		TableColumn<ComparisonResult, Integer> lcsLengthColumn = new TableColumn<>("LCS Length");
		lcsLengthColumn.setCellValueFactory(new PropertyValueFactory<>("lcsLength"));

		TableColumn<ComparisonResult, String> similarityColumn = new TableColumn<>("Similarity");
		similarityColumn.setCellValueFactory(
				data -> new SimpleStringProperty(String.format("%.2f%%", data.getValue().getSimilarity())));

		TableColumn<ComparisonResult, String> lcsColumn = new TableColumn<>("Common Subsequence");
		lcsColumn.setCellValueFactory(new PropertyValueFactory<>("lcs"));

		rankColumn.setPrefWidth(50);
		idColumn.setPrefWidth(90);
		dnaLengthColumn.setPrefWidth(90);
		lcsLengthColumn.setPrefWidth(90);
		similarityColumn.setPrefWidth(90);
		lcsColumn.setPrefWidth(220);

		rankColumn.setSortable(false);
		idColumn.setSortable(false);
		dnaLengthColumn.setSortable(false);
		lcsLengthColumn.setSortable(false);
		similarityColumn.setSortable(false);
		lcsColumn.setSortable(false);

		resultTable.getColumns().add(rankColumn);
		resultTable.getColumns().add(idColumn);
		resultTable.getColumns().add(dnaLengthColumn);
		resultTable.getColumns().add(lcsLengthColumn);
		resultTable.getColumns().add(similarityColumn);
		resultTable.getColumns().add(lcsColumn);

		resultTable.setPrefHeight(500);

		resultTable.setRowFactory(tv -> {

			TableRow<ComparisonResult> row = new TableRow<ComparisonResult>() {

				@Override
				protected void updateItem(ComparisonResult item, boolean empty) {
					super.updateItem(item, empty);
					paintRow(this);
				}
			};
			row.selectedProperty().addListener((observable, oldValue, newValue) -> paintRow(row));
			return row;
		});
	}

	private void paintRow(TableRow<ComparisonResult> row) {

		if (row.isEmpty() || row.getItem() == null) {
			row.setStyle("");
			return;
		}

		boolean isTop = row.getIndex() < topCount;

		if (row.isSelected()) {
			row.setStyle("-fx-background-color: #BBD6F5;");
		} else if (isTop) {
			row.setStyle("-fx-background-color: #C8E6C9;");
		} else {
			row.setStyle("");
		}
	}

	private int rankOf(ComparisonResult result) {

		int rank = 1;

		for (int i = 0; i < resultTable.getItems().size(); i++) {

			if (resultTable.getItems().get(i).getSimilarity() > result.getSimilarity()) {
				rank++;
			}
		}
		return rank;
	}

	// the length of the DNA of one suspect 
	private int lengthOf(String suspectId) {

		for (int i = 0; i < suspects.size(); i++) {

			if (suspects.get(i).getId().equals(suspectId)) {
				return suspects.get(i).getDnaSequence().length();
			}
		}
		return 0;
	}

	public void showResults(ArrayList<ComparisonResult> results, int topCount, ArrayList<Suspect> suspects) {

		this.topCount = topCount;
		this.suspects = suspects;

		resultTable.setItems(FXCollections.observableArrayList(results));

		countLabel.setText("Number of suspects compared: " + results.size());

		showTie(results);

		resultTable.getSelectionModel().clearSelection();

		if (!results.isEmpty()) {
			resultTable.getSelectionModel().select(0);
		}
	}

	private void showTie(ArrayList<ComparisonResult> results) {

		tieLabel.setText("");

		if (results.size() < 3) {
			return;
		}

		double thirdScore = results.get(2).getSimilarity();

		String ids = "";
		int tied = 0;

		for (int i = 0; i < results.size(); i++) {

			if (results.get(i).getSimilarity() == thirdScore) {

				if (tied > 0) {
					ids += ", ";
				}
				ids += results.get(i).getSuspectId();
				tied++;
			}
		}

	}

	public TableView<ComparisonResult> getResultTable() {
		return resultTable;
	}

	public ComparisonResult getSelectedResult() {
		return resultTable.getSelectionModel().getSelectedItem();
	}

	public void clear() {

		topCount = 0;

		resultTable.getItems().clear();

		countLabel.setText("No comparison yet.");
		tieLabel.setText("");
	}
}