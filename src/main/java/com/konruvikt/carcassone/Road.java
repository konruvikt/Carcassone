package com.konruvikt.carcassone;

import lombok.AllArgsConstructor;
import lombok.Getter;

import static com.konruvikt.carcassone.ObjectType.ROAD;

@Getter
@AllArgsConstructor
public enum Road {
	ROAD_1(ROAD),
	ROAD_2(ROAD),
	ROAD_3(ROAD),
	ROAD_4(ROAD);

	private final ObjectType type;
}
