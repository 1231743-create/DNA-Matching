package screens;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application{

	@Override
	public void start(Stage stage) throws Exception {
		MainScreen mainScreen=new MainScreen();
		Scene scene= new Scene(mainScreen, 1300, 800);
		stage.setTitle("Forensic DNA Matching System");
		stage.setScene(scene);
		stage.show();
	}
	public static void main(String[] args) {
        launch(args);
    }	
}