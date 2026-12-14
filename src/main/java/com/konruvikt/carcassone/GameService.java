package com.konruvikt.carcassone;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.konruvikt.carcassone.ObjectType.CITY;
import static com.konruvikt.carcassone.Direction.EAST;
import static com.konruvikt.carcassone.Direction.NORTH;
import static com.konruvikt.carcassone.Direction.SOUTH;
import static com.konruvikt.carcassone.Direction.WEST;
import static com.konruvikt.carcassone.FieldCellCondition.AVAILABLE;
import static com.konruvikt.carcassone.FieldCellCondition.OCCUPIED;
import static com.konruvikt.carcassone.FieldCellCondition.UNAVAILABLE;
import static com.konruvikt.carcassone.ObjectType.CLOISTER;
import static com.konruvikt.carcassone.ObjectType.FIELD;
import static com.konruvikt.carcassone.ObjectType.ROAD;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_1;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_2;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_3;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_4;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_5;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_6;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_7;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_8;

@Service
@Slf4j
@RequiredArgsConstructor
public class GameService {

	private final DescriptionMapper mapper;
	private static final String commonPath = "com/konruvikt/carcassone/images/";

	public void checkAndSetAvailableCells(FieldCell[][] field, TileDescription nextTileDescription) {
		checkAndSetTop(field, nextTileDescription);
		someLogs(field,"checkAndSetTop");
		checkAndSetRight(field, nextTileDescription);
		someLogs(field,"checkAndSetRight");
		checkAndSetBottom(field, nextTileDescription);
		someLogs(field,"checkAndSetBottom");
		checkAndSetLeft(field, nextTileDescription);
		someLogs(field,"checkAndSetLeft");
		checkAndSetCenter(field, nextTileDescription);
		someLogs(field,"checkAndSetCenter");
		setAnglesUnavailable(field);
		someLogs(field,"setAnglesUnavailable");
	}

	private void someLogs(FieldCell[][] field, String methodName) { //todo remove
		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[0].length; col++) {
			}
		}
	}

	private void checkAndSetTop(FieldCell[][] field, TileDescription nextTileDescription) {

		List<Border> nextTileBorders = TileDescription.getTileBorders(nextTileDescription);
		int columnsCount = field[0].length;
		for (int col = 1; col < columnsCount - 1; col++) {
			FieldCell downCell = field[1][col];
			if (downCell.getCondition() == OCCUPIED && nextTileBorders.contains(downCell.getActualTileDescription().getNorthBorder())) {
				field[0][col].setCondition(AVAILABLE);
			}
		}
	}

	private void checkAndSetRight(FieldCell[][] field, TileDescription nextTileDescription) {

		List<Border> nextTileBorders = TileDescription.getTileBorders(nextTileDescription);
		int rowsCount = field.length;
		int columnsCount = field[0].length;
		for (int row = 1; row < rowsCount - 1; row++) {
			FieldCell leftCell = field[row][columnsCount - 2];
			if (leftCell.getCondition() == OCCUPIED && nextTileBorders.contains(leftCell.getActualTileDescription().getEastBorder())) {
				field[row][columnsCount - 1].setCondition(AVAILABLE);
			}
		}
	}

	private void checkAndSetBottom(FieldCell[][] field, TileDescription nextTileDescription) {

		List<Border> nextTileBorders = TileDescription.getTileBorders(nextTileDescription);
		int rowsCount = field.length;
		int columnsCount = field[0].length;
		for (int col = 1; col < columnsCount - 1; col++) {
			FieldCell upCell = field[rowsCount - 2][col];
			if (upCell.getCondition() == OCCUPIED && nextTileBorders.contains(upCell.getActualTileDescription().getSouthBorder())) {
				field[rowsCount - 1][col].setCondition(AVAILABLE);
			}
		}
	}

	private void checkAndSetLeft(FieldCell[][] field, TileDescription nextTileDescription) {

		List<Border> nextTileBorders = TileDescription.getTileBorders(nextTileDescription);
		int rowsCount = field.length;
		for (int row = 1; row < rowsCount - 1; row++) {
			FieldCell rightCell = field[row][1];
			if (rightCell.getCondition() == OCCUPIED && nextTileBorders.contains(rightCell.getActualTileDescription().getWestBorder())) {
				field[row][0].setCondition(AVAILABLE);
			}
		}
	}

	private void checkAndSetCenter(FieldCell[][] field, TileDescription nextTileDescription) {

		List<Map<Direction, Border>> variants = getVariantsOfNextTileBordersInClockwiseTurnsOrder(nextTileDescription);
		int rowsCount = field.length;
		int columnsCount = field[0].length;
		for (int row = 1; row < rowsCount - 1; row++) {
			for (int col = 1; col < columnsCount - 1; col++) {
				FieldCell fieldCell = field[row][col];
				if (Objects.nonNull(fieldCell) && fieldCell.getCondition() == OCCUPIED) {
					continue;
				}
				Map<Direction, Border> cellBordersMap = getCellBordersMap(field, row, col);
				if (Objects.isNull(cellBordersMap)) {
					continue;
				}
				if (Objects.nonNull(getNextAppropriateClockwiseTurns(cellBordersMap, variants, null))) {
					fieldCell.setCondition(AVAILABLE);
				}
			}
		}
	}

	private Map<Direction, Border> getCellBordersMap(FieldCell[][] field, int row, int col) {
		Neighbors neighbors = getNeighbors(field, row, col);
		if (noNeighbourCells(neighbors)) {
			return null;
		}
		Map<Direction, Border> cellBordersMap = new EnumMap<>(Direction.class);
		cellBordersMap.put(NORTH, getNeededBorder(neighbors.getUpCell(), SOUTH));
		cellBordersMap.put(EAST, getNeededBorder(neighbors.getRightCell(), WEST));
		cellBordersMap.put(SOUTH, getNeededBorder(neighbors.getDownCell(), NORTH));
		cellBordersMap.put(WEST, getNeededBorder(neighbors.getLeftCell(), EAST));
		return cellBordersMap;
	}

	private Neighbors getNeighbors(FieldCell[][] field, int row, int col) {
		return Neighbors.builder()
				.upCell(getUpCell(field, row, col))
				.rightCell(getRightCell(field, row, col))
				.downCell(getDownCell(field, row, col))
				.leftCell(getLeftCell(field, row, col))
				.build();
	}

	private FieldCell getLeftCell(FieldCell[][] field, int row, int col) {
		if (col == 0) {
			return null;
		}
		return field[row][col - 1];
	}

	private FieldCell getDownCell(FieldCell[][] field, int row, int col) {
		if (row == field.length - 1) {
			return null;
		}
		return field[row + 1][col];
	}

	private FieldCell getRightCell(FieldCell[][] field, int row, int col) {
		if (col == field[0].length - 1) {
			return null;
		}
		return field[row][col + 1];
	}

	private FieldCell getUpCell(FieldCell[][] field, int row, int col) {
		if (row == 0) {
			return null;
		}
		return field[row - 1][col];
	}

	private void setAnglesUnavailable(FieldCell[][] field) {
		int lastRowIndex = field.length - 1;
		int lastColumnIndex = field[0].length - 1;
		field[0][0].setCondition(UNAVAILABLE);
		field[0][lastColumnIndex].setCondition(UNAVAILABLE);
		field[lastRowIndex][0].setCondition(UNAVAILABLE);
		field[lastRowIndex][lastColumnIndex].setCondition(UNAVAILABLE);
	}

	private boolean noNeighbourCells(Neighbors neighbors) {
		List<FieldCell> neighborCells = new ArrayList<>();
		if (Objects.nonNull(neighbors.getUpCell())) {
			neighborCells.add(neighbors.getUpCell());
		}
		if (Objects.nonNull(neighbors.getRightCell())) {
			neighborCells.add(neighbors.getRightCell());
		}
		if (Objects.nonNull(neighbors.getDownCell())) {
			neighborCells.add(neighbors.getDownCell());
		}
		if (Objects.nonNull(neighbors.getLeftCell())) {
			neighborCells.add(neighbors.getLeftCell());
		}
		return neighborCells.stream().noneMatch(cell -> cell.getCondition() == OCCUPIED);
	}

	private Border getNeededBorder(FieldCell cell, Direction direction) {
		if (Objects.isNull(cell)) {
			return null;
		}
		Optional<ActualTileDescription> description = Optional.ofNullable(cell.getActualTileDescription());
		Border border = null;
		if (description.isPresent()) {
			switch (direction) {
				case NORTH -> border = description.get().getNorthBorder();
				case EAST -> border = description.get().getEastBorder();
				case SOUTH -> border = description.get().getSouthBorder();
				case WEST -> border = description.get().getWestBorder();
			}
		}
		return border;
	}

	private Integer getNextAppropriateClockwiseTurns(Map<Direction, Border> cellBordersMap, List<Map<Direction, Border>> variants, Integer currentClockwiseTurns) {
		int preparedClockwiseTurns = Objects.isNull(currentClockwiseTurns) ? 0 : (currentClockwiseTurns + 1) % 4;
		for (int i = preparedClockwiseTurns; i < variants.size(); i++) { //оставшиеся варианты
			Map<Direction, Border> mapToCompare = variants.get(i);
			if (mapsEqual(mapToCompare, cellBordersMap)) {
				return i;
			}
		}
		for (int i = 0; i < preparedClockwiseTurns; i++) { //с начала до заданного
			Map<Direction, Border> mapToCompare = variants.get(i);
			if (mapsEqual(mapToCompare, cellBordersMap)) {
				return i;
			}
		}
		return null;
	}

	private boolean mapsEqual(Map<Direction, Border> map1, Map<Direction, Border> map2) {
		for (Direction direction : Direction.values()) {
			if (Objects.nonNull(map1.get(direction))
					&& Objects.nonNull(map2.get(direction))
					&& ObjectUtils.notEqual(map1.get(direction), map2.get(direction))) {
				return false;
			}
		}
		return true;
	}

	private List<Map<Direction, Border>> getVariantsOfNextTileBordersInClockwiseTurnsOrder(TileDescription nextTileDescription) {
		List<Map<Direction, Border>> variants = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			Map<Direction, Border> bordersByDirectionMap = mapper.getBordersByDirectionMap(nextTileDescription, i);
			variants.add(bordersByDirectionMap);
		}
		return variants;
	}

	public FieldCell[][] expandMatrix(Integer rowIndex, Integer columnIndex, FieldCell[][] field) {
		if (columnIndex == field[0].length - 1) { //добавляем справа
			FieldCell[][] fieldCopy = field;
			int newFieldColumnsCount = fieldCopy[0].length + 1;
			field = new FieldCell[fieldCopy.length][newFieldColumnsCount];
			for (int row = 0; row < fieldCopy.length; row++) {
				System.arraycopy(fieldCopy[row], 0, field[row], 0, fieldCopy[row].length);
				field[row][newFieldColumnsCount - 1] = FieldCell.builder().condition(UNAVAILABLE).build();
			}
		}
		if (rowIndex == field.length - 1) {	//добавляем снизу
			FieldCell[][] fieldCopy = field;
			int newFieldRowsCount = fieldCopy.length + 1;
			int oldColumnsCount = fieldCopy[0].length;
			field = new FieldCell[newFieldRowsCount][oldColumnsCount];
			for (int row = 0; row < newFieldRowsCount - 1; row++) {
				System.arraycopy(fieldCopy[row], 0, field[row], 0, oldColumnsCount);
			}
			for (int col = 0; col < oldColumnsCount; col++) {
				field[newFieldRowsCount - 1][col] = FieldCell.builder().condition(UNAVAILABLE).build();
			}
		}
		if (columnIndex == 0) { //добавляем слева
			FieldCell[][] fieldCopy = field;
			int newFieldColumnsCount = fieldCopy[0].length + 1;
			field = new FieldCell[fieldCopy.length][newFieldColumnsCount];
			for (int row = 0; row < fieldCopy.length; row++) {
				System.arraycopy(fieldCopy[row], 0, field[row], 1, fieldCopy[row].length);
				field[row][0] = FieldCell.builder().condition(UNAVAILABLE).build();
			}
		}
		if (rowIndex == 0) { //добавляем сверху
			FieldCell[][] fieldCopy = field;
			int newFieldRowsCount = fieldCopy.length + 1;
			int oldColumnsCount = fieldCopy[0].length;
			field = new FieldCell[newFieldRowsCount][oldColumnsCount];
			for (int row = 1; row < newFieldRowsCount; row++) {
				System.arraycopy(fieldCopy[row - 1], 0, field[row], 0, oldColumnsCount);
			}
			for (int col = 0; col < oldColumnsCount; col++) {
				field[0][col] = FieldCell.builder().condition(UNAVAILABLE).build();
			}
		}

		return field;
	}

	public Integer getNextAppropriateClockwiseTurns(Button selectedCell, FieldCell[][] field, Integer currentClockwiseTurns, TileDescription nextTileDescription) {
		Integer row = GridPane.getRowIndex(selectedCell);
		Integer col = GridPane.getColumnIndex(selectedCell);
		Map<Direction, Border> cellBordersMap = getCellBordersMap(field, row, col);
		List<Map<Direction, Border>> variants = getVariantsOfNextTileBordersInClockwiseTurnsOrder(nextTileDescription);
		assert cellBordersMap != null;	//соседние тайлы должны быть
		return getNextAppropriateClockwiseTurns(cellBordersMap, variants, currentClockwiseTurns);
	}

	public void makeUnavailableAndDisableAllCells(FieldCell[][] field, GridPane gridPane) {
		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[0].length; col++) {
				if (ObjectUtils.notEqual(field[row][col].getCondition(), OCCUPIED)) {
					field[row][col].setCondition(UNAVAILABLE);
				}
			}
		}
		for (Node node : gridPane.getChildren()) {
			if (node instanceof Button) {
				node.setDisable(true);
			}
		}
	}

	public void prepareTileDeck(List<TileDescription> tileDeck) {
		EnumSet<TileDescription> tilesTypes = EnumSet.allOf(TileDescription.class);
		List<TileDescription> allTileDescriptions = new ArrayList<>();
		for (TileDescription type : tilesTypes) {
			for (int i = 1; i <= type.getQuantity(); i++) {
				allTileDescriptions.add(type);
			}
		}
		Collections.shuffle(allTileDescriptions);
		tileDeck.addAll(allTileDescriptions);
	}

	public void prepareScrollPane(ScrollPane scrollPane) {
		AnchorPane.setTopAnchor(scrollPane, 10d);
		AnchorPane.setBottomAnchor(scrollPane, 140d);
		AnchorPane.setLeftAnchor(scrollPane, 10d);
		AnchorPane.setRightAnchor(scrollPane, 10d);
	}

	public TableView<String[]> prepareResultsTable(Map<PlayerColor, Integer> playersPoints, Map<PlayerColor, Integer> availableMeeples) {
		TableView<String[]> table = new TableView<>();
		table.setFixedCellSize(20);

		TableColumn<String[], String> column1 = new TableColumn<>("Player");
		column1.setPrefWidth(100);
		column1.setCellValueFactory(cellData -> cellData.getValue()[0] != null ? new SimpleStringProperty(cellData.getValue()[0]) : new SimpleStringProperty(""));

		TableColumn<String[], String> column2 = new TableColumn<>("Points");
		column2.setPrefWidth(100);
		column2.setCellValueFactory(cellData -> cellData.getValue()[1] != null ? new SimpleStringProperty(cellData.getValue()[1]) : new SimpleStringProperty(""));

		TableColumn<String[], String> column3 = new TableColumn<>("Meeples");
		column3.setPrefWidth(100);
		column3.setCellValueFactory(cellData -> cellData.getValue()[2] != null ? new SimpleStringProperty(cellData.getValue()[2]) : new SimpleStringProperty(""));

		table.getColumns().add(column1);
		table.getColumns().add(column2);
		table.getColumns().add(column3);
		List<String[]> entries = getResultsTableData(playersPoints, availableMeeples);
		table.getItems().addAll(entries);

		return table;
	}

	private List<String[]> getResultsTableData(Map<PlayerColor, Integer> playersPoints, Map<PlayerColor, Integer> availableMeeples) {
		List<String[]> tableEntries = new ArrayList<>();
		playersPoints.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
				.forEach(entry -> tableEntries.add(new String[]{
						entry.getKey().toString(),
						entry.getValue().toString(),
						availableMeeples.get(entry.getKey()).toString()
				}));
		return tableEntries;
	}

	public PlayerColor getNextPlayer(Map<Integer, PlayerColor> players, int numberOfNextTile) {
		Integer playerNumber = players.keySet().stream().filter(key -> key % players.size() == numberOfNextTile % players.size()).findFirst().orElseThrow();
		return players.get(playerNumber);
	}

	public String getStyleForGameLabel(PlayerColor player) {
		return "-fx-text-fill: " + player + "; -fx-font-family: Luminari; -fx-font-weight: bold; -fx-font-size: 20px; -fx-background-color: aquamarine;";
	}

	public TileDescription checkPossibilityOfTilePlacing(FieldCell[][] field, TileDescription nextTileDescription, LinkedList<TileDescription> tileDeck) {
		while (noAvailableTiles(field)) {
			tileDeck.addLast(nextTileDescription);
			nextTileDescription = tileDeck.pop();
			checkAndSetAvailableCells(field, nextTileDescription);
		}
		return nextTileDescription;
	}

	private boolean noAvailableTiles(FieldCell[][] field) {
		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[0].length; col++) {
				if (field[row][col].getCondition() == AVAILABLE) {
					return false;
				}
			}
		}
		return true;
	}

	public void setActualTileImage(GridPane gridPane, int row, int col, ActualTileDescription tileDescription) {
		Integer tileClockwiseTurns = tileDescription.getClockwiseTurns();
		ImageView tileImage;
		tileImage = new ImageView(new Image(Objects.requireNonNull(GameController.class.getClassLoader().getResourceAsStream(commonPath + tileDescription.getPath()))));
		tileImage.setFitHeight(gridPane.getPrefHeight());
		tileImage.setFitWidth(gridPane.getPrefWidth());
		tileImage.setRotate(Objects.requireNonNull(tileClockwiseTurns) * 90d);
		gridPane.add(tileImage, col, row);
	}

	public void setMeepleImage(GridPane gridPane, int row, int col, ActualTileDescription tileDescription) {
		PlayerColor meeple = tileDescription.getMeeple();
		if (Objects.isNull(meeple)) {
			return;
		}
		Anchors anchors = tileDescription.getMeepleAnchors();
		ImageView meepleImage = new ImageView(new Image(Objects.requireNonNull(GameController.class.getClassLoader().getResourceAsStream(commonPath + meeple.getPath()))));
		AnchorPane.setTopAnchor(meepleImage, anchors.getTopAnchor() - 5);
		AnchorPane.setLeftAnchor(meepleImage, anchors.getLeftAnchor() - 5);
		meepleImage.setFitHeight(10);
		meepleImage.setFitWidth(10);

		AnchorPane innerPane = new AnchorPane();
		innerPane.setMaxWidth(70);
		innerPane.setMaxHeight(70);
		innerPane.getChildren().add(meepleImage);

		gridPane.add(innerPane, col, row);
	}

	private Map<UUID, List<OctantOrder>> findMeepledArealObject(ActualTileDescription tileDescription) {
		UUID meepledObjectId = tileDescription.getMeepledObjectId();
		List<OctantOrder> octantsWithObject = getOctantsWithObject(meepledObjectId, tileDescription.getOctantsMap());
		return octantsWithObject.isEmpty() ? Collections.emptyMap() : Map.of(meepledObjectId, octantsWithObject);
	}

	private List<OctantOrder> getOctantsWithObject(UUID objectId, Map<OctantOrder, TileObject> octantsMap) {
		return octantsMap.entrySet().stream()
				.filter(entry -> Objects.equals(objectId, entry.getValue().getId()))
				.map(Map.Entry::getKey).toList();
	}

	private Map<UUID, List<Direction>> findMeepledLinearObject(ActualTileDescription tileDescription) {
		UUID meepledObjectId = tileDescription.getMeepledObjectId();
		List<Direction> directionsWithObject = getDirectionsWithObject(meepledObjectId, tileDescription.getRoadMap());
		return directionsWithObject.isEmpty() ? Collections.emptyMap() : Map.of(meepledObjectId, directionsWithObject);
	}

	private List<Direction> getDirectionsWithObject(UUID objectId, Map<Direction, TileObject> roadMap) {
		return roadMap.entrySet().stream()
				.filter(entry -> Objects.equals(objectId, entry.getValue().getId()))
				.map(Map.Entry::getKey).toList();
	}


	public Map<UUID, List<OctantOrder>> getMapOfFreeArealObjectsByOctants(FieldCell[][] field, Button selectedCell, ActualTileDescription actualTileDescription) {
		Integer row = GridPane.getRowIndex(selectedCell);
		Integer col = GridPane.getColumnIndex(selectedCell);
		Neighbors neighbors = getNeighbors(field, row, col);
		List<UUID> excludedObjectsIds = new ArrayList<>();
		Map<OctantOrder, TileObject> actualOctantsMap = actualTileDescription.getOctantsMap();
		Map<UUID, List<OctantOrder>> availableOctantsMap = new HashMap<>();
		actualOctantsMap.keySet().forEach(octant -> {
			UUID octantObjectId = actualOctantsMap.get(octant).getId();
			TileObject oppositeObject = OctantOrder.getOppositeArealObject(octant, neighbors);
			if (!excludedObjectsIds.contains(octantObjectId)) {
				if (Objects.isNull(oppositeObject)) {
					addToArealObjectsMap(availableOctantsMap, List.of(octant), octantObjectId);
				} else if (oppositeObject.getOwners().isEmpty()) {
					addToArealObjectsMap(availableOctantsMap, List.of(octant), octantObjectId);
				} else {
					excludedObjectsIds.add(octantObjectId);
					availableOctantsMap.remove(octantObjectId);
				}
			}
		});
		return availableOctantsMap;
	}

	public Map<UUID, List<Direction>> getMapOfFreeLinearObjectsByOctants(FieldCell[][] field, Button selectedCell, ActualTileDescription actualTileDescription) {
		Integer row = GridPane.getRowIndex(selectedCell);
		Integer col = GridPane.getColumnIndex(selectedCell);
		Neighbors neighbors = getNeighbors(field, row, col);
		List<UUID> excludedObjectsIds = new ArrayList<>();
		Map<Direction, TileObject> actualRoadMap = actualTileDescription.getRoadMap();
		Map<UUID, List<Direction>> availableRoadMap = new HashMap<>();
		actualRoadMap.entrySet().forEach(entry -> {
			Direction direction = entry.getKey();
			UUID objectId = entry.getValue().getId();
			TileObject oppositeObject = Direction.getOppositeLinearObject(direction, neighbors);
			if (!excludedObjectsIds.contains(objectId)) {
				if (Objects.isNull(oppositeObject)) {
					addToLinearObjectsMap(availableRoadMap, List.of(direction), objectId);
				} else if (oppositeObject.getOwners().isEmpty()) {
					addToLinearObjectsMap(availableRoadMap, List.of(direction), objectId);
				} else {
					excludedObjectsIds.add(objectId);
					availableRoadMap.remove(objectId);
				}
			}
		});
		return availableRoadMap;
	}

	private void addToArealObjectsMap(Map<UUID, List<OctantOrder>> availableOctantsMap, List<OctantOrder> newOrder, UUID octantObjectId) {
		availableOctantsMap.merge(octantObjectId, newOrder, (associatedOrders, newElement) -> {
			List<OctantOrder> modifiedList = new ArrayList<>(associatedOrders);
			modifiedList.addAll(newElement);
			return modifiedList;
		});
	}

	private void addToLinearObjectsMap(Map<UUID, List<Direction>> availableDirectionsMap, List<Direction> newDirection, UUID directionObjectId) {
		availableDirectionsMap.merge(directionObjectId, newDirection, (associatedOrders, newElement) -> {
			List<Direction> modifiedList = new ArrayList<>(associatedOrders);
			modifiedList.addAll(newElement);
			return modifiedList;
		});
	}

	public Map<UUID, Anchors> getMapOfLinearObjectsAnchors(Map<UUID, List<Direction>> availableLinearObjectsIds) {
		Map<UUID, Anchors> anchorsByObjectsMap = new HashMap<>();
		availableLinearObjectsIds.keySet().forEach(id -> {
			List<Direction> directions = availableLinearObjectsIds.get(id);
			int roadSize = directions.size();
			switch (roadSize) {
				case 1 -> anchorsByObjectsMap.put(id, getAnchorsForOneDirectionObject(directions));
				case 2 -> anchorsByObjectsMap.put(id, getAnchorsForTwoDirectionsObject(directions));
				default -> throw new IllegalArgumentException();
			}
		});
		return anchorsByObjectsMap;
	}

	private Anchors getAnchorsForOneDirectionObject(List<Direction> directions) {
		assert directions.size() == 1;
		Direction direction = directions.get(0);
		Double topAnchor = switch (direction) {
			case NORTH -> 5.0;
			case EAST, WEST -> 35.0;
			case SOUTH -> 65.0;
		};

		Double leftAnchor = switch (direction) {
			case NORTH, SOUTH -> 35.0;
			case EAST -> 65.0;
			case WEST -> 5.0;
		};

		return Anchors.builder().topAnchor(topAnchor).leftAnchor(leftAnchor).build();
	}

	private Anchors getAnchorsForTwoDirectionsObject(List<Direction> directions) {
		assert directions.size() == 2;
		if (directions.containsAll(List.of(NORTH, SOUTH)) || directions.containsAll(List.of(WEST, EAST))) {
			return Anchors.builder().topAnchor(35.0).leftAnchor(35.0).build();
		}
		if (directions.contains(NORTH)) {
			return Anchors.builder().topAnchor(5.0).leftAnchor(35.0).build();
		}
		if (directions.contains(SOUTH)) {
			return Anchors.builder().topAnchor(65.0).leftAnchor(35.0).build();
		}
		throw new IllegalStateException();
	}

	public Map<UUID, Anchors> getMapOfArealObjectsAnchors(Map<UUID, List<OctantOrder>> availableArealObjectsIds) {
		Map<UUID, Anchors> anchorsByObjectsMap = new HashMap<>();
		availableArealObjectsIds.keySet().forEach(id -> {
			List<OctantOrder> octants = availableArealObjectsIds.get(id);
			int octantsSize = octants.size();
			switch (octantsSize) {
				case 1 -> anchorsByObjectsMap.put(id, getAnchorsForOneOctantObject(octants));
				case 2 -> anchorsByObjectsMap.put(id, getAnchorsForTwoOctantsObject(octants));
				case 4 -> anchorsByObjectsMap.put(id, getAnchorsForFourOctantsObject(octants));
				case 6 -> anchorsByObjectsMap.put(id, getAnchorsForSixOctantsObject(octants));
				case 8 -> anchorsByObjectsMap.put(id, getAnchorsForEightOctantsObject(octants));
				default -> throw new IllegalArgumentException();
			}
		});
		return anchorsByObjectsMap;
	}

	private Anchors getAnchorsForEightOctantsObject(List<OctantOrder> octants) {
		assert octants.size() == 8;
		double topAnchor = 15.0;
		double leftAnchor = 15.0;
		return Anchors.builder().topAnchor(topAnchor).leftAnchor(leftAnchor).build();
	}

	private Anchors getAnchorsForSixOctantsObject(List<OctantOrder> octants) {
		assert octants.size() == 6;
		double topAnchor;
		double leftAnchor;
		int summ = octants.stream().mapToInt(OctantOrder::getOrder).sum();
		switch (summ) {
			case 21 -> { //SIX_EXCEPT_SQUARE (NW)
				topAnchor = 55.0;
				leftAnchor = 55.0;
			}
			case 23 -> { //SIX_EXCEPT_TRIANGLE (left)
				topAnchor = 35.0;
				leftAnchor = 45.0;
			}
			case 25 -> { //SIX_EXCEPT_SQUARE (SW)
				topAnchor = 15.0;
				leftAnchor = 55.0;
			}
			case 27 -> { //SIX_EXCEPT_TRIANGLE
				if (octants.contains(OCTANT_4)) {
					topAnchor = 45.0;
				} else {
					topAnchor = 25.0;
				}
				leftAnchor = 35.0;
			}
			case 29 -> { //SIX_EXCEPT_SQUARE (SE)
				topAnchor = 15.0;
				leftAnchor = 15.0;
			}
			case 31 -> { //SIX_EXCEPT_TRIANGLE (right)
				topAnchor = 35.0;
				leftAnchor = 25.0;
			}
			case 33 -> { //SIX_EXCEPT_SQUARE (NE)
				topAnchor = 55.0;
				leftAnchor = 15.0;
			}
			default -> throw new IllegalArgumentException();
		}
		return Anchors.builder().topAnchor(topAnchor).leftAnchor(leftAnchor).build();
	}

	private Anchors getAnchorsForFourOctantsObject(List<OctantOrder> octants) {
		assert octants.size() == 4;
		double topAnchor;
		double leftAnchor;
		int summ = octants.stream().mapToInt(OctantOrder::getOrder).sum();
		switch (summ) {
			case 10 -> { //FOUR_RECTANGLE (right)
				topAnchor = 35.0;
				leftAnchor = 55.0;
			}
			case 12 -> { //FOUR_2468 (6)
				topAnchor = 25.0;
				leftAnchor = 55.0;
			}
			case 14 -> {
				if (octants.contains(OCTANT_8)) { //FOUR_TRIANGLE (NE)
					topAnchor = 15.0;
				} else { //FOUR_TRIANGLE (SE)
					topAnchor = 55.0;
				}
				leftAnchor = 55.0;
			}
			case 16 -> { //FOUR_1357
				if (octants.contains(OCTANT_8)) {
					topAnchor = 15.0;
					leftAnchor = 45.0;
				} else if (octants.contains(OCTANT_3)) {
					topAnchor = 45.0;
					leftAnchor = 55.0;
				} else if (octants.contains(OCTANT_6)) {
					topAnchor = 55.0;
					leftAnchor = 25.0;
				} else {
					throw new IllegalArgumentException();
				}
			}
			case 18 -> {
				if (octants.containsAll(List.of(OCTANT_3, OCTANT_5))) { //FOUR_RECTANGLE (bottom)
					topAnchor = 55.0;
					leftAnchor = 35.0;
				} else if (octants.containsAll(List.of(OCTANT_1, OCTANT_7))) { //FOUR_RECTANGLE (top)
					topAnchor = 15.0;
					leftAnchor = 35.0;
				} else if (octants.containsAll(List.of(OCTANT_1, OCTANT_4)) || octants.containsAll(List.of(OCTANT_2, OCTANT_6))) { //FOUR_HOURGLASS
					topAnchor = 35.0;
					leftAnchor = 35.0;
				} else {
					throw new IllegalArgumentException();
				}
			}
			case 20 -> { //FOUR_2468
				if (octants.contains(OCTANT_1)) {
					topAnchor = 15.0;
					leftAnchor = 25.0;
				} else if (octants.contains(OCTANT_2)) {
					topAnchor = 45.0;
					leftAnchor = 15.0;
				} else if (octants.contains(OCTANT_3)) {
					topAnchor = 55.0;
					leftAnchor = 45.0;
				} else {
					throw new IllegalArgumentException();
				}
			}
			case 22 -> {
				if (octants.contains(OCTANT_8)) { //FOUR_TRIANGLE (NW)
					topAnchor = 15.0;
				} else { //FOUR_TRIANGLE (SW)
					topAnchor = 55.0;
				}
				leftAnchor = 15.0;
			}
			case 24 -> { //FOUR_1357 (3)
				topAnchor = 25.0;
				leftAnchor = 15.0;
			}
			case 26 -> { //FOUR_RECTANGLE (left)
				topAnchor = 35.0;
				leftAnchor = 15.0;
			}
			default -> throw new IllegalArgumentException();
		}
		return Anchors.builder().topAnchor(topAnchor).leftAnchor(leftAnchor).build();
	}

	private Anchors getAnchorsForTwoOctantsObject(List<OctantOrder> octants) {
		assert octants.size() == 2;
		double topAnchor;
		double leftAnchor;
		OctantOrder octant0 = octants.get(0);
		OctantOrder octant1 = octants.get(1);
		int diff = Math.abs((octant0.getOrder() % 8) - octant1.getOrder() % 8);
		int summ = octant0.getOrder() + octant1.getOrder();
		if (diff == 1 || diff == 7) {
			switch (summ) {
				case 3 -> {
					topAnchor = 10.0;
					leftAnchor = 60.0;
				}
				case 5 -> {
					topAnchor = 35.0;
					leftAnchor = 65.0;
				}
				case 7 -> {
					topAnchor = 60.0;
					leftAnchor = 60.0;
				}
				case 9 -> {
					if (octant0 == OCTANT_1 || octant1 == OCTANT_1) {
						topAnchor = 5.0;
					} else {
						topAnchor = 65.0;
					}
					leftAnchor = 35.0;
				}
				case 11 -> {
					topAnchor = 60.0;
					leftAnchor = 10.0;
				}
				case 13 -> {
					topAnchor = 35.0;
					leftAnchor = 5.0;
				}
				case 15 -> {
					topAnchor = 10.0;
					leftAnchor = 10.0;
				}
				default -> throw new IllegalArgumentException();
			}
		} else if (diff == 3 || diff == 5) {
			switch (summ) {
				case 5 -> {
					topAnchor = 7.0;
					leftAnchor = 50.0;
				}
				case 7, 11 -> {
					topAnchor = 35.0;
					leftAnchor = 35.0;
				}
				case 9 -> {
					if (octant0 == OCTANT_2 || octant1 == OCTANT_2) {
						topAnchor = 20.0;
					} else {
						topAnchor = 50.0;
					}
					leftAnchor = 63.0;
				}
				case 13 -> {
					topAnchor = 63.0;
					leftAnchor = 20.0;
				}
				default -> throw new IllegalArgumentException();
			}
		} else {
			throw new IllegalArgumentException();
		}
		return Anchors.builder().topAnchor(topAnchor).leftAnchor(leftAnchor).build();
	}

	private Anchors getAnchorsForOneOctantObject(List<OctantOrder> octants) {
		assert octants.size() == 1;
		OctantOrder octant = octants.get(0);
		Double topAnchor = switch (octant) {
			case OCTANT_1, OCTANT_8 -> 5.0;
			case OCTANT_2, OCTANT_7 -> 48.0;
			case OCTANT_3, OCTANT_6 -> 22.0;
			case OCTANT_4, OCTANT_5 -> 65.0;
		};

		Double leftAnchor = switch (octant) {
			case OCTANT_7, OCTANT_6 -> 5.0;
			case OCTANT_8, OCTANT_5 -> 22.0;
			case OCTANT_1, OCTANT_4 -> 48.0;
			case OCTANT_2, OCTANT_3 -> 65.0;
		};
		return Anchors.builder().topAnchor(topAnchor).leftAnchor(leftAnchor).build();
	}

	public void setOwnersOfAllImpactedObjects(ActualTileDescription tileDescription, UUID selectedObjectId, PlayerColor player,
																						FieldCell[][] field, Coordinates coordinates, Map<PlayerColor, Integer> availableMeeples) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		if (Objects.nonNull(selectedObjectId)) {
			TileObject selectedObject = getObjectById(selectedObjectId, tileDescription);
			assert Objects.nonNull(selectedObject);
			List<PlayerColor> owners = selectedObject.getOwners();
			assert CollectionUtils.isEmpty(owners);
			owners.add(player);
			tileDescription.setMeepledObjectId(selectedObjectId);
			tileDescription.setMeeple(player);
			availableMeeples.put(player, availableMeeples.get(player) - 1);

			Map<UUID, Anchors> meepleAnchors = null;
			if (selectedObject.getType() == FIELD || selectedObject.getType() == CITY) {
				Map<UUID, List<OctantOrder>> meepledArealObject = findMeepledArealObject(tileDescription);
				meepleAnchors = getMapOfArealObjectsAnchors(meepledArealObject);
			}
			if (selectedObject.getType() == ROAD) {
				Map<UUID, List<Direction>> meepledLinearObject = findMeepledLinearObject(tileDescription);
				meepleAnchors = getMapOfLinearObjectsAnchors(meepledLinearObject);
			}
			if (selectedObject.getType() == CLOISTER) {
				meepleAnchors = Map.of(selectedObjectId, Anchors.builder().topAnchor(35.0).leftAnchor(35.0).build());
			}
			assert Objects.nonNull(meepleAnchors);
			Anchors anchors = meepleAnchors.get(meepleAnchors.keySet().stream().findFirst().get());
			tileDescription.setMeepleAnchors(anchors);
		}

		Neighbors neighbors = getNeighbors(field, row, col);
		processNewArealObjects(tileDescription, neighbors, field, coordinates);
		processNewLinearObjects(tileDescription, neighbors, field, coordinates);
	}

	private void processNewArealObjects(ActualTileDescription tileDescription, Neighbors neighbors, FieldCell[][] field, Coordinates coordinates) {
		Map<OctantOrder, TileObject> octantsMap = tileDescription.getOctantsMap();
		Map<OctantOrder, TileObject> objectsToSetIntoOctants = new EnumMap<>(OctantOrder.class);
		Set<UUID> initialObjects = new HashSet<>();
		Iterator<Map.Entry<OctantOrder, TileObject>> octantsMapIterator = octantsMap.entrySet().iterator();
		while (octantsMapIterator.hasNext()) {
			//todo проверить без while & iterator
			Map.Entry<OctantOrder, TileObject> entry = octantsMapIterator.next();
			OctantOrder octant = entry.getKey();
			if (objectsToSetIntoOctants.containsKey(octant)) {
				TileObject object = objectsToSetIntoOctants.get(octant);
				entry.setValue(object);
			}
			TileObject oppositeObject = OctantOrder.getOppositeArealObject(octant, neighbors); //ОН
			if (Objects.isNull(oppositeObject)) {
				continue;
			}
			UUID oppositeObjectId = oppositeObject.getId();
			TileObject octantObject = entry.getValue();
			UUID octantObjectId = octantObject.getId();
			if (Objects.equals(oppositeObjectId, octantObjectId)) {
				continue;
			}
			if (objectsToSetIntoOctants.containsKey(octant) && !initialObjects.contains(oppositeObjectId)) { //меняем ОН на объект данного октанта, учитывая тех и этих владельцев
				List<PlayerColor> oppositeObjectOwners = oppositeObject.getOwners();
				int oppositeObjectRow = OctantOrder.getNeighbourRowOfTheOctant(octant, coordinates.getRow());
				int oppositeObjectCol = OctantOrder.getNeighbourColumnOfTheOctant(octant, coordinates.getCol());
				changeOneObjectToAnotherEverywhere(oppositeObjectId, octantObject, field, Coordinates.builder().row(oppositeObjectRow).col(oppositeObjectCol).build());
				octantObject.getOwners().addAll(oppositeObjectOwners);
			} else if (initialObjects.contains(oppositeObjectId)) { //ОН уже присвоен другому октанту этого тайла, присваеваем ОН данному октанту
				if (!objectsToSetIntoOctants.containsKey(octant)) {
					EnumSet<OctantOrder> octantsWithSameObject = getOctantsWithSameObjectAsInThis(octantsMap, octant); //получаем до манипуляций с октантом
					for (OctantOrder octantWithSameObject : octantsWithSameObject) {
						objectsToSetIntoOctants.put(octantWithSameObject, oppositeObject);
					}
				}
				entry.setValue(oppositeObject);
			} else { //2)присваеваем данному октанту ОН и 1)запоминаем все октанты, куда надо также добавить ОН
				if (Objects.equals(octantObjectId, tileDescription.getMeepledObjectId())) {
					tileDescription.setMeepledObjectId(oppositeObjectId);
				}
				initialObjects.add(oppositeObjectId);
				oppositeObject.getOwners().addAll(octantObject.getOwners());
				EnumSet<OctantOrder> octantsWithSameObject = getOctantsWithSameObjectAsInThis(octantsMap, octant); //получаем до манипуляций с октантом
				for (OctantOrder octantWithSameObject : octantsWithSameObject) {
					objectsToSetIntoOctants.put(octantWithSameObject, oppositeObject);
				}
				entry.setValue(oppositeObject);
			}
			objectsToSetIntoOctants.remove(octant);
		}
		objectsToSetIntoOctants.keySet().forEach(octant -> octantsMap.put(octant, objectsToSetIntoOctants.get(octant)));
	}

	private void processNewLinearObjects(ActualTileDescription tileDescription, Neighbors neighbors, FieldCell[][] field, Coordinates coordinates) {
		Map<Direction, TileObject> roadMap = tileDescription.getRoadMap();
		Map<Direction, TileObject> objectsToSetIntoDirections = new EnumMap<>(Direction.class);
		Set<UUID> initialObjects = new HashSet<>();
		Iterator<Map.Entry<Direction, TileObject>> roadMapIterator = roadMap.entrySet().iterator();

		while (roadMapIterator.hasNext()) {
			//todo проверить без while & iterator
			Map.Entry<Direction, TileObject> entry = roadMapIterator.next();
			Direction direction = entry.getKey();
			if (objectsToSetIntoDirections.containsKey(direction)) {
				TileObject object = objectsToSetIntoDirections.get(direction);
				entry.setValue(object);
			}
			TileObject oppositeObject = Direction.getOppositeLinearObject(direction, neighbors); //ОН
			if (Objects.isNull(oppositeObject)) {
				continue;
			}
			UUID oppositeObjectId = oppositeObject.getId();
			TileObject directionObject = entry.getValue();
			UUID directionObjectId = directionObject.getId();
			if (Objects.equals(oppositeObjectId, directionObjectId)) {
				continue;
			}

			if (objectsToSetIntoDirections.containsKey(direction) && !initialObjects.contains(oppositeObjectId)) { //меняем ОН на объект данного направления, учитывая тех и этих владельцев
				List<PlayerColor> oppositeObjectOwners = oppositeObject.getOwners();
				int oppositeObjectRow = Direction.getNeighborRow(direction, coordinates.getRow());
				int oppositeObjectCol = Direction.getNeighborCol(direction, coordinates.getCol());
				changeOneObjectToAnotherEverywhere(oppositeObjectId, directionObject, field, Coordinates.builder().row(oppositeObjectRow).col(oppositeObjectCol).build());
				directionObject.getOwners().addAll(oppositeObjectOwners);

			} else if (initialObjects.contains(oppositeObjectId)) {  //ОН уже присвоен другому направлению этого тайла, присваеваем ОН данному направлению
				if (!objectsToSetIntoDirections.containsKey(direction)) {
					EnumSet<Direction> directionsWithSameObject = getDirectionsWithSameObjectAsInThis(roadMap, direction);
					for (Direction directionWithSameObject : directionsWithSameObject) {
						objectsToSetIntoDirections.put(directionWithSameObject, oppositeObject);
					}
				}
				entry.setValue(oppositeObject);
			}
			else { //2)присваеваем данному направлению ОН и 1)запоминаем все направления, куда надо также добавить ОН
				if (Objects.equals(directionObjectId, tileDescription.getMeepledObjectId())) {
					tileDescription.setMeepledObjectId(oppositeObjectId);
				}
				initialObjects.add(oppositeObjectId);
				oppositeObject.getOwners().addAll(directionObject.getOwners());
				EnumSet<Direction> directionsWithSameObject = getDirectionsWithSameObjectAsInThis(roadMap, direction); //получаем до манипуляций с октантом
				for (Direction directionWithSameObject : directionsWithSameObject) {
					objectsToSetIntoDirections.put(directionWithSameObject, oppositeObject);
				}
				entry.setValue(oppositeObject);
			}
			objectsToSetIntoDirections.remove(direction);
		}
		objectsToSetIntoDirections.keySet().forEach(direction -> roadMap.put(direction, objectsToSetIntoDirections.get(direction)));
	}

	private TileObject getObjectById(UUID selectedObjectId, ActualTileDescription tileDescription) {
		TileObject arealObject = tileDescription.getOctantsMap().values().stream().filter(object -> Objects.equals(selectedObjectId, object.getId())).findAny().orElse(null);
		if (Objects.nonNull(arealObject)) {
			return arealObject;
		}
		TileObject linearObject = tileDescription.getRoadMap().values().stream().filter(object -> Objects.equals(selectedObjectId, object.getId())).findAny().orElse(null);
		if (Objects.nonNull(linearObject)) {
			return linearObject;
		}
		TileObject cloisterObject = tileDescription.getCloister();
		if (Objects.equals(cloisterObject.getId(), selectedObjectId)) {
			return cloisterObject;
		}
		throw new IllegalStateException();
	}

	private EnumSet<OctantOrder> getOctantsWithSameObjectAsInThis(Map<OctantOrder, TileObject> octantsMap, OctantOrder octant) {
		UUID objectsId = octantsMap.get(octant).getId();
		EnumSet<OctantOrder> octantsWithSameObject = EnumSet.noneOf(OctantOrder.class);
		octantsMap.keySet().forEach(octantToCheck -> {
			if (octantToCheck == octant) {
				return;
			}
			if (Objects.equals(octantsMap.get(octantToCheck).getId(), objectsId)) {
				octantsWithSameObject.add(octantToCheck);
			}
		});
		return octantsWithSameObject;
	}

	private EnumSet<Direction> getDirectionsWithSameObjectAsInThis(Map<Direction, TileObject> roadMap, Direction direction) {
		UUID objectsId = roadMap.get(direction).getId();
		EnumSet<Direction> directionsWithSameObject = EnumSet.noneOf(Direction.class);
		roadMap.keySet().forEach(directionToCheck -> {
			if (directionToCheck == direction) {
				return;
			}
			if (Objects.equals(roadMap.get(directionToCheck).getId(), objectsId)) {
				directionsWithSameObject.add(directionToCheck);
			}
		});
		return directionsWithSameObject;
	}

	//todo создать итератор по объекту/ метод, возвращающий сет тайлов с объектом
	private void changeOneObjectToAnotherEverywhere(UUID oneObjectId, TileObject anotherObject, FieldCell[][] field, Coordinates coordinates) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return;
		}
		int changedAreas = changeOneObjectToAnother(oneObjectId, anotherObject, tileDescription);
		if (changedAreas == 0) {
			return;
		}
		Neighbors neighbors = getNeighbors(field, row, col);
		if (Objects.nonNull(neighbors.getUpCell())) {
			changeOneObjectToAnotherEverywhere(oneObjectId, anotherObject, field, Coordinates.builder().row(row - 1).col(col).build());
		}
		if (Objects.nonNull(neighbors.getRightCell())) {
			changeOneObjectToAnotherEverywhere(oneObjectId, anotherObject, field, Coordinates.builder().row(row).col(col + 1).build());
		}
		if (Objects.nonNull(neighbors.getDownCell())) {
			changeOneObjectToAnotherEverywhere(oneObjectId, anotherObject, field, Coordinates.builder().row(row + 1).col(col).build());
		}
		if (Objects.nonNull(neighbors.getLeftCell())) {
			changeOneObjectToAnotherEverywhere(oneObjectId, anotherObject, field, Coordinates.builder().row(row).col(col - 1).build());
		}
	}

	private int changeOneObjectToAnother(UUID oneObjectId, TileObject anotherObject, ActualTileDescription tileDescription) {
		if (anotherObject.getType() == FIELD || anotherObject.getType() == CITY) {
			Map<OctantOrder, TileObject> octantsMap = tileDescription.getOctantsMap();
			AtomicInteger changedOctants = new AtomicInteger();
			octantsMap.entrySet().forEach(entry -> {
				UUID id = entry.getValue().getId();
				if (Objects.equals(id, oneObjectId)) {
					entry.setValue(anotherObject);
					changedOctants.getAndIncrement();
				}
			});
			if (Objects.equals(oneObjectId, tileDescription.getMeepledObjectId())) {
				tileDescription.setMeepledObjectId(anotherObject.getId());
			}
			return changedOctants.get();
		}
		if (anotherObject.getType() == ROAD) {
			Map<Direction, TileObject> roadMap = tileDescription.getRoadMap();
			AtomicInteger changedDirections = new AtomicInteger();
			roadMap.entrySet().forEach(entry -> {
				UUID id = entry.getValue().getId();
				if (Objects.equals(id, oneObjectId)) {
					entry.setValue(anotherObject);
					changedDirections.getAndIncrement();
				}
			});
			if (Objects.equals(oneObjectId, tileDescription.getMeepledObjectId())) {
				tileDescription.setMeepledObjectId(anotherObject.getId());
			}
			return changedDirections.get();
		}
		throw new IllegalStateException();
	}

	public void showAllObjectsAndTheirOwners(FieldCell[][] field) { //todo remove
		log.info("START showAllObjectsAndTheirOwners");
		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[0].length; col++) {
				log.info("processing {};{}", row, col);
				ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
				if (Objects.isNull(tileDescription)) {
					log.info("empty cell");
					continue;
				}
				Map<OctantOrder, TileObject> octantsMap = tileDescription.getOctantsMap();
				octantsMap.forEach((octant, object) -> log.info("{} has {} with id {} and owners {}; completed: {}", octant, object.getType(), object.getId(), object.getOwners(), object.isCompleted()));
				Map<Direction, TileObject> roadMap = tileDescription.getRoadMap();
				roadMap.forEach((direction, object) -> {
					if (Objects.nonNull(object)) {
						log.info("{} has {} with id {} and owners {}", direction, object.getType(), object.getId(), object.getOwners());
					}
				});
				TileObject cloister = tileDescription.getCloister();
				if (Objects.nonNull(cloister)) {
					log.info("Cell has {} with id {} and owners {} and {} neighbor(s)", cloister.getType(), cloister.getId(), cloister.getOwners(), getNumberOfCloistersNeighbors(field, Coordinates.builder().row(row).col(col).build()));
				}
			}
		}
	}

	public void checkObjectsCompletion(FieldCell[][] field, Coordinates coordinates, Map<PlayerColor, Integer> playersPoints,
																		 Map<PlayerColor, Integer> availableMeeples) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
		Set<TileObject> objects = getTileObjectsToCheckCompletion(tileDescription);
		for (TileObject object : objects) {
			if (isObjectCompletedEverywhere(object, field, coordinates, null, new HashSet<>())) {
				log.info("{} {} now is completed", object.getType(), object.getId());
				object.setCompleted(true);
				if (!CollectionUtils.isEmpty(object.getOwners())) {
					countPointsForObjectEverywhere(object, field, coordinates, playersPoints, false);
					returnMeeplesToBox(availableMeeples, object.getOwners());
					object.setOwners(Collections.emptyList());
					removeAllMeeplesOfCompletedObject(object, field, coordinates, null, new HashSet<>());
				}
			}
		}
		log.info("checkObjectsCompletion: now {};{} is: {}", row, col, field[row][col]);
		checkCloistersCompletion(field, coordinates, playersPoints, availableMeeples);
	}

	private void returnMeeplesToBox(Map<PlayerColor, Integer> availableMeeples, List<PlayerColor> owners) {
		for (PlayerColor coowner : owners) {
			availableMeeples.put(coowner, availableMeeples.get(coowner) + 1);
		}
	}

	private void checkCloistersCompletion(FieldCell[][] field, Coordinates coordinates, Map<PlayerColor, Integer> playersPoints,
																				Map<PlayerColor, Integer> availableMeeples) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		for (int chRow = row - 1; chRow <= row + 1; chRow++) {
			for (int chCol = col - 1; chCol <= col + 1; chCol++) {
				Coordinates chCoordinates = Coordinates.builder().row(chRow).col(chCol).build();
				if (areCoordinatesIllegal(field, chCoordinates)) {
					continue;
				}
				ActualTileDescription tileDescription = field[chRow][chCol].getActualTileDescription();
				if (Objects.isNull(tileDescription)) {
					continue;
				}
				log.info("processing {};{} for cloister");
				TileObject cloister = tileDescription.getCloister();
				if (Objects.isNull(cloister)) {
					continue;
				}
				log.info("found cloister");
				if (CollectionUtils.isEmpty(cloister.getOwners())) {
					continue;
				}
				log.info("found its owners");
				if (getNumberOfCloistersNeighbors(field, chCoordinates) == 8) {
					log.info("cloister is completed!");
					countPointsForObjectEverywhere(cloister, field, chCoordinates, playersPoints, false);
					PlayerColor owner = cloister.getOwners().get(0);
					availableMeeples.put(owner, availableMeeples.get(owner) + 1);
					cloister.setOwners(Collections.emptyList());
					cloister.setCompleted(true);
					removeMeeplesOfObjectFromTile(cloister, tileDescription);
				}
			}
		}
	}

	private Set<TileObject> getTileObjectsToCheckCompletion(ActualTileDescription tileDescription) {
		Set<TileObject> objectsToCheck = new HashSet<>();
		objectsToCheck.addAll(tileDescription.getOctantsMap().values().stream().filter(obj -> obj.getType() == CITY).toList());
		objectsToCheck.addAll(tileDescription.getRoadMap().values().stream().filter(Objects::nonNull).toList());
		return objectsToCheck;
	}

	private void removeAllMeeplesOfCompletedObject(TileObject object, FieldCell[][] field, Coordinates coordinates,
																								 Direction exceptBorder, Set<Coordinates> checked) {
		if (areCoordinatesIllegal(field, coordinates)) {
			return;
		}
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return;
		}
		if (checked.stream().anyMatch(coo -> Objects.equals(coo.getRow(), row) && Objects.equals(coo.getCol(), col))) {
			return;
		}
		removeMeeplesOfObjectFromTile(object, tileDescription);
		checked.add(coordinates);

		if (object.getType() == CITY) {
			Set<Direction> bordersToCheck = getBordersToCheckForArealObject(exceptBorder, object, tileDescription);
			for (Direction border : bordersToCheck) {
				removeAllMeeplesByNeighbor(border, field, coordinates, object, checked);
			}
			return;
		}
		if (object.getType() == ROAD) {
			Set<Direction> directionsToCheck = getDirectionsToCheckForRoad(exceptBorder, object, tileDescription);
			for (Direction direction : directionsToCheck) {
				removeAllMeeplesByNeighbor(direction, field, coordinates, object, checked);
			}
			return;
		}
		throw new IllegalStateException();
	}

	private void removeAllMeeplesByNeighbor(Direction border, FieldCell[][] field, Coordinates coordinates, TileObject object, Set<Coordinates> checked) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		int neighborRow = Direction.getNeighborRow(border, row);
		int neighborCol = Direction.getNeighborCol(border, col);
		Direction oppositeBorder = Direction.getActualDirection(border, 2);
		removeAllMeeplesOfCompletedObject(object, field, Coordinates.builder().row(neighborRow).col(neighborCol).build(), oppositeBorder, checked);
	}

	private Set<Direction> getBordersToCheckForArealObject(Direction exceptBorder, TileObject city, ActualTileDescription tileDescription) {
		return Arrays.stream(Direction.values())
				.filter(direction -> direction != exceptBorder)
				.filter(direction -> hasArealObjectSuchBorder(direction, city, tileDescription))
				.collect(Collectors.toSet());
	}

	private void removeMeeplesOfObjectFromTile(TileObject object, ActualTileDescription tileDescription) {
		if (Objects.equals(tileDescription.getMeepledObjectId(), object.getId())) {
			tileDescription.setMeepledObjectId(null);
			tileDescription.setMeeple(null);
			tileDescription.setMeepleAnchors(null);
		}
	}

	//todo создать итератор по объекту/ метод, возвращающий сет тайлов с объектом
	private boolean isObjectCompletedEverywhere(TileObject object, FieldCell[][] field, Coordinates coordinates, Direction exceptBorder, Set<Coordinates> checked) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		if (areCoordinatesIllegal(field, coordinates)) {
			return false;
		}
		ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return false;
		}
		if (checked.stream().anyMatch(coo -> Objects.equals(coo.getRow(), row) && Objects.equals(coo.getCol(), col))) {
			return true;
		}
		checked.add(coordinates);
		if (object.getType() == CITY) {
			Set<Direction> bordersToCheck = getBordersToCheckForArealObject(exceptBorder, object, tileDescription);
			for (Direction border : bordersToCheck) {
				if (!checkObjectCompletionByNeighbor(border, coordinates, object, field, checked)) {
					return false;
				}
			}
			return true;
		}
		if (object.getType() == ROAD) {
			Set<Direction> directionsToCheck = getDirectionsToCheckForRoad(exceptBorder, object, tileDescription);
			for (Direction direction : directionsToCheck) {
				if (!checkObjectCompletionByNeighbor(direction, coordinates, object, field, checked)) {
					return false;
				}
			}
			return true;
		}

		throw new IllegalStateException();
	}

	private int getNumberOfCloistersNeighbors(FieldCell[][] field, Coordinates coordinates) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		int numberOfNeighbors = 0;
		for (int chRow = row - 1; chRow <= row + 1; chRow++) {
			for (int chCol = col - 1; chCol <= col + 1; chCol++) {
				if (areCoordinatesIllegal(field, Coordinates.builder().row(chRow).col(chCol).build())) {
					continue;
				}
				if (Objects.nonNull(field[chRow][chCol].getActualTileDescription())) {
					numberOfNeighbors++;
				}
			}
		}
		log.info("numberOfCloistersNeighbors = {}", numberOfNeighbors - 1);
		return numberOfNeighbors - 1;
	}

	private boolean checkObjectCompletionByNeighbor(Direction directionToCheck, Coordinates coordinates, TileObject object, FieldCell[][] field, Set<Coordinates> checked) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		int neighborRow = Direction.getNeighborRow(directionToCheck, row);
		int neighborCol = Direction.getNeighborCol(directionToCheck, col);
		Direction oppositeBorder = Direction.getActualDirection(directionToCheck, 2);
		return isObjectCompletedEverywhere(object, field, Coordinates.builder().row(neighborRow).col(neighborCol).build(), oppositeBorder, checked);
	}

	private boolean hasArealObjectSuchBorder(Direction direction, TileObject object, ActualTileDescription tileDescription) {
		Set<OctantOrder> octants = Direction.getOctantsByDirection(direction);
		Map<OctantOrder, TileObject> octantsMap = tileDescription.getOctantsMap();
		return octants.stream().anyMatch(octant -> Objects.equals(octantsMap.get(octant).getId(), object.getId()));
	}


	private Set<Direction> getDirectionsToCheckForRoad(Direction exceptDirection, TileObject road, ActualTileDescription tileDescription) {
		Map<Direction, TileObject> roadMap = tileDescription.getRoadMap();
		return roadMap.entrySet().stream()
				.filter(entry -> Objects.nonNull(entry.getValue())
						&& Objects.equals(entry.getValue().getId(), road.getId())
						&& entry.getKey() != exceptDirection)
				.map(Map.Entry::getKey)
				.collect(Collectors.toSet());
	}

	private boolean areCoordinatesIllegal(FieldCell[][] field, Coordinates coordinates) {
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		int rowsCount = field.length;
		int columnsCount = field[0].length;
		return row < 0 || row >= rowsCount || col < 0 || col >= columnsCount;
	}

	private void countPointsForObjectEverywhere(TileObject object, FieldCell[][] field, Coordinates coordinates,
																							Map<PlayerColor, Integer> playersPoints, boolean isFinalCount) {
		Integer count;
		if (object.getType() == CITY) {
			count = countPointsForCity(object, field, coordinates, null, new HashSet<>(), isFinalCount);
		} else if (object.getType() == ROAD) {
			count = countPointsForRoad(object, field, coordinates, null, new HashSet<>());
		} else if (object.getType() == CLOISTER) {
			count = getNumberOfCloistersNeighbors(field, coordinates) + 1;
		} else if (object.getType() == FIELD) {
			count = getNumberOfComletedCitiesInField(object, field, coordinates, null, new HashSet<>(), new HashSet<>()) * 3;
		} else {
			throw new IllegalStateException();
		}
		Set<PlayerColor> pointsRecipients = getPointsRecipients(object);
		log.info("{} got {} points", pointsRecipients, count);
		for (PlayerColor player : pointsRecipients) {
			playersPoints.put(player, playersPoints.get(player) + count);
		}
		log.info("now playersPoints are: {}", playersPoints);
	}

	private Integer getNumberOfComletedCitiesInField(TileObject object, FieldCell[][] field, Coordinates coordinates, Direction exceptBorder,
																									 Set<Coordinates> checkedTiles, Set<UUID> completedCitiesIds) {
		if (areCoordinatesIllegal(field, coordinates)) {
			return 0;
		}
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return 0;
		}
		if (checkedTiles.stream().anyMatch(coo -> Objects.equals(coo.getRow(), row) && Objects.equals(coo.getCol(), col))) {
			return 0;
		}
		int count = countFieldCompletedUncheckedNeighborCities(object.getId(), tileDescription, completedCitiesIds);
		checkedTiles.add(coordinates);
		Set<Direction> bordersToCheck = getBordersToCheckForArealObject(exceptBorder, object, tileDescription);
		for (Direction border : bordersToCheck) {
			int neighborRow = Direction.getNeighborRow(border, row);
			int neighborCol = Direction.getNeighborCol(border, col);
			Direction oppositeBorder = Direction.getActualDirection(border, 2);
			count = count + getNumberOfComletedCitiesInField(object, field, Coordinates.builder().row(neighborRow).col(neighborCol).build(),
					oppositeBorder, checkedTiles, completedCitiesIds);
		}
		return count;
	}

	private Integer countFieldCompletedUncheckedNeighborCities(UUID fieldId, ActualTileDescription tileDescription,
																														 Set<UUID> completedCitiesIds) {
		int count = 0;
		Set<UUID> completedUncheckedCitiesIds = tileDescription.getOctantsMap().values().stream()
				.filter(obj -> obj.getType() == CITY)
				.filter(TileObject::isCompleted)
				.map(TileObject::getId)
				.filter(id -> !completedCitiesIds.contains(id))
				.collect(Collectors.toSet());
		log.info("completedUncheckedCitiesIds here: {}", completedUncheckedCitiesIds);
		for (UUID cityId : completedUncheckedCitiesIds) {
			if (areObjectsNeighbors(tileDescription.getOctantsMap(), fieldId, cityId)) {
				log.info("found completed neighbor city!");
				count++;
				completedCitiesIds.add(cityId);
			}
		}
		return count;
	}

	private boolean areObjectsNeighbors(Map<OctantOrder, TileObject> octantsMap, UUID fieldId, UUID cityId) {
		for (OctantOrder fieldOctant : getOctantsWithObject(fieldId, octantsMap)) {
			for (OctantOrder cityOctant : getOctantsWithObject(cityId, octantsMap)) {
				if (OctantOrder.areOctantsNeighbors(fieldOctant, cityOctant)) {
					return true;
				}
			}
		}
		return false;
	}

	private Set<PlayerColor> getPointsRecipients(TileObject object) {
		Map<PlayerColor, Integer> countMap = new EnumMap<>(PlayerColor.class);
		for (PlayerColor element : object.getOwners()) {
			countMap.put(element, countMap.getOrDefault(element, 0) + 1);
		}
		int maxCount = Collections.max(countMap.values());
		Set<PlayerColor> recipients = new HashSet<>();
		for (Map.Entry<PlayerColor, Integer> entry : countMap.entrySet()) {
			if (entry.getValue() == maxCount) {
				recipients.add(entry.getKey());
			}
		}
		return recipients;
	}

	//todo создать итератор по объекту/ метод, возвращающий сет тайлов с объектом
	private Integer countPointsForCity(TileObject city, FieldCell[][] field, Coordinates coordinates, Direction exceptBorder, Set<Coordinates> checked, boolean isFinalCount) {
		if (areCoordinatesIllegal(field, coordinates)) {
			return 0;
		}
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return 0;
		}
		if (checked.stream().anyMatch(coo -> Objects.equals(coo.getRow(), row) && Objects.equals(coo.getCol(), col))) {
			return 0;
		}
		int countsForTile = isFinalCount ? 1 : 2;
		int countsForShield = isFinalCount ? 1 : 2;
		int count = countsForTile;
		if (Boolean.TRUE.equals(tileDescription.getCityWithShield())) {
			count = count + countsForShield;
		}
		checked.add(coordinates);
		Set<Direction> bordersToCheck = getBordersToCheckForArealObject(exceptBorder, city, tileDescription);
		for (Direction border : bordersToCheck) {
			int neighborRow = Direction.getNeighborRow(border, row);
			int neighborCol = Direction.getNeighborCol(border, col);
			Direction oppositeBorder = Direction.getActualDirection(border, 2);
			count = count + countPointsForCity(city, field, Coordinates.builder().row(neighborRow).col(neighborCol).build(), oppositeBorder, checked, isFinalCount);
		}
		return count;
	}

	//todo создать итератор по объекту/ метод, возвращающий сет тайлов с объектом
	private Integer countPointsForRoad(TileObject road, FieldCell[][] field, Coordinates coordinates, Direction exceptBorder, Set<Coordinates> checked) {
		if (areCoordinatesIllegal(field, coordinates)) {
			return 0;
		}
		int row = coordinates.getRow();
		int col = coordinates.getCol();
		ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return 0;
		}
		if (checked.stream().anyMatch(coo -> Objects.equals(coo.getRow(), row) && Objects.equals(coo.getCol(), col))) {
			return 0;
		}
		int count = 1;
		checked.add(coordinates);
		Set<Direction> directionsToCheck = getDirectionsToCheckForRoad(exceptBorder, road, tileDescription);
		for (Direction direction : directionsToCheck) {
			int neighborRow = Direction.getNeighborRow(direction, row);
			int neighborCol = Direction.getNeighborCol(direction, col);
			Direction oppositeBorder = Direction.getActualDirection(direction, 2);
			count = count + countPointsForRoad(road, field, Coordinates.builder().row(neighborRow).col(neighborCol).build(), oppositeBorder, checked);
		}
		return count;
	}



	public Button getButtonForFreeObject(Anchors anchors) {
		Button btn = new Button();
		AnchorPane.setTopAnchor(btn, anchors.getTopAnchor() - 5);
		AnchorPane.setLeftAnchor(btn, anchors.getLeftAnchor() - 5);
		btn.setPrefWidth(10);
		btn.setStyle("-fx-font-size: 5px;");
		return btn;
	}

	public void finalPointsCount(FieldCell[][] field, Map<PlayerColor, Integer> playersPoints, Map<PlayerColor, Integer> availableMeeples) {
		log.info("finalPointsCount");
		Map<TileObject, Coordinates> objectsToCount = getAllMeepledObjects(field);
		objectsToCount.forEach((object, coordinates) -> {
			log.info("processing {} {} with owner(s) {}", object.getType(), object.getId(), object.getOwners());
			countPointsForObjectEverywhere(object, field, coordinates, playersPoints, true);
			returnMeeplesToBox(availableMeeples, object.getOwners());
			object.setOwners(Collections.emptyList());
		});
		removeAllMeeples(field);
	}

	private void removeAllMeeples(FieldCell[][] field) {
		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[0].length; col++) {
				ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
				if (Objects.isNull(tileDescription)) {
					continue;
				}
				tileDescription.setMeeple(null);
			}
		}
	}

	private Map<TileObject, Coordinates> getAllMeepledObjects(FieldCell[][] field) {
		Map<TileObject, Coordinates> allMeepledObjects = new HashMap<>();
		for (int row = 0; row < field.length; row++) {
			for (int col = 0; col < field[0].length; col++) {
				ActualTileDescription tileDescription = field[row][col].getActualTileDescription();
				if (Objects.isNull(tileDescription)) {
					continue;
				}
				putMeepledObjectsIntoMap(tileDescription, allMeepledObjects, Coordinates.builder().row(row).col(col).build());
			}
		}
		log.info("AllMeepledObjects: {}", allMeepledObjects);
		return allMeepledObjects;
	}

	private void putMeepledObjectsIntoMap(ActualTileDescription tileDescription, Map<TileObject, Coordinates> allMeepledObjects,
																				Coordinates coordinates) {
		Set<TileObject> meepledObjects = getAllMeepledObjectsOfTheTile(tileDescription);
		for (TileObject object : meepledObjects) {
			allMeepledObjects.put(object, coordinates);
		}
	}

	private Set<TileObject> getAllMeepledObjectsOfTheTile(ActualTileDescription tileDescription) {
		Set<TileObject> meepledObjectsOfTheTile = new HashSet<>();
		Collection<TileObject> arealObjects = tileDescription.getOctantsMap().values();
		Collection<TileObject> linearObjects = tileDescription.getRoadMap().values();
		TileObject cloister = tileDescription.getCloister();
		meepledObjectsOfTheTile.addAll(arealObjects);
		meepledObjectsOfTheTile.addAll(linearObjects);
		meepledObjectsOfTheTile.add(cloister);
		return meepledObjectsOfTheTile.stream()
				.filter(Objects::nonNull)
				.filter(obj -> !CollectionUtils.isEmpty(obj.getOwners()))
				.collect(Collectors.toSet());
	}
}
