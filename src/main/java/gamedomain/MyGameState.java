package gamedomain;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import data.Coordinate;
import data.SearchMode;
import data.Terrain;
import data.Tile;
import ki.GameMap;

public class MyGameState {
	private int countTurn = 0;
	private boolean isMyTurn;
	private GameMap gameMap;
	private Coordinate playerPos;
	private Coordinate enemyPos;
	private boolean treasureCollected;
	private SearchMode searchMode;
	private Coordinate treasurePos;
	private Coordinate enemyFortPos;
	
	private static final Logger logger = LoggerFactory.getLogger(MyGameState.class);
	
	public MyGameState(GameMap gameMap, Coordinate playerPos, Coordinate enemyPos) {
		this.gameMap = gameMap;
		this.playerPos = playerPos;
		this.enemyPos = enemyPos;
		
		treasureCollected = false;
		searchMode = SearchMode.TREASURE;
	}
	
	public void nextTurn() {
		++countTurn;
		isMyTurn = !isMyTurn;
	}

	public void updateGameState(GameMap map, Coordinate playerPos, Coordinate enemyPos, boolean treasureCollected, SearchMode searchMode) {
		boolean treasurePrevCollected = this.treasureCollected;
		
		this.gameMap = map;
		this.playerPos = playerPos;
		this.enemyPos = enemyPos;
		this.treasureCollected = treasureCollected;
		this.searchMode = searchMode;
		
		Map<Coordinate, Tile> fields = gameMap.getFields();
		fields.get(playerPos).setPlayer(true);
		fields.get(enemyPos).setEnemy(true);
		
		if(!treasurePrevCollected && treasureCollected) {
			fields.get(playerPos).setTreasureCollected(true);
			logger.info("<<Treasure>> found! Switching to Fort-mode!");
			searchMode = SearchMode.FORT;
		}
		updateMountainSurroundings(fields);
	}
	
	private void updateMountainSurroundings(Map<Coordinate, Tile> fields){
		if(fields.get(playerPos).getTerrain() == Terrain.MOUNTAIN) {
			for(Coordinate neighbor: playerPos.getNeighbors(gameMap.getWidth(), gameMap.getHeight())) {
				Tile neighborTile = fields.get(neighbor);
				if(neighborTile != null) {
					if(neighborTile.hasTreasure()) {
						neighborTile.setTreasureDiscovered(true);
						setTreasurePos(neighbor);
					}
					if(neighborTile.hasEnemyFort()) {
						neighborTile.setEnemyFortDiscovered(true);
						setEnemyFortPos(neighbor);
					}
				}
			}
		}
	}
	
	public GameMap getGameMap() {
		return this.gameMap;
	}
	
	public Coordinate getPlayerPos() {
		return this.playerPos;
	}
	
	public Coordinate getEnemyPos() {
		return this.enemyPos;
	}
	
	public boolean isTreasureCollected() {
		return this.treasureCollected;
	}
	
	public SearchMode getSearchMode() {
		return this.searchMode;
	}
	
	public int getTurn() {
		return countTurn;
	}
	
	public void setEnemyFortPos(Coordinate pos) {
		this.enemyFortPos = pos;
	}
	
	public void setTreasurePos(Coordinate pos) {
		this.treasurePos = pos;
	}
	
	public Coordinate getTreasurePos() {
		return this.treasurePos;
	}
	
	public Coordinate getEnemyFortPos() {
		return this.enemyFortPos;
	}
}
