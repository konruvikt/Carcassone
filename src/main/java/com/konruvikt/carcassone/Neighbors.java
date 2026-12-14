package com.konruvikt.carcassone;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Neighbors {
	private FieldCell upCell;
	private FieldCell rightCell;
	private FieldCell downCell;
	private FieldCell leftCell;

}
