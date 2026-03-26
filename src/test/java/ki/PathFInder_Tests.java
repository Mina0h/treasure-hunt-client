package ki;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import data.Coordinate;
import data.SearchMode;
import data.Terrain;
import data.Tile;

public class PathFInder_Tests {
	private final PathFinder pathFinder = new PathFinder();
	
	@Test
	void returnEmptyList_ifTargetIsWater() {
		Map<Coordinate, Tile> fields = new HashMap<>();
		int width = 2, height = 2;
		for(int x=0; x<width; x++) {
			for(int y=0; y<height; y++) {
				Tile tile;
				if(x==1 && y==1) {
					tile = new Tile(Terrain.WATER);
				}else {
					tile = new Tile(Terrain.GRASS);
				}
				fields.put(new Coordinate(x, y), tile);
			}
		}
		
		GameMapData stubMapData = new GameMapData() {
            @Override public int getWidth() { return width; }
            @Override public int getHeight() { return height; }
            @Override public Coordinate getTreasurePos() { return null; }
            @Override public Coordinate getEnemyFortPos() { return null; }
            @Override public boolean isInMyHalf(Coordinate coord) { return true; }
            @Override public boolean isVisitedMyHalf(Coordinate coord) { return false; }
            @Override public boolean isVisitedEnemyHalf(Coordinate coord) { return false; }
            @Override public boolean isVisited(Coordinate coord) { return false; }
            @Override public Terrain getTerrainAt(Coordinate coord) { return fields.get(coord).getTerrain();}
            @Override public Map<Coordinate, Tile> getFields() { return fields; }
            @Override public java.util.Set<Coordinate> getVisitedFields() { return java.util.Collections.emptySet(); }
            @Override public void markVisited(Coordinate coord) { }
            @Override public void setTreasurePos(Coordinate coord) { }
            @Override public void setEnemyFortPos(Coordinate coord) { }
			@Override public Coordinate getMyFortPos() { return null; }
			@Override public Set<Coordinate> getVisitedMyHalfMap() { return null; }
			@Override public Set<Coordinate> getVisitedEnemyHalfMap() { return null; }
			@Override public void resetMyVisitedHalf() {}
		};
        
        Coordinate from = new Coordinate(0, 0);
        Coordinate to = new Coordinate(1, 1);
        List<Coordinate> path = pathFinder.calculateShortestPath(from, to, stubMapData, SearchMode.TREASURE);
        
        Assertions.assertTrue(path.isEmpty(), "Should return empty list when target is Water");
	}
	
	@Test
    void calculateShortestPath_returnsEmptyPath_whenCurrentEqualsTarget() {
        int width = 1, height = 1;
        Map<Coordinate, Tile> fields = new HashMap<>();
        fields.put(new Coordinate(0, 0), new Tile(Terrain.GRASS));
        GameMap map = new GameMap(fields, width, height);

        Coordinate from = new Coordinate(0, 0);
        Coordinate to = new Coordinate(0, 0);

        List<Coordinate> path = pathFinder.calculateShortestPath(from, to, map, SearchMode.TREASURE);
      
        Assertions.assertTrue(path.isEmpty(), "Should return empty list when current position equals target");
    }
}
