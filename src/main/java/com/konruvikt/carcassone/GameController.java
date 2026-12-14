package com.konruvikt.carcassone;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.util.*;

import static com.konruvikt.carcassone.FieldCellCondition.AVAILABLE;
import static com.konruvikt.carcassone.FieldCellCondition.OCCUPIED;
import static com.konruvikt.carcassone.FieldCellCondition.UNAVAILABLE;
import static com.konruvikt.carcassone.TileDescription.NUMBER_1;

@Slf4j
public class GameController {

	private final DescriptionMapper mapper = new DescriptionMapper(); //todo make bean!
	private final GameService service = new GameService(mapper); //todo make bean!

	@FXML
	private ResourceBundle resources;

	@FXML
	private URL location;

	@FXML
	private ImageView nextTileImage;

	@FXML
	private Label gameLabel;

	@FXML
	private Button backToDispositionButton;

	@FXML
	private Button backToRotationButton;

	@FXML
	private Button rotateButton;

	@FXML
	private Button meepleOkButton;

	@FXML
	private Button rotationOkButton;

	@FXML
	private AnchorPane root;

	@FXML
	private VBox vBox;

	@FXML
	private Button startGameButton;

	//todo записать состояние в отдельную сущность
	private GridPane gridPane = new GridPane();
	private final ScrollPane scrollPane = new ScrollPane();
	private final LinkedList<TileDescription> tileDeck = new LinkedList<>();
	private FieldCell[][] field = new FieldCell[3][3];
	private TileDescription nextTileDescription = null;
	private ActualTileDescription actualTileDescription = null;
	private Button selectedCell = null;
	private Integer clockwiseTurns = null;
	private int numberOfNextTile = 1;
	private Map<Integer, PlayerColor> players = new HashMap<>();
	private Map<PlayerColor, Integer> availableMeeples = new EnumMap<>(PlayerColor.class);
	private Map<PlayerColor, Integer> playersPoints = new EnumMap<>(PlayerColor.class);
	private Map<Button, UUID> pointsToSetMeeple = new HashMap<>();
	private UUID selectedObjectId = null;
	private PlayerColor player = null;
	private boolean wasModalClosed = false;

	private static final String commonPath = "com/konruvikt/carcassone/images/";
	private static final double cellPrefWidth = 70d;
	private static final double cellPrefHeight = 70d;

	@FXML
	void backToDisposition(ActionEvent event) {
		service.checkAndSetAvailableCells(field, nextTileDescription);
		prepareGridPane();
		scrollPane.setContent(gridPane);
		selectedCell = null;
		rotationOkButton.setVisible(false);
		rotateButton.setVisible(false);
		backToDispositionButton.setVisible(false);
	}

	@FXML
	void backToRotation(ActionEvent event) {
		meepleOkButton.setVisible(false);
		backToRotationButton.setVisible(false);
		rotationOkButton.setVisible(true);
		rotateButton.setVisible(true);
		backToDispositionButton.setVisible(true);
	}

	@FXML
	void rotationOk(ActionEvent event) {
		backToDispositionButton.setVisible(false);
		rotateButton.setVisible(false);
		rotationOkButton.setVisible(false);
		meepleOkButton.setVisible(true);
		backToRotationButton.setVisible(true);
		actualTileDescription = mapper.getActualTileDescription(nextTileDescription, clockwiseTurns);

		if (availableMeeples.get(player) > 0) {
			Map<UUID, List<OctantOrder>> availableArealObjectsIds = service.getMapOfFreeArealObjectsByOctants(field, selectedCell, actualTileDescription);
			Map<UUID, Anchors> arealAnchors = service.getMapOfArealObjectsAnchors(availableArealObjectsIds);
			Map<UUID, List<Direction>> availableLinearObjectsIds = service.getMapOfFreeLinearObjectsByOctants(field, selectedCell, actualTileDescription);
			Map<UUID, Anchors> linearAnchors = service.getMapOfLinearObjectsAnchors(availableLinearObjectsIds);
			TileObject cloister = actualTileDescription.getCloister();

			Integer row = GridPane.getRowIndex(selectedCell);
			Integer col = GridPane.getColumnIndex(selectedCell);

			AnchorPane innerPane = getInnerPaneWithButtons(arealAnchors, linearAnchors, Objects.isNull(cloister) ? null : cloister.getId());
			innerPane.setMaxWidth(70);
			innerPane.setMaxHeight(70);
			gridPane.add(innerPane, col, row);
		}
	}


	private AnchorPane getInnerPaneWithButtons(Map<UUID, Anchors> arealAnchors, Map<UUID, Anchors> linearAnchors, UUID cloisterId) {
		AnchorPane innerPane = new AnchorPane();
		arealAnchors.forEach((id, anchors) -> {
			Button btn = service.getButtonForFreeObject(anchors);
			btn.setOnAction(this::pointSelected);
			innerPane.getChildren().add(btn);
			pointsToSetMeeple.put(btn, id);
		});
		linearAnchors.forEach((id, anchors) -> {
			Button btn = service.getButtonForFreeObject(anchors);
			btn.setOnAction(this::pointSelected);
			innerPane.getChildren().add(btn);
			pointsToSetMeeple.put(btn, id);
		});
		if (Objects.nonNull(cloisterId)) {
			Button btn = service.getButtonForFreeObject(Anchors.builder().topAnchor(35.0).leftAnchor(35.0).build());
			btn.setOnAction(this::pointSelected);
			innerPane.getChildren().add(btn);
			pointsToSetMeeple.put(btn, cloisterId);
		}
		return innerPane;
	}

	private void pointSelected(ActionEvent event) {
		Button selectedPoint = (Button) event.getSource();
		selectedObjectId = pointsToSetMeeple.get(selectedPoint);
	}

	@FXML
	void meepleOk(ActionEvent event) {
		meepleOkButton.setVisible(false);
		backToRotationButton.setVisible(false);
		prepareNextMove();
	}

	private void prepareNextMove() {
		Integer row = GridPane.getRowIndex(selectedCell);
		Integer col = GridPane.getColumnIndex(selectedCell);
		field[row][col] = FieldCell.builder().actualTileDescription(actualTileDescription).condition(OCCUPIED).build();
		service.setOwnersOfAllImpactedObjects(actualTileDescription, selectedObjectId, player, field, Coordinates.builder().row(row).col(col).build(), availableMeeples);
		field[row][col].setActualTileDescription(actualTileDescription);
		service.checkObjectsCompletion(field, Coordinates.builder().row(row).col(col).build(), playersPoints, availableMeeples);

		if (CollectionUtils.isEmpty(tileDeck)) { // CollectionUtils.isEmpty(tileDeck)   numberOfNextTile == 5
			service.setActualTileImage(gridPane, row, col, actualTileDescription);
			gameLabel.setText("THE END!");
			gameLabel.setStyle("-fx-text-fill: PURPLE; -fx-font-family: Luminari; -fx-font-weight: bold; -fx-font-size: 20px;");
			nextTileImage.setVisible(false);
			service.makeUnavailableAndDisableAllCells(field, gridPane); //todo remove green lightning
			service.showAllObjectsAndTheirOwners(field);  //todo remove
			service.finalPointsCount(field, playersPoints, availableMeeples);
			vBox.getChildren().clear();
			vBox.getChildren().add(service.prepareResultsTable(playersPoints, availableMeeples));
			prepareGridPane();
			scrollPane.setContent(gridPane);
			return;
		}

		clockwiseTurns = null;
		field = service.expandMatrix(row, col, field);
		nextTileDescription = tileDeck.pop();
		service.checkAndSetAvailableCells(field, nextTileDescription);
		nextTileDescription = service.checkPossibilityOfTilePlacing(field, nextTileDescription, tileDeck);
		prepareGridPane();
		scrollPane.setContent(gridPane);

		selectedCell = null;
		selectedObjectId = null;
		pointsToSetMeeple = new HashMap<>();
		numberOfNextTile++;

		player = service.getNextPlayer(players, numberOfNextTile);
		gameLabel.setText(tileDeck.size() + " tiles left\n" + player + " player turn");
		gameLabel.setStyle(service.getStyleForGameLabel(player));

		vBox.getChildren().clear();
		vBox.getChildren().add(service.prepareResultsTable(playersPoints, availableMeeples));

		nextTileImage.setImage(new Image(Objects.requireNonNull(GameController.class.getClassLoader().getResourceAsStream(commonPath + nextTileDescription.getPath()))));
	}

	@FXML
	void rotate(ActionEvent event) {
		setImageWithRightClockwiseTurns();
	}

	void tailClick(ActionEvent event) {
		service.makeUnavailableAndDisableAllCells(field, gridPane);
		selectedCell = (Button) event.getSource();
		setImageWithRightClockwiseTurns();

		rotationOkButton.setVisible(true);
		rotateButton.setVisible(true);
		backToDispositionButton.setVisible(true);
	}

	public void setImageWithRightClockwiseTurns() {
		clockwiseTurns = service.getNextAppropriateClockwiseTurns(selectedCell, field, clockwiseTurns, nextTileDescription);
		ImageView imageToSet = new ImageView(nextTileImage.getImage());
		imageToSet.setFitHeight(gridPane.getPrefWidth());
		imageToSet.setFitWidth(gridPane.getPrefWidth());
		imageToSet.setRotate(Objects.requireNonNull(clockwiseTurns) * 90d);
		selectedCell.setGraphic(imageToSet);
	}


	@FXML
	void initialize() {
		rotationOkButton.setVisible(false);
		meepleOkButton.setVisible(false);
		rotateButton.setVisible(false);
		backToDispositionButton.setVisible(false);
		backToRotationButton.setVisible(false);
	}

	@FXML
	public void startGame(ActionEvent event) throws IOException {
		Stage primaryStage = (Stage) gameLabel.getScene().getWindow();
		openModalWindow(primaryStage);
		if (wasModalClosed) {
			players = new HashMap<>();
			wasModalClosed = false;
			return;
		}
		startGameButton.setVisible(false);
		service.prepareTileDeck(tileDeck);
		nextTileDescription = tileDeck.pop();
		nextTileImage.setImage(new Image(Objects.requireNonNull(GameController.class.getClassLoader().getResourceAsStream(commonPath + nextTileDescription.getPath()))));

		service.prepareScrollPane(scrollPane);
		prepareStartField();
		prepareStartPlayersPointsMap();
		prepareStartPlayersMeeples();
		vBox.getChildren().add(service.prepareResultsTable(playersPoints, availableMeeples));
		scrollPane.setContent(gridPane);
		root.getChildren().add(scrollPane);

	}

	private void prepareStartPlayersPointsMap() {
		players.values().forEach(pl -> playersPoints.put(pl, 0));
	}

	private void prepareStartPlayersMeeples() {
		players.values().forEach(pl -> availableMeeples.put(pl, 7));
	}

	private void prepareStartField() {
		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[row].length; col++) {
				field[row][col] = FieldCell.builder().actualTileDescription(null).condition(UNAVAILABLE).build();
			}
		}
		field[1][1] = FieldCell.builder().actualTileDescription(mapper.getActualTileDescription(NUMBER_1, 0)).condition(OCCUPIED).build();
		//соседние тайлы пока пустые, объединять объекты не требуется
		service.checkAndSetAvailableCells(field, nextTileDescription);
		prepareGridPane();

		player = service.getNextPlayer(players, numberOfNextTile);
		gameLabel.setText(tileDeck.size() + " tiles left\n" + player + " player turn");
		gameLabel.setStyle(service.getStyleForGameLabel(player));
		gameLabel.setVisible(true);
	}

	public void prepareGridPane() {
		gridPane = new GridPane();
		gridPane.setPrefWidth(cellPrefWidth);
		gridPane.setPrefHeight(cellPrefHeight);

		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[row].length; col++) {
				FieldCellCondition cellCondition = field[row][col].getCondition();
				ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
				if (cellCondition == OCCUPIED && Objects.nonNull(tileDescription)) {
					service.setActualTileImage(gridPane, row, col, tileDescription);
					service.setMeepleImage(gridPane, row, col, tileDescription);
					continue;
				}
				Button newBtn = new Button();
				newBtn.setMinWidth(cellPrefWidth);
				newBtn.setMinHeight(cellPrefHeight);
				newBtn.setOnAction(this::tailClick);
				if (cellCondition == UNAVAILABLE) {
					newBtn.setDisable(true);
				}
				if (cellCondition == AVAILABLE) {
					newBtn.setStyle("-fx-background-color: rgba(174,236,32, 0.5);");
				}
				gridPane.add(newBtn, col, row);
			}
		}
	}

	public void openModalWindow(Stage primaryStage) throws IOException {
		FXMLLoader modalFxmlLoader = new FXMLLoader(getClass().getResource("modal-view.fxml"));
		Parent modalRoot = modalFxmlLoader.load();
		ModalController modalController = modalFxmlLoader.getController();
		Stage modalStage = new Stage();
		modalStage.initModality(Modality.WINDOW_MODAL);
		modalStage.initOwner(primaryStage);
		modalStage.setHeight(330);
		modalStage.setWidth(300);
		modalStage.setResizable(false);
		modalStage.setScene(new Scene(modalRoot));
		modalStage.setTitle("Carcassone");
		modalStage.getIcons().add(new Image(new FileInputStream("C:/Users/vikkondratov/IdeaProjects/Carcassone/src/main/resources/com/konruvikt/carcassone/images/icon.jpg")));
		modalStage.setOnCloseRequest(event -> wasModalClosed = true);
		modalStage.showAndWait();

		List<PlayerColor> playersFromModal = modalController.getPlayers();
		assert playersFromModal.size() >= 2 && playersFromModal.size() <= 5;
		int playerNumber = 1;
		for (PlayerColor pFM : playersFromModal) {
			players.put(playerNumber++, pFM);
		}
	}

}
