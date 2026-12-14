package com.konruvikt.carcassone;

import lombok.AllArgsConstructor;
import lombok.Getter;

import static com.konruvikt.carcassone.ObjectType.CITY;
import static com.konruvikt.carcassone.ObjectType.FIELD;

@Getter
@AllArgsConstructor
public enum OctantType {
	FIELD_1(FIELD),
	FIELD_2(FIELD),
	FIELD_3(FIELD),
	FIELD_4(FIELD),
	CITY_1(CITY),
	CITY_2(CITY);

	private final ObjectType objectType;


}
