package ki;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import data.Coordinate;
import data.Terrain;
import data.Tile;

public class GameMap implements GameMapData{
    private Map<Coordinate, Tile> fields;
	private int width;
	private int height;
	private boolean isWideMap;
	
	private Coordinate treasurePos;
	private Coordinate myFortPos; 
	private Coordinate enemyFortPos;
	
	private Set<Coordinate> visitedMyHalfMap;
	private Set<Coordinate> visitedEnemyHalfMap;
	
	public GameMap(Map<Coordinate,Tile> fields, int width, int height) {
		this.fields = fields;
		this.width = width;
		this.height = height;
				
		this.treasurePos = fields.entrySet().stream().filter(p -> p.getValue().hasTreasure()).map(Map.Entry::getKey).findFirst().orElse(null);
		this.myFortPos = fields.entrySet().stream().filter(p -> p.getValue().hasMyFort()).map(Map.Entry::getKey).findFirst().orElse(null);
		this.enemyFortPos = fields.entrySet().stream().filter(p -> p.getValue().hasEnemy()).map(Map.Entry::getKey).findFirst().orElse(null);	
		
		visitedMyHalfMap = new HashSet<>();
		visitedEnemyHalfMap = new HashSet<>();
		
		if(width == 20) {
			isWideMap = true;
		} else {
			isWideMap = false;
		}
	}
	
	@Override
	public int getWidth() {
		return width;
	}
	
	@Override
	public int getHeight() {
		return height;
	}
	
	@Override
	public Map<Coordinate, Tile> getFields(){
		return Collections.unmodifiableMap(fields);
	}
	
	@Override
	public Coordinate getTreasurePos() {
		return treasurePos;
	}
	
	@Override
	public Coordinate getMyFortPos() {
		return myFortPos;
	}
	
	@Override
	public Coordinate getEnemyFortPos() {
		return enemyFortPos;
	}
	
	@Override
	public Set<Coordinate> getVisitedMyHalfMap(){
		return Collections.unmodifiableSet(visitedMyHalfMap);
	}
	
	@Override
	public Set<Coordinate> getVisitedEnemyHalfMap(){
		return Collections.unmodifiableSet(visitedEnemyHalfMap);
	}
	
	@Override
	public boolean isInMyHalf(Coordinate coords) {
		if(isWideMap) {
			if(myFortPos.getX() <= 9) { // My HalfMap is on the left side of the GameMap
				return coords.getX() <= 9;
			}
			return coords.getX() > 9 ? true : false;
		} else {
			if(myFortPos.getY()<=4) { // My HalfMap is on the down side of the GameMap
				return coords.getY() <= 4 ? true : false;
			}
			return coords.getY() > 4 ? true : false;
		}
	}
	
	@Override
	public boolean isVisited(Coordinate coord) {
		return isVisitedMyHalf(coord) || isVisitedEnemyHalf(coord);
	}
	
	@Override
	public boolean isVisitedMyHalf(Coordinate coord) {
		return visitedMyHalfMap.contains(coord);
	}

	@Override
	public boolean isVisitedEnemyHalf(Coordinate coord) {
		// TODO Auto-generated method stub
		return visitedEnemyHalfMap.contains(coord);
	}

	@Override
	public Terrain getTerrainAt(Coordinate coord) {
		if(coord.getX() < 0 || coord.getX() >= width || coord.getY() < 0 || coord.getY() >= height) {
			return Terrain.WATER;
		}
		return fields.get(coord).getTerrain();
	}
	
	@Override
	public void markVisited(Coordinate coord) {
		if (isInMyHalf(coord)) {
			visitedMyHalfMap.add(coord);
		} else {
			visitedEnemyHalfMap.add(coord);
		}
	}

	@Override
	public Set<Coordinate> getVisitedFields() {
		Set<Coordinate> visitedFields = new HashSet<>();
		
		visitedFields.addAll(visitedEnemyHalfMap);
		visitedFields.addAll(visitedMyHalfMap);
		
		return Collections.unmodifiableSet(visitedFields);
	}

	@Override
	public void setTreasurePos(Coordinate coord) {
		this.treasurePos = coord;
		
	}

	@Override
	public void setEnemyFortPos(Coordinate coord) {
		this.enemyFortPos = coord;
		
	}

	public void resetMyVisitedHalf() {
		visitedMyHalfMap.removeAll(visitedEnemyHalfMap);
	}
}
