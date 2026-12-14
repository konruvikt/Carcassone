package com.konruvikt.carcassone;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

@Getter
@AllArgsConstructor
public enum OctantOrder {
	OCTANT_1(1),
	OCTANT_2(2),
	OCTANT_3(3),
	OCTANT_4(4),
	OCTANT_5(5),
	OCTANT_6(6),
	OCTANT_7(7),
	OCTANT_8(8);

	private final Integer order;

	public static OctantOrder getOctantWithClockwiseTurns(OctantOrder originalOctant, int clockwiseTurns) {
		int originalOrder = originalOctant.order;
		int desiredOrder = (originalOrder + clockwiseTurns * 2) % 8;
		return Arrays.stream(OctantOrder.values()).filter(oo -> (oo.getOrder() % 8) == desiredOrder).findFirst().orElse(null);
	}

	public static Integer getNeighbourRowOfTheOctant(OctantOrder octant, Integer row) {
		switch (octant) {
			case OCTANT_1, OCTANT_8 -> {
				return row - 1;
			}
			case OCTANT_2, OCTANT_3, OCTANT_6, OCTANT_7 -> {
				return row;
			}
			case OCTANT_4, OCTANT_5 -> {
				return row + 1;
			}
		}
		throw new IllegalArgumentException();
	}

	public static Integer getNeighbourColumnOfTheOctant(OctantOrder octant, Integer column) {
		switch (octant) {
			case OCTANT_1, OCTANT_8, OCTANT_4, OCTANT_5 -> {
				return column;
			}
			case OCTANT_2, OCTANT_3 -> {
				return column + 1;
			}
			case OCTANT_6, OCTANT_7 -> {
				return column - 1;
			}
		}
		throw new IllegalArgumentException();
	}

	public static TileObject getOppositeArealObject(OctantOrder originalOctant, Neighbors neighbors) {
		switch (originalOctant) {
			case OCTANT_1 -> {
				FieldCell upCell = neighbors.getUpCell();
				return getArealObjectIfExists(upCell, OCTANT_4);}
			case OCTANT_2 -> {
				FieldCell rightCell = neighbors.getRightCell();
				return getArealObjectIfExists(rightCell, OCTANT_7);}
			case OCTANT_3 -> {
				FieldCell rightCell = neighbors.getRightCell();
				return getArealObjectIfExists(rightCell, OCTANT_6);}
			case OCTANT_4 -> {
				FieldCell downCell = neighbors.getDownCell();
				return getArealObjectIfExists(downCell, OCTANT_1);}
			case OCTANT_5 -> {
				FieldCell downCell = neighbors.getDownCell();
				return getArealObjectIfExists(downCell, OCTANT_8);}
			case OCTANT_6 -> {
				FieldCell leftCell = neighbors.getLeftCell();
				return getArealObjectIfExists(leftCell, OCTANT_3);}
			case OCTANT_7 -> {
				FieldCell leftCell = neighbors.getLeftCell();
				return getArealObjectIfExists(leftCell, OCTANT_2);}
			case OCTANT_8 -> {
				FieldCell upCell = neighbors.getUpCell();
				return getArealObjectIfExists(upCell, OCTANT_5);}
			default -> {
				return null;
			}
		}
	}

	private static TileObject getArealObjectIfExists(FieldCell cell, OctantOrder octantOrder) {
		if (Objects.isNull(cell)) {
			return null;
		}
		ActualTileDescription tileDescription = cell.getActualTileDescription();
		if (Objects.isNull(tileDescription)) {
			return null;
		}
		return tileDescription.getOctantsMap().get(octantOrder);
	}

	public static boolean areOctantsNeighbors(OctantOrder octant1, OctantOrder octant2) {
		return Math.abs(octant1.getOrder() - octant2.getOrder()) == 1
				|| Math.abs(octant1.getOrder() % 8 - octant2.getOrder() % 8) == 1;
	}

}
