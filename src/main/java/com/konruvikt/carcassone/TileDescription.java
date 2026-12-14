package com.konruvikt.carcassone;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

import static com.konruvikt.carcassone.Border.BORDER_CITY;
import static com.konruvikt.carcassone.Border.BORDER_FIELD;
import static com.konruvikt.carcassone.Border.BORDER_ROAD;
import static com.konruvikt.carcassone.OctantType.CITY_1;
import static com.konruvikt.carcassone.OctantType.CITY_2;
import static com.konruvikt.carcassone.OctantType.FIELD_1;
import static com.konruvikt.carcassone.OctantType.FIELD_2;
import static com.konruvikt.carcassone.OctantType.FIELD_3;
import static com.konruvikt.carcassone.OctantType.FIELD_4;
import static com.konruvikt.carcassone.Road.ROAD_1;
import static com.konruvikt.carcassone.Road.ROAD_2;
import static com.konruvikt.carcassone.Road.ROAD_3;
import static com.konruvikt.carcassone.Road.ROAD_4;

@Getter
@RequiredArgsConstructor
public enum TileDescription {
    NUMBER_1("tiles/1.JPG", CITY_1, FIELD_1, FIELD_2, FIELD_2, FIELD_2, FIELD_2, FIELD_1, CITY_1, null, ROAD_1, null, ROAD_1, BORDER_CITY, BORDER_ROAD, BORDER_FIELD, BORDER_ROAD, false, false, 3),
    NUMBER_2("tiles/2.JPG", CITY_1, FIELD_1, FIELD_1, FIELD_1, FIELD_2, FIELD_2, FIELD_1, CITY_1, null, null, ROAD_1, ROAD_1, BORDER_CITY, BORDER_FIELD, BORDER_ROAD, BORDER_ROAD, false, false, 3),
    NUMBER_3("tiles/3.JPG", CITY_1, FIELD_1, FIELD_2, FIELD_2, FIELD_1, FIELD_1, FIELD_1, CITY_1, null, ROAD_1, ROAD_1, null, BORDER_CITY, BORDER_ROAD, BORDER_ROAD, BORDER_FIELD, false, false, 3),
    NUMBER_4("tiles/4.JPG", CITY_1, FIELD_1, FIELD_2, FIELD_2, FIELD_3, FIELD_3, FIELD_1, CITY_1, null, ROAD_1, ROAD_2, ROAD_3, BORDER_CITY, BORDER_ROAD, BORDER_ROAD, BORDER_ROAD, false, false, 3),
    NUMBER_5("tiles/5.JPG", CITY_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, CITY_1, CITY_1, CITY_1, null, null, null, null, BORDER_CITY, BORDER_FIELD, BORDER_FIELD, BORDER_CITY, false, false, 3),
    NUMBER_6("tiles/6.JPG", CITY_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, CITY_1, CITY_1, CITY_1, null, null, null, null, BORDER_CITY, BORDER_FIELD, BORDER_FIELD, BORDER_CITY, false, true, 2),
    NUMBER_7("tiles/7.JPG", CITY_1, FIELD_1, FIELD_2, FIELD_2, FIELD_1, CITY_1, CITY_1, CITY_1, null, ROAD_1, ROAD_1, null, BORDER_CITY, BORDER_ROAD, BORDER_ROAD, BORDER_CITY, false, false, 3),
    NUMBER_8("tiles/8.JPG", CITY_1, FIELD_1, FIELD_2, FIELD_2, FIELD_1, CITY_1, CITY_1, CITY_1, null, ROAD_1, ROAD_1, null, BORDER_CITY, BORDER_ROAD, BORDER_ROAD, BORDER_CITY, false, true, 2),
    NUMBER_9("tiles/9.JPG", CITY_1, CITY_1, CITY_1, FIELD_1, FIELD_1, CITY_1, CITY_1, CITY_1, null, null, null, null, BORDER_CITY, BORDER_CITY, BORDER_FIELD, BORDER_CITY, false, false, 3),
    NUMBER_10("tiles/10.JPG", CITY_1, CITY_1, CITY_1, FIELD_1, FIELD_1, CITY_1, CITY_1, CITY_1, null, null, null, null, BORDER_CITY, BORDER_CITY, BORDER_FIELD, BORDER_CITY, false, true, 1),
    NUMBER_11("tiles/11.JPG", CITY_1, CITY_1, CITY_1, FIELD_1, FIELD_2, CITY_1, CITY_1, CITY_1, null, null, ROAD_1, null, BORDER_CITY, BORDER_CITY, BORDER_ROAD, BORDER_CITY, false, false, 1),
    NUMBER_12("tiles/12.JPG", CITY_1, CITY_1, CITY_1, FIELD_1, FIELD_2, CITY_1, CITY_1, CITY_1, null, null, ROAD_1, null, BORDER_CITY, BORDER_CITY, BORDER_ROAD, BORDER_CITY, false, true, 2),
    NUMBER_13("tiles/13.JPG", CITY_1, CITY_1, CITY_1, CITY_1, CITY_1, CITY_1, CITY_1, CITY_1, null, null, null, null, BORDER_CITY, BORDER_CITY, BORDER_CITY, BORDER_CITY, false, true, 1),
    NUMBER_14("tiles/14.JPG", FIELD_1, CITY_1, CITY_1, FIELD_1, FIELD_1, CITY_2, CITY_2, FIELD_1, null, null, null, null, BORDER_FIELD, BORDER_CITY, BORDER_FIELD, BORDER_CITY, false, false, 3),
    NUMBER_15("tiles/15.JPG", CITY_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, CITY_2, CITY_2, CITY_1, null, null, null, null, BORDER_CITY, BORDER_FIELD, BORDER_FIELD, BORDER_CITY, false, false, 2),
    NUMBER_16("tiles/16.JPG", CITY_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, CITY_1, null, null, null, null, BORDER_CITY, BORDER_FIELD, BORDER_FIELD, BORDER_FIELD, false, false, 5),
    NUMBER_17("tiles/17.JPG", FIELD_1, CITY_1, CITY_1, FIELD_2, FIELD_2, CITY_1, CITY_1, FIELD_1, null, null, null, null, BORDER_FIELD, BORDER_CITY, BORDER_FIELD, BORDER_CITY, false, false, 1),
    NUMBER_18("tiles/18.JPG", FIELD_1, CITY_1, CITY_1, FIELD_2, FIELD_2, CITY_1, CITY_1, FIELD_1, null, null, null, null, BORDER_FIELD, BORDER_CITY, BORDER_FIELD, BORDER_CITY, false, true, 2),
    NUMBER_19("tiles/19.JPG", FIELD_1, FIELD_1, FIELD_2, FIELD_2, FIELD_2, FIELD_2, FIELD_1, FIELD_1, null, ROAD_1, null, ROAD_1, BORDER_FIELD, BORDER_ROAD, BORDER_FIELD, BORDER_ROAD, false, false, 8),
    NUMBER_20("tiles/20.JPG", FIELD_2, FIELD_2, FIELD_2, FIELD_2, FIELD_2, FIELD_2, FIELD_1, FIELD_1, ROAD_1, null, null, ROAD_1, BORDER_ROAD, BORDER_FIELD, BORDER_FIELD, BORDER_ROAD, false, false, 9),
    NUMBER_21("tiles/21.JPG", FIELD_1, FIELD_1, FIELD_2, FIELD_2, FIELD_3, FIELD_3, FIELD_1, FIELD_1, null, ROAD_1, ROAD_2, ROAD_3, BORDER_FIELD, BORDER_ROAD, BORDER_ROAD, BORDER_ROAD, false, false, 4),
    NUMBER_22("tiles/22.JPG", FIELD_1, FIELD_1, FIELD_2, FIELD_2, FIELD_3, FIELD_3, FIELD_4, FIELD_4, ROAD_4, ROAD_1, ROAD_2, ROAD_3, BORDER_ROAD, BORDER_ROAD, BORDER_ROAD, BORDER_ROAD, false, false, 1),
    NUMBER_23("tiles/23.JPG", FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, null, null, null, null, BORDER_FIELD, BORDER_FIELD, BORDER_FIELD, BORDER_FIELD, true, false, 4),
    NUMBER_24("tiles/24.JPG", FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, FIELD_1, null, null, ROAD_1, null, BORDER_FIELD, BORDER_FIELD, BORDER_ROAD, BORDER_FIELD, true, false, 2);

    public final String path;
    public final OctantType octantType1;
    public final OctantType octantType2;
    public final OctantType octantType3;
    public final OctantType octantType4;
    public final OctantType octantType5;
    public final OctantType octantType6;
    public final OctantType octantType7;
    public final OctantType octantType8;
    public final Road northRoad;
    public final Road eastRoad;
    public final Road southRoad;
    public final Road westRoad;
    public final Border northBorder;
    public final Border eastBorder;
    public final Border southBorder;
    public final Border westBorder;
    public final Boolean withCloister;
    public final Boolean cityWithShield;
    public final Integer quantity;

    public static List<Border> getTileBorders(TileDescription description) {
        return List.of(description.getNorthBorder(), description.getEastBorder(), description.getSouthBorder(), description.getWestBorder());
    }

}
