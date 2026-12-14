package com.konruvikt.carcassone;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Octant {
	private FieldCell cell;
	private OctantOrder order;
	private ObjectType type;
}
