package ki;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import data.Coordinate;
import data.Direction;
import data.SearchMode;
import data.Terrain;
import data.Tile;
import gamedomain.MyGameState;

public class StrategyController_Tests {
	private StrategyController controller;
	private MyGameState mockedState;

	@BeforeEach
	void setUp() {
		controller = new StrategyController();
		mockedState = Mockito.mock(MyGameState.class);
	}

	@Test
	void decideNextMove_PlayerEqualsTarget_ThrowsException() {
		int width = 1, height = 1;
		Map<Coordinate, Tile> fields = new HashMap<>();
		Coordinate coord = new Coordinate(0, 0);
		Tile tile = new Tile(Terrain.GRASS);
		tile.setMyFort(true);
		tile.setTreasure(true);
		fields.put(coord, tile);

		GameMap gameMap = new GameMap(fields, width, height);

		Mockito.when(mockedState.getPlayerPos()).thenReturn(coord);
		Mockito.when(mockedState.getSearchMode()).thenReturn(SearchMode.TREASURE);
		Mockito.when(mockedState.getGameMap()).thenReturn(gameMap);

		Assertions.assertThrows(IllegalStateException.class, () -> controller.decideNextMove(mockedState),
				"Throw IllegalStateException - player position equals to target(no path exists)");
	}

	@Test
	void decideNextMove_PlayerOnMountain_TreasureOnRight_ShouldReturRight() {
		int width = 3, height = 3;
		Coordinate playerPos = new Coordinate(1,1);
		Coordinate treasurePos = new Coordinate(2,1);
		Coordinate myFortPos = new Coordinate(2,2);
		Map<Coordinate, Tile> fields = new HashMap<>();
		
		for(int x=0; x<width; x++) {
			for(int y=0; y<height; y++) {
				Tile tile;
				if(x==1 && y==1) {
					tile = new Tile(Terrain.MOUNTAIN);
				}else {
					tile = new Tile(Terrain.GRASS);
				}
				fields.put(new Coordinate(x, y), tile);
			}
		}
		fields.get(treasurePos).setTreasure(true);
		fields.get(myFortPos).setMyFort(true);		
		GameMap map = new GameMap(fields, width, height);
		
		Mockito.when(mockedState.getPlayerPos()).thenReturn(playerPos);
		Mockito.when(mockedState.getSearchMode()).thenReturn(SearchMode.TREASURE);
		Mockito.when(mockedState.getGameMap()).thenReturn(map);
		Mockito.when(mockedState.getTreasurePos()).thenReturn(treasurePos);

		Optional<Direction> opt = controller.decideNextMove(mockedState);
		Direction dir = opt.get();
		Assertions.assertEquals(playerPos.getDirectionTo(treasurePos), dir, "Return Right : player(1,1) -> treasure(2,1)");
	}
	
	@Test
	void decideNextMove_PlayerOnMountain_EnemyFortOnLeft_ShouldReturnLeft() {
		int width = 3, height = 3;
		Coordinate playerPos = new Coordinate(1,1);
		Coordinate enemyFortPos = new Coordinate(0,1);
		Coordinate myFortPos = new Coordinate(2,2);
		Map<Coordinate, Tile> fields = new HashMap<>();
		
		for(int x=0; x<width; x++) {
			for(int y=0; y<height; y++) {
				Tile tile;
				if(x==1 && y==1) {
					tile = new Tile(Terrain.MOUNTAIN);
				}else {
					tile = new Tile(Terrain.GRASS);
				}
				fields.put(new Coordinate(x, y), tile);
			}
		}
		fields.get(enemyFortPos).setEnemyhFort(true);
		fields.get(myFortPos).setMyFort(true);		
		GameMap map = new GameMap(fields, width, height);
		
		Mockito.when(mockedState.getPlayerPos()).thenReturn(playerPos);
		Mockito.when(mockedState.getSearchMode()).thenReturn(SearchMode.FORT);
		Mockito.when(mockedState.getGameMap()).thenReturn(map);
		Mockito.when(mockedState.getEnemyFortPos()).thenReturn(enemyFortPos);

		Optional<Direction> opt = controller.decideNextMove(mockedState);
		Direction dir = opt.get();
		Assertions.assertEquals(playerPos.getDirectionTo(enemyFortPos), dir, "Return Left : player(1,1) -> EnemyFort(0,1)");
	}
	
	@Test
    void searchArroundMountain_updatesTreasurePos_whenTreasureDiscovered() throws Exception {
		int width = 3, height = 3;
		Coordinate playerPos = new Coordinate(1,1);
		Coordinate treasurePos = new Coordinate(0,1);
		Coordinate myFortPos = new Coordinate(2,2);
		Map<Coordinate, Tile> fields = new HashMap<>();
		
		for(int x=0; x<width; x++) {
			for(int y=0; y<height; y++) {
				Tile tile;
				if(x==1 && y==1) {
					tile = new Tile(Terrain.MOUNTAIN);
				}else {
					tile = new Tile(Terrain.GRASS);
				}
				fields.put(new Coordinate(x, y), tile);
			}
		}
		fields.get(treasurePos).setTreasure(true);
		fields.get(myFortPos).setMyFort(true);		
		GameMapData map = new GameMap(fields, width, height);
		
		StrategyController controller = new StrategyController();

		Method m = StrategyController.class.getDeclaredMethod(
	            "searchArroundMountain",
	            Coordinate.class, GameMapData.class, SearchMode.class);
	    m.setAccessible(true);
	    
	    m.invoke(controller, playerPos, map, SearchMode.TREASURE);
	    
	    Field treasureField = StrategyController.class.getDeclaredField("treasurePos");
	    treasureField.setAccessible(true);
	    Object actual = treasureField.get(controller);

	    Assertions.assertEquals(treasurePos, actual);
	}
    
}
