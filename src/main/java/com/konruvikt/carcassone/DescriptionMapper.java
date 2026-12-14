package com.konruvikt.carcassone;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.konruvikt.carcassone.Direction.EAST;
import static com.konruvikt.carcassone.Direction.NORTH;
import static com.konruvikt.carcassone.Direction.SOUTH;
import static com.konruvikt.carcassone.Direction.WEST;
import static com.konruvikt.carcassone.Direction.getOriginalDirection;
import static com.konruvikt.carcassone.ObjectType.CLOISTER;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_1;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_2;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_3;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_4;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_5;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_6;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_7;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_8;

@Component
@Slf4j
public class DescriptionMapper {

	public ActualTileDescription getActualTileDescription(TileDescription description, int clockwiseTurns) {
		clockwiseTurns = clockwiseTurns % 4;
		Map<Direction, Border> bordersByDirectionMap = getBordersByDirectionMap(description, clockwiseTurns);
		return ActualTileDescription.builder()
				.path(description.getPath())
				.clockwiseTurns(clockwiseTurns)
				.octantsMap(getTileArealObjects(description, clockwiseTurns))
				.roadMap(getTileLinearObjects(description, clockwiseTurns))
				.northBorder(bordersByDirectionMap.get(NORTH))
				.eastBorder(bordersByDirectionMap.get(EAST))
				.southBorder(bordersByDirectionMap.get(SOUTH))
				.westBorder(bordersByDirectionMap.get(WEST))
				.cloister(Boolean.TRUE.equals(description.getWithCloister()) ? TileObject.builder().id(UUID.randomUUID()).type(CLOISTER).owners(new ArrayList<>()).isCompleted(false).build() : null)
				.cityWithShield(description.getCityWithShield())
				.meepledObjectId(null)
				.meeple(null)
				.build();
	}

	public Map<Direction, Border> getBordersByDirectionMap(TileDescription description, int clockwiseTurns) {
		Map<Direction, Border> bordersByDirectionMap = new EnumMap<>(Direction.class);
		Arrays.asList(Direction.values()).forEach(actualDirection -> {
			Direction originalDirection = getOriginalDirection(actualDirection, clockwiseTurns);
			switch (originalDirection) {
				case NORTH -> bordersByDirectionMap.put(actualDirection, description.getNorthBorder());
				case EAST -> bordersByDirectionMap.put(actualDirection, description.getEastBorder());
				case SOUTH -> bordersByDirectionMap.put(actualDirection, description.getSouthBorder());
				case WEST -> bordersByDirectionMap.put(actualDirection, description.getWestBorder());
			}
		});
		return bordersByDirectionMap;
	}

	private Map<OctantOrder, TileObject> getTileArealObjects(TileDescription description, int clockwiseTurns) {
		Map<OctantType, List<OctantOrder>> octantsOfTypeMap = new EnumMap<>(OctantType.class);
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_1, clockwiseTurns)), description.getOctantType1());
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_2, clockwiseTurns)), description.getOctantType2());
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_3, clockwiseTurns)), description.getOctantType3());
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_4, clockwiseTurns)), description.getOctantType4());
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_5, clockwiseTurns)), description.getOctantType5());
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_6, clockwiseTurns)), description.getOctantType6());
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_7, clockwiseTurns)), description.getOctantType7());
		addToOctantsMap(octantsOfTypeMap, List.of(OctantOrder.getOctantWithClockwiseTurns(OCTANT_8, clockwiseTurns)), description.getOctantType8());

		Map<OctantOrder, TileObject> objectOfOctantMap = new EnumMap<>(OctantOrder.class);

		octantsOfTypeMap.keySet().forEach(type -> {
			TileObject newObject = TileObject.builder().id(UUID.randomUUID()).type(type.getObjectType()).owners(new ArrayList<>()).isCompleted(false).build();
			List<OctantOrder> octantOrders = octantsOfTypeMap.get(type);
			octantOrders.forEach(order -> objectOfOctantMap.put(order, newObject));
		});
		return objectOfOctantMap;
	}

	private void addToOctantsMap(Map<OctantType, List<OctantOrder>> map, List<OctantOrder> newOctantOrder, OctantType type) {
		map.merge(type, newOctantOrder, (existingList, newElement) -> {
			List<OctantOrder> modifiedList = new ArrayList<>(existingList);
			modifiedList.addAll(newElement);
			return modifiedList;
		});
	}

	private Map<Direction, TileObject> getTileLinearObjects(TileDescription description, int clockwiseTurns) {
		Map<Road, List<Direction>> roadsOfTileMap = new EnumMap<>(Road.class);
		addToRoadMap(roadsOfTileMap, List.of(Direction.getActualDirection(NORTH, clockwiseTurns)), description.getNorthRoad());
		addToRoadMap(roadsOfTileMap, List.of(Direction.getActualDirection(EAST, clockwiseTurns)), description.getEastRoad());
		addToRoadMap(roadsOfTileMap, List.of(Direction.getActualDirection(SOUTH, clockwiseTurns)), description.getSouthRoad());
		addToRoadMap(roadsOfTileMap, List.of(Direction.getActualDirection(WEST, clockwiseTurns)), description.getWestRoad());

		Map<Direction, TileObject> roadsByDirectionsMap = new EnumMap<>(Direction.class);

		roadsOfTileMap.keySet().forEach(type -> {
			TileObject newObject = TileObject.builder().id(UUID.randomUUID()).type(type.getType()).owners(new ArrayList<>()).isCompleted(false).build();
			List<Direction> directionsOfTheRoad = roadsOfTileMap.get(type);
			directionsOfTheRoad.forEach(direction -> roadsByDirectionsMap.put(direction, newObject));
		});
		return roadsByDirectionsMap;
	}

	private void addToRoadMap(Map<Road, List<Direction>> map, List<Direction> newDirection, Road road) {
		if (Objects.nonNull(road)) {
			map.merge(road, newDirection, (existingList, newElement) -> {
				List<Direction> modifiedList = new ArrayList<>(existingList);
				modifiedList.addAll(newElement);
				return modifiedList;
			});
		}
	}
}
