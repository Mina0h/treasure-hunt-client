package netz.adaptor;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import data.Coordinate;
import data.Tile;
import gamedomain.MyGameState;
import ki.GameMap;

public class GameStateUpdater {
	public void updateGameState(MyGameState currentMyGameState, GameMap newMap) {
		markVisitedFields(currentMyGameState, newMap);

		setTreasureOrFortDiscovered(currentMyGameState, newMap);
	}

	private void markVisitedFields(MyGameState currentMyGameState, GameMap newMap) {
		GameMap oldMap = currentMyGameState.getGameMap();
		Set<Coordinate> visitedMy = new HashSet<>(oldMap.getVisitedMyHalfMap());
		Set<Coordinate> visitedEnemy = new HashSet<>(oldMap.getVisitedEnemyHalfMap());

		for (Coordinate c : visitedMy)
			newMap.markVisited(c);
		for (Coordinate c : visitedEnemy)
			newMap.markVisited(c);
	}

	private void setTreasureOrFortDiscovered(MyGameState currentMyGameState, GameMap newMap) {
		Coordinate treasurePos = currentMyGameState.getTreasurePos();

		if (treasurePos != null && !currentMyGameState.isTreasureCollected()) {
			Tile tile = newMap.getFields().get(treasurePos);
			tile.setTreasureDiscovered(true);
		}

		Coordinate enemyFortPos = currentMyGameState.getEnemyFortPos();
		if (enemyFortPos != null) {
			Tile tile = newMap.getFields().get(enemyFortPos);
			tile.setEnemyFortDiscovered(true);
		}
	}
	
	public void setTreasureState(boolean isTreasureCollected, MyGameState currentMyGameState, Coordinate playerPos) {
		if(isTreasureCollected && !currentMyGameState.isTreasureCollected()) {
	    	Map<Coordinate, Tile> fields = currentMyGameState.getGameMap().getFields();
	    	Tile treasureTile = fields.get(playerPos);
	    	treasureTile.setTreasureCollected(true);
	    }
	}
}
