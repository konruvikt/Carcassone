package com.konruvikt.carcassone;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class TileObject {
	private UUID id;
	private List<PlayerColor> owners;
	private ObjectType type;
	private boolean isCompleted;
}
