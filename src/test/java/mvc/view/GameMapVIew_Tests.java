package mvc.view;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import data.Terrain;
import data.Tile;

public class GameMapVIew_Tests {
	private GameMapView mapView;
	
	@BeforeEach
	void setUp() {
		mapView = new GameMapView();
	}
	
	@Test
	void check_waterTileEmoji_updated() {
		Tile tile = new Tile(Terrain.WATER);
		Assertions.assertEquals(mapView.emojiForTile(tile), "🔵");
	}
	
	@Test
	void check_playerEmoji_whenTreasureCollected() {
		Tile tile = new Tile(Terrain.GRASS);
		tile.setTreasureCollected(true);
		tile.setPlayer(true);
		
		Assertions.assertEquals(mapView.emojiForTile(tile), "😎");
	}
}
