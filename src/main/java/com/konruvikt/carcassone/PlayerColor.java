package com.konruvikt.carcassone;

import lombok.Getter;

import java.awt.*;

@Getter
public enum PlayerColor {
	BLACK(Color.BLACK, "meeples/BLACK.JPG"),
	BLUE(Color.BLUE, "meeples/BLUE.JPG"),
	GREEN(Color.GREEN, "meeples/GREEN.JPG"),
	RED(Color.RED, "meeples/RED.JPG"),
	YELLOW(Color.YELLOW, "meeples/YELLOW.JPG");

	private final Color color;
	private final String path;

	PlayerColor(Color color, String path) {
		this.color = color;
		this.path = path;
	}
}
