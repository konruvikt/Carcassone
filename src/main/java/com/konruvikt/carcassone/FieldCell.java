package com.konruvikt.carcassone;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class FieldCell {

	private ActualTileDescription actualTileDescription;
	private FieldCellCondition condition;
}
