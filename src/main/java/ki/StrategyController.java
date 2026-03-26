package ki;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import data.Coordinate;
import data.Direction;
import data.SearchMode;
import data.Terrain;
import data.Tile;
import gamedomain.MyGameState;

public class StrategyController {
	private final TargetSelector selector;
	private final PathFinder pathFinder;

	private SearchMode currentMode = null;
	private SearchMode prevMode = null;
	private List<Coordinate> pathToTarget = null;
	private Coordinate lastFailedTarget = null;

	private Coordinate enemyFortPos = null;
	private Coordinate treasurePos = null;
	private Coordinate playerPos = null;
	private GameMapData mapData;

	private static Logger logger = LoggerFactory.getLogger(StrategyController.class);

	public StrategyController() {
		this.selector = new TargetSelector();
		this.pathFinder = new PathFinder();
	}

	public Optional<Direction> decideNextMove(MyGameState gameState) {
		extractState(gameState);
		ensurePathExists(gameState, playerPos);
		removePlayerPosFromPath(gameState, playerPos);

		Coordinate nextPos = pathToTarget.get(0);

		boolean isPursuingTreasure = currentMode == SearchMode.TREASURE && treasurePos != null;
		boolean isPursuingFort = currentMode == SearchMode.FORT && enemyFortPos != null;

		if (!isPursuingTreasure && !isPursuingFort && mapData.getVisitedFields().contains(nextPos)) {
			pathToTarget = null;
			ensurePathExists(gameState, playerPos);
			nextPos = pathToTarget.get(0);
		}

		if (needToWaitForServerSync(playerPos, nextPos, gameState))
			return Optional.empty();

		Direction move = playerPos.getDirectionTo(nextPos);
		logger.debug("Deciding move {} → {}", playerPos, nextPos);
		return Optional.of(move);
	}

	private void extractState(MyGameState gameState) {
		this.playerPos = gameState.getPlayerPos();
		this.currentMode = gameState.getSearchMode();
		this.mapData = gameState.getGameMap();
		changeSearchMode(currentMode, mapData);
	}

	private boolean needToWaitForServerSync(Coordinate playerPos, Coordinate nextPos, MyGameState gameState) {
		if (!playerPos.getStraightNeighbors(gameState.getGameMap().getWidth(), gameState.getGameMap().getHeight())
				.contains(nextPos)) {
			logger.debug("Waiting for server sync!");
			return true;
		}
		return false;
	}

	private void removePlayerPosFromPath(MyGameState gameState, Coordinate playerPos) {
		while (!pathToTarget.isEmpty() && pathToTarget.get(0).equals(playerPos)) {
			pathToTarget.remove(0);
		}
		ensurePathExists(gameState, playerPos);
	}

	private void ensurePathExists(MyGameState gameState, Coordinate playerPos) {
		if (pathToTarget == null || pathToTarget.isEmpty()) {
			setPath(gameState);
			if (pathToTarget == null || pathToTarget.isEmpty())
				throw new IllegalStateException("No path to follow");
		}
	}

	private void changeSearchMode(SearchMode mode, GameMapData mapData) {
		if (prevMode != mode) {
			logger.info("🔔 SerchMode changed! : {} -> {}", prevMode, mode);
			pathToTarget = null;
			if (prevMode == SearchMode.TREASURE)
				mapData.resetMyVisitedHalf();
			mapData.resetMyVisitedHalf();
			prevMode = mode;
		}
	}

	private void setPath(MyGameState gameState) {
		Coordinate playerPos = gameState.getPlayerPos();
		SearchMode mode = gameState.getSearchMode();
		GameMapData mapData = gameState.getGameMap();

		mapData.markVisited(playerPos);

		if (handleMountainDiscovery(playerPos, mapData, mode))
			return;
		if (handleDiscoveredTargets(mode))
			return;
		selectTargetAndSetPath(playerPos, mapData, mode);
	}

	private void selectTargetAndSetPath(Coordinate playerPos, GameMapData mapData, SearchMode mode) {
		Coordinate target = selector.selectNextTarget(mapData, playerPos, mode, lastFailedTarget);
		setPathToTarget(target, playerPos, mapData, mode);
	}

	private boolean handleMountainDiscovery(Coordinate playerPos, GameMapData mapData, SearchMode mode) {
		if (mapData.getTerrainAt(playerPos) != Terrain.MOUNTAIN) {
			return false;
		}
		searchArroundMountain(playerPos, mapData, mode);
		return handleDiscoveredTargets(mode);
	}

	private boolean handleDiscoveredTargets(SearchMode mode) {
		if (mode == SearchMode.TREASURE && treasurePos != null) {
			logger.info("🔔 Treasure discovered around the mountain!");
			pathToTarget = pathFinder.calculateShortestPath(playerPos, treasurePos, mapData, mode);
			return true;
		}
		if (mode == SearchMode.FORT && enemyFortPos != null) {
			logger.info("🔔 Fort discovered around the mountain!");
			pathToTarget = pathFinder.calculateShortestPath(playerPos, enemyFortPos, mapData, mode);
			return true;
		}
		return false;
	}

	private void setPathToTarget(Coordinate target, Coordinate playerPos, GameMapData mapData, SearchMode mode) {
		if (target.equals(playerPos)) {
			logger.warn("Target is the same as current position. Skipping path.");
			pathToTarget = null;
			return;
		}

		pathToTarget = pathFinder.calculateShortestPath(playerPos, target, mapData, mode);

		if (pathToTarget.isEmpty()) {
			logger.warn("Calculated path is empty. Skipping move.");
			pathToTarget = null;
			return;
		}

		logger.debug("Calculated path: {}", pathToTarget);
	}

	private void searchArroundMountain(Coordinate playerPos, GameMapData mapData, SearchMode mode) {
		for (Coordinate neighbor : playerPos.getNeighbors(mapData.getWidth(), mapData.getHeight())) {
			Tile neighborTile = mapData.getFields().get(neighbor);
			if (neighborTile.getTerrain() == Terrain.MOUNTAIN) {
				mapData.markVisited(neighbor);
				continue;
			}
			if (neighborTile != null) {
				if (neighborTile.hasTreasure()) {
					neighborTile.setTreasureDiscovered(true);
					treasurePos = neighbor;
				} else if (neighborTile.hasEnemyFort()) {
					neighborTile.setEnemyFortDiscovered(true);
					enemyFortPos = neighbor;
				} else {
					mapData.markVisited(neighbor); 
				}
			}
		}
	}
}
