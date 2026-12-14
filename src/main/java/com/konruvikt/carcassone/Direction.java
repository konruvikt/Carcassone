package com.konruvikt.carcassone;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import static com.konruvikt.carcassone.OctantOrder.OCTANT_1;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_2;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_3;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_4;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_5;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_6;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_7;
import static com.konruvikt.carcassone.OctantOrder.OCTANT_8;

@Getter
@AllArgsConstructor
public enum Direction {
	NORTH(1),
	EAST(2),
	SOUTH(3),
	WEST(4);

	private final Integer order;

	public static Direction getActualDirection(Direction originalDirection, int clockwiseTurns) {
		int originalOrder = originalDirection.getOrder();
		int desiredOrder = (originalOrder + clockwiseTurns) % 4;
		return Arrays.stream(Direction.values()).filter(oo -> (oo.getOrder() % 4) == desiredOrder).findFirst().orElse(null);
	}

	public static Direction getOriginalDirection(Direction actualDirection, int clockwiseTurns) {
		int actualOrder = actualDirection.getOrder();
		int originalOrder = (actualOrder + 4 - clockwiseTurns) % 4;
		return Arrays.stream(Direction.values()).filter(oo -> (oo.getOrder() % 4) == originalOrder).findFirst().orElse(null);
	}

	public static int getNeighborRow(Direction border, int currentRow) {
		switch (border) {
			case NORTH -> {
				return currentRow - 1;
			}
			case EAST, WEST -> {
				return currentRow;
			}
			case SOUTH -> {
				return currentRow + 1;
			}
		}
		throw new IllegalArgumentException();
	}

	public static int getNeighborCol(Direction border, int currentCol) {
		switch (border) {
			case NORTH, SOUTH -> {
				return currentCol;
			}
			case EAST -> {
				return currentCol + 1;
			}
			case WEST -> {
				return currentCol - 1;
			}
		}
		throw new IllegalArgumentException();

	}

	public static Set<OctantOrder> getOctantsByDirection(Direction direction) {
		switch (direction) {
			case NORTH -> {
				return EnumSet.of(OCTANT_1, OCTANT_8);
			}
			case EAST -> {
				return EnumSet.of(OCTANT_2, OCTANT_3);
			}
			case SOUTH -> {
				return EnumSet.of(OCTANT_4, OCTANT_5);
			}
			case WEST -> {
				return EnumSet.of(OCTANT_6, OCTANT_7);
			}
		}
		throw new IllegalArgumentException();
	}

	public static TileObject getOppositeLinearObject(Direction originalDirection, Neighbors neighbors) {
		switch (originalDirection) {
			case NORTH -> {
				FieldCell upCell = neighbors.getUpCell();
				return getLinearObjectIfExists(upCell, SOUTH);}
			case EAST -> {
				FieldCell rightCell = neighbors.getRightCell();
				return getLinearObjectIfExists(rightCell, WEST);}
			case SOUTH -> {
				FieldCell downCell = neighbors.getDownCell();
				return getLinearObjectIfExists(downCell, NORTH);}
			case WEST -> {
				FieldCell leftCell = neighbors.getLeftCell();
				return getLinearObjectIfExists(leftCell, EAST);}
			default -> {
				throw new IllegalArgumentException();
			}
		}
	}

	private static TileObject getLinearObjectIfExists(FieldCell cell, Direction direction) {
		if (Objects.isNull(cell)) {
			return null;
		}
		ActualTileDescription tileDescription = cell.getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return null;
		}
		return tileDescription.getRoadMap().get(direction);
	}


}

