package com.konruvikt.carcassone;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@ToString
public class ActualTileDescription {
	private String path;
	private Integer clockwiseTurns;
	private Map<OctantOrder, TileObject> octantsMap;
	private Map<Direction, TileObject> roadMap;
	private Border northBorder;
	private Border eastBorder;
	private Border southBorder;
	private Border westBorder;
	private TileObject cloister;
	private Boolean cityWithShield;
	private UUID meepledObjectId;
	private PlayerColor meeple;
	private Anchors meepleAnchors;


}
