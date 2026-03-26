package netz.adaptor;


import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import data.Coordinate;
import data.Terrain;
import data.Tile;
import gamedomain.MyGameState;
import ki.GameMap;

public class GameStateUpdater_Tests {
	private GameStateUpdater stateUpdater;

	@BeforeEach
	void setUp() {
		stateUpdater = new GameStateUpdater();
	}

	@Test
	void setTreasureDiscovered_whenTreasureFound_arountMountain() {
		Map<Coordinate, Tile> fields = new HashMap<>();
		Coordinate treasurePos = new Coordinate(2, 2);

		int width = 3;
		int height = 3;
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				Tile tile;
				if (x == 1 && y == 1) {
					tile = new Tile(Terrain.MOUNTAIN);
				} else {
					tile = new Tile(Terrain.GRASS);
				}
				fields.put(new Coordinate(x, y), tile);
			}
		}
		GameMap map = new GameMap(fields, width, height);

		Map<Coordinate, Tile> updatedFields = new HashMap<>();
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++) {
				Tile tile;
				if (x == 1 && y == 1) {
					tile = new Tile(Terrain.MOUNTAIN);
				} else {
					tile = new Tile(Terrain.GRASS);
				}
				updatedFields.put(new Coordinate(x, y), tile);
			}
		}
		GameMap updatedMap = new GameMap(fields, width, height);

		Tile treasureTile = updatedMap.getFields().get(treasurePos);
		Assertions.assertFalse(treasureTile.isTreasureDiscovered());

		MyGameState mockedGameState = Mockito.mock(MyGameState.class);
		Mockito.when(mockedGameState.getGameMap()).thenReturn(map);
		Mockito.when(mockedGameState.getTreasurePos()).thenReturn(treasurePos);
		Mockito.when(mockedGameState.isTreasureCollected()).thenReturn(false);
		stateUpdater.updateGameState(mockedGameState, updatedMap);

		Assertions.assertTrue(updatedMap.getFields().get(treasurePos).isTreasureDiscovered());
	}
	
	@Test
	void setTreasureCollected_whenTreasureStateChanged() {
		Coordinate playerPos = new Coordinate(0, 0);
		Map<Coordinate, Tile> fields = new HashMap<>();
		fields.put(new Coordinate(0,0), new Tile(Terrain.GRASS));
		GameMap map = new GameMap(fields, 1, 1);
		
		MyGameState mockedState = Mockito.mock(MyGameState.class);
        Mockito.when(mockedState.getGameMap()).thenReturn(map);
        Mockito.when(mockedState.isTreasureCollected()).thenReturn(false);
		
        stateUpdater.setTreasureState(true , mockedState, playerPos);
        Assertions.assertTrue(map.getFields().get(playerPos).isTreasureCollected());	}
}
