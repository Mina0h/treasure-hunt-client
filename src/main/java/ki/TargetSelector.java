package ki;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import data.Coordinate;
import data.SearchMode;
import data.Terrain;

public class TargetSelector {

	private static Logger logger = LoggerFactory.getLogger(TargetSelector.class);

	public Coordinate selectNextTarget(GameMapData mapData, Coordinate playerPos, SearchMode searchMode,
			Coordinate failedTarget) {
		List<Coordinate> unvisited = setUnvisitedCoordList(mapData, playerPos, searchMode, failedTarget);
		if (unvisited.isEmpty()) {
			logger.error("No candidate available");
			throw new IllegalStateException("No candidate available");
		}

		Optional<Coordinate> richMountains = findRichMountain(unvisited, mapData, playerPos, searchMode);

		if (richMountains.isPresent()) return richMountains.get();

		Optional<Coordinate> grass = findCloserGrass(mapData, playerPos, searchMode, failedTarget, unvisited.get(0));
        if (grass.isPresent()) {
            logger.info("🔹 Closer grass target chosen: {}", grass.get());
            return grass.get();
        }		
        logger.info("🔹 Selected target Position: {}", unvisited.get(0));
        return unvisited.get(0);
	}

	private Optional<Coordinate> findCloserGrass(GameMapData mapData, Coordinate playerPos, SearchMode mode,
			Coordinate failedTarget, Coordinate fallback) {
		List<Coordinate> grasses = mapData.getFields().keySet().stream()
				.filter(c -> mapData.getTerrainAt(c) == Terrain.GRASS)
				.filter(c -> (mode == SearchMode.TREASURE ? mapData.isInMyHalf(c) && !mapData.isVisitedMyHalf(c)
						: !mapData.isInMyHalf(c) && !mapData.isVisitedEnemyHalf(c)))
				.filter(c -> failedTarget == null || !c.equals(failedTarget))
				.sorted(Comparator.comparingInt(c -> c.distanceTo(playerPos))).collect(Collectors.toList());

		if (grasses.isEmpty())
			return Optional.empty();
		int bestGrassDist = grasses.get(0).distanceTo(playerPos);
		int fallbackDist = fallback.distanceTo(playerPos);

		return bestGrassDist < fallbackDist ? Optional.of(grasses.get(0)) : Optional.empty();
	}

	private Optional<Coordinate> findRichMountain(List<Coordinate> unvisited, GameMapData mapData, Coordinate playerPos,
			SearchMode mode) {
		return unvisited.stream().filter(c -> mapData.getTerrainAt(c) == Terrain.MOUNTAIN)
				.filter(c -> countAdjacentGrass(c, mapData, mode) >= 3)
				.min(Comparator.comparingInt(c -> c.distanceTo(playerPos)));
	}

	private int countAdjacentGrass(Coordinate coord, GameMapData mapData, SearchMode mode) {
		return (int) coord.getNeighbors(mapData.getWidth(), mapData.getHeight()).stream()
				.filter(neighbor -> mapData.getTerrainAt(neighbor) == Terrain.GRASS).filter(neighbor -> {
					if (mode == SearchMode.TREASURE)
						return !mapData.isVisitedMyHalf(neighbor);
					else
						return !mapData.isVisitedEnemyHalf(neighbor);
				}).count();
	}

	private List<Coordinate> setUnvisitedCoordList(GameMapData mapData, Coordinate playerPos, SearchMode searchMode,
			Coordinate failedTarget) {
		boolean isTreasureSearch = searchMode == SearchMode.TREASURE;

		List<Coordinate> unvisited = mapData.getFields().keySet().stream()
				.filter(unvisitedPos -> mapData.getTerrainAt(unvisitedPos) != Terrain.WATER)
				.filter(unvisitedPos -> !unvisitedPos.equals(playerPos))
				.filter(unvisitedPos -> !(mapData.getTerrainAt(unvisitedPos) == Terrain.MOUNTAIN
						&& unvisitedPos.getNeighbors(mapData.getWidth(), mapData.getHeight()).stream()
								.filter(coord -> mapData.getTerrainAt(coord) == Terrain.GRASS).count() < 3))															
				.filter(unvisitedPos -> failedTarget == null || !unvisitedPos.equals(failedTarget))
				.filter(unvisitedPos -> {
					if (isTreasureSearch)
						return mapData.isInMyHalf(unvisitedPos) && !mapData.isVisitedMyHalf(unvisitedPos);
					else
						return !mapData.isInMyHalf(unvisitedPos) && !mapData.isVisitedEnemyHalf(unvisitedPos);
				}).sorted(Comparator.comparingInt(c -> c.distanceTo(playerPos))).collect(Collectors.toList());

		return unvisited;
	}
}
