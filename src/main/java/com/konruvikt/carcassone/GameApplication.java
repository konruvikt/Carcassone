package com.konruvikt.carcassone;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.IOException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;


@Configuration
@SpringBootApplication(exclude={DataSourceAutoConfiguration.class})
public class GameApplication extends Application {

	@Override
	public void start(Stage stage) throws IOException {
		FXMLLoader gameFxmlLoader = new FXMLLoader(GameApplication.class.getResource("game-view.fxml"));
		Parent root = gameFxmlLoader.load();
		Scene scene = new Scene(root);
		stage.setTitle("Carcassone");
		stage.getIcons().add(new Image(new FileInputStream("C:/Users/vikkondratov/IdeaProjects/Carcassone/src/main/resources/com/konruvikt/carcassone/images/icon.jpg")));
		stage.setScene(scene);
		stage.setMaximized(true);
		stage.setResizable(false);
		stage.show();
	}

	public static void main(String[] args) {
		launch();
	}

	@Override
	public void init() {
		context = SpringApplication.run(GameApplication.class);
	}

	@Override
	public void stop() {
		context.close();
	}

	private ConfigurableApplicationContext context;
}