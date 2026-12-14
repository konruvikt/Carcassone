package com.konruvikt.carcassone;

import java.util.Objects;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import static com.konruvikt.carcassone.PlayerColor.BLACK;
import static com.konruvikt.carcassone.PlayerColor.YELLOW;

@Data
@Slf4j
public class ModalController {

	@FXML
	private Button changeButton1;

	@FXML
	private Button changeButton2;

	@FXML
	private Button changeButton3;

	@FXML
	private Button changeButton4;

	@FXML
	private Button changeButton5;

	@FXML
	private Button plusButton;

	@FXML
	private Button minusButton;

	@FXML
	private Button okButton;

	@FXML
	private ImageView player1Img;

	@FXML
	private ImageView player2Img;

	@FXML
	private ImageView player3Img;

	@FXML
	private ImageView player4Img;

	@FXML
	private ImageView player5Img;

	@FXML
	private Label numberLabel;

	@FXML
	private GridPane gridPane;

	List<PlayerColor> players = new ArrayList<>();
	Deque<PlayerColor> availableColors = new ArrayDeque<>();

	private static final String commonPath = "com/konruvikt/carcassone/images/";



	@FXML
	void change1(ActionEvent event) {
		if (CollectionUtils.isEmpty(availableColors)) {
			return;
		}
		PlayerColor oldColor = players.get(0);
		PlayerColor newColor = availableColors.poll();
		player1Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newColor.getPath()))));
		players.set(0, newColor);
		availableColors.add(oldColor);
	}

	@FXML
	void change2(ActionEvent event) {
		if (CollectionUtils.isEmpty(availableColors)) {
			return;
		}
		PlayerColor oldColor = players.get(1);
		PlayerColor newColor = availableColors.poll();
		player2Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newColor.getPath()))));
		players.set(1, newColor);
		availableColors.add(oldColor);
	}

	@FXML
	void change3(ActionEvent event) {
		if (CollectionUtils.isEmpty(availableColors)) {
			return;
		}
		PlayerColor oldColor = players.get(2);
		PlayerColor newColor = availableColors.poll();
		player3Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newColor.getPath()))));
		players.set(2, newColor);
		availableColors.add(oldColor);
	}

	@FXML
	void change4(ActionEvent event) {
		if (CollectionUtils.isEmpty(availableColors)) {
			return;
		}
		PlayerColor oldColor = players.get(3);
		PlayerColor newColor = availableColors.poll();
		player4Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newColor.getPath()))));
		players.set(3, newColor);
		availableColors.add(oldColor);
	}

	@FXML
	void change5(ActionEvent event) {
		if (CollectionUtils.isEmpty(availableColors)) {
			return;
		}
		PlayerColor oldColor = players.get(4);
		PlayerColor newColor = availableColors.poll();
		player5Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newColor.getPath()))));
		players.set(4, newColor);
		availableColors.add(oldColor);
	}

	@FXML
	void minusClick(ActionEvent event) {
		int numberOfPlayers = players.size();
		assert numberOfPlayers > 2;
		removePlayer();
		numberOfPlayers = players.size();
		if (numberOfPlayers == 2) {
			minusButton.setDisable(true);
		}
		if (numberOfPlayers < 5) {
			plusButton.setDisable(false);
		}
		numberLabel.setText(Integer.toString(numberOfPlayers));
	}

	private void removePlayer() {
		int oldNumberOfPlayers = players.size();
		players.remove(oldNumberOfPlayers - 1);
		refreshAvailableColors();
		switch (oldNumberOfPlayers) {
			case 3 -> {
				Node player3Node = gridPane.getChildren().get(2);
				player3Node.setVisible(false);
			}
			case 4 -> {
				Node player4Node = gridPane.getChildren().get(3);
				player4Node.setVisible(false);
			}
			case 5 -> {
				Node player5Node = gridPane.getChildren().get(4);
				player5Node.setVisible(false);
			}
			default -> throw new IllegalStateException();
		}
	}

	@FXML
	void plusClick(ActionEvent event) {
		int numberOfPlayers = players.size();
		assert numberOfPlayers < 5;
		addPlayer();
		numberOfPlayers = players.size();
		if (numberOfPlayers == 5) {
			plusButton.setDisable(true);
		}
		if (numberOfPlayers > 2) {
			minusButton.setDisable(false);
		}
		numberLabel.setText(Integer.toString(numberOfPlayers));
	}

	private void addPlayer() {
		PlayerColor newPlayer = availableColors.poll();
		assert newPlayer != null;
		players.add(newPlayer);
		switch (players.size()) {
			case 3 -> {
				player3Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newPlayer.getPath()))));
				Node player3Node = gridPane.getChildren().get(2);
				player3Node.setVisible(true);
			}
			case 4 -> {
				player4Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newPlayer.getPath()))));
				Node player4Node = gridPane.getChildren().get(3);
				player4Node.setVisible(true);
			}
			case 5 -> {
				player5Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + newPlayer.getPath()))));
				Node player5Node = gridPane.getChildren().get(4);
				player5Node.setVisible(true);
			}
			default -> throw new IllegalStateException();
		}
	}

	@FXML
	void initialize() {
		players.add(BLACK);
		players.add(YELLOW);
		refreshAvailableColors();

		player1Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + BLACK.getPath()))));
		player2Img.setImage(new Image(Objects.requireNonNull(ModalController.class.getClassLoader().getResourceAsStream(commonPath + YELLOW.getPath()))));

		changeButton1.setGraphic(getChangeButtonSymbol());
		changeButton2.setGraphic(getChangeButtonSymbol());
		changeButton3.setGraphic(getChangeButtonSymbol());
		changeButton4.setGraphic(getChangeButtonSymbol());
		changeButton5.setGraphic(getChangeButtonSymbol());

		Node player3Node = gridPane.getChildren().get(2);
		player3Node.setVisible(false);
		Node player4Node = gridPane.getChildren().get(3);
		player4Node.setVisible(false);
		Node player5Node = gridPane.getChildren().get(4);
		player5Node.setVisible(false);
	}

	private void refreshAvailableColors() {
		availableColors.clear();
		availableColors.addAll(Arrays.stream(PlayerColor.values())
				.filter(color -> !players.contains(color)).toList());
	}

	private Text getChangeButtonSymbol() {
		Text symbol = new Text("\u21BA");
		symbol.setFont(Font.font(24));
		return symbol;
	}

	@FXML
	void okClick(ActionEvent event) {
		assert players.size() >= 2 && players.size() <= 5;
		Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
		stage.close();
	}
}
