package mapgen;

import java.util.Collections;
import java.util.Map;

import data.Coordinate;
import data.Tile;

public class HalfMap {
	private Map<Coordinate, Tile> fields;
	private Coordinate castlePos;
	private int height = 5;
	private int width = 10;
	
	public HalfMap(Map<Coordinate, Tile> fields) {
		this.fields = fields;
		//this.castlePos = castlePos;
	}
	
	public Map<Coordinate,Tile> getFields() {
		return Collections.unmodifiableMap(fields);
	}
	
	public Coordinate getCastlePos() {
		return castlePos;
	}

	public int getWidth() {
		return width;
	}
	
	public int getHeight() {
		return height;
	}
}
