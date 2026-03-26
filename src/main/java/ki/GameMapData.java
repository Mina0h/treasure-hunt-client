package ki;

import java.util.Map;
import java.util.Set;

import data.Coordinate;
import data.Terrain;
import data.Tile;

public interface GameMapData {
	int getWidth();
	int getHeight();
	Coordinate getMyFortPos();
	Coordinate getTreasurePos();
	Coordinate getEnemyFortPos();
	Set<Coordinate> getVisitedMyHalfMap();
	Set<Coordinate> getVisitedEnemyHalfMap();
	boolean isInMyHalf(Coordinate coord);
	boolean isVisitedMyHalf(Coordinate coord);
	boolean isVisitedEnemyHalf(Coordinate coord);
	boolean isVisited(Coordinate coord);
	Terrain getTerrainAt(Coordinate coord);
	Map<Coordinate, Tile> getFields();
	Set<Coordinate> getVisitedFields();
	void markVisited(Coordinate coord); 
	void setTreasurePos(Coordinate coord);
	void setEnemyFortPos(Coordinate coord);
	void resetMyVisitedHalf();
}
