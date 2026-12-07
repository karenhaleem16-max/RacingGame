package racinggame;

import javafx.application.Application;
import javafx.stage.Stage;
import racinggame.game.Sounds;
import racinggame.ui.SelectScreen;

public class RacingGame extends Application {

    @Override
    public void start(Stage stage) {
        SelectScreen select = new SelectScreen(stage);
        stage.setTitle("Racing Game");
        stage.setScene(select.getScene());
        Sounds.playMusic("menu_music.mp3", 0.5);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}