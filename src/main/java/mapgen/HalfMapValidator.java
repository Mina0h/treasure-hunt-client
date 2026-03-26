package mapgen;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

import data.Coordinate;
import data.Terrain;
import exception.MapValidationFailedException;
import mvc.data.MapValidationObservable;
import mvc.data.MapValidationObserver;

public class HalfMapValidator implements MapValidationObservable {
	private HalfMap halfMap;

	private final List<MapValidationObserver> observers = new ArrayList<>();

	public HalfMapValidator(HalfMap halfMap) {
		if (halfMap == null) {
			throw new IllegalArgumentException("HalfMap cannot be null!");
		}
		this.halfMap = halfMap;
	}

	public void validate() throws MapValidationFailedException {
		validateFortOnGrass();
		validateNoIsolatedFields();
		validateBorderWalkable();
		validateMinimumTerrainRatio();
	}

	public void validateFortOnGrass() throws MapValidationFailedException {
		boolean isFortOnGrass = halfMap.getFields().values().stream().filter(tile -> tile.isFortCandidate())
				.anyMatch(tile -> tile.getTerrain() == Terrain.GRASS);

		if (!isFortOnGrass) {
			String message = "Fort candidates must be on the grass fields!";
			notifyObservers("(HalfMapValidator.areFortCandidatesOnGrass()): Fort must be on the grass field");
			throw new MapValidationFailedException(message);
		}
	}

	public void validateNoIsolatedFields() throws MapValidationFailedException {
		List<Coordinate> walkableFields = collectWalkableFields();

		if (walkableFields.isEmpty()) {
			String message = "There's no walkable Field in generated Map!";
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}

		Coordinate start = walkableFields.get(0);
		int reachableCount = countReachableFields(start, walkableFields);

		boolean noIsolatedFields = walkableFields.size() == reachableCount;
		if (!noIsolatedFields) {
			int countIsolatedFields = walkableFields.size() - reachableCount;
			String message = countIsolatedFields
					+ "(HalfMapValidator.isNoIsolatedFields()): Isolated field(s) detected!";
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}
	}

	private int countReachableFields(Coordinate start, List<Coordinate> walkableFields) {
		Queue<Coordinate> queue = new LinkedList<>();
		Set<Coordinate> visited = new HashSet<>();

		queue.add(start);

		while (!queue.isEmpty()) {
			Coordinate current = queue.poll();
			visited.add(current);
			List<Coordinate> neighbors = current.getStraightNeighbors(halfMap.getWidth(), halfMap.getHeight());

			for (Coordinate neighbor : neighbors) {
				if (walkableFields.contains(neighbor) && !visited.contains(neighbor)) {
					queue.add(neighbor);
				}
			}
		}
		return visited.size();
	}

	private List<Coordinate> collectWalkableFields() {
		return halfMap.getFields().entrySet().stream().filter(coord -> coord.getValue().getTerrain() != Terrain.WATER)
				.map(Map.Entry::getKey).collect(Collectors.toList());
	}

	public void validateBorderWalkable() throws MapValidationFailedException {
		boolean isTopWalkable = countWaterOnEdge(MapConstants.TOP_ROW, true) <= MapConstants.MAX_WATER_ON_ROW;
		boolean isBottomWalkable = countWaterOnEdge(MapConstants.BOTTOM_ROW, true) <= MapConstants.MAX_WATER_ON_ROW;
		boolean isLeftWalkable = countWaterOnEdge(MapConstants.LEFT_COL, false) <= MapConstants.MAX_WATER_ON_COL;
		boolean isRightWalkable = countWaterOnEdge(MapConstants.RIGHT_COL, false) <= MapConstants.MAX_WATER_ON_COL;

		if (!isTopWalkable) {
			String message = "(HalfMapValidator.isBorderWalkable()): Top boundary is not walkable. (current Water count: "
					+ countWaterOnEdge(MapConstants.TOP_ROW, true);
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}
		if (!isBottomWalkable) {
			String message = "(HalfMapValidator.isBorderWalkable()): Bottom boundary is not walkable. (current Water count: "
					+ countWaterOnEdge(MapConstants.BOTTOM_ROW, true);
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}
		if (!isLeftWalkable) {
			String message = "(HalfMapValidator.isBorderWalkable()): Left boundary is not walkable. (current Water count: "
					+ countWaterOnEdge(MapConstants.LEFT_COL, false);
			throw new MapValidationFailedException(message);
		}
		if (!isRightWalkable) {
			String message = "(HalfMapValidator.isBorderWalkable()): Right boundary is not walkable. (current Water count: "
					+ countWaterOnEdge(MapConstants.RIGHT_COL, false);
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}
	}

	private int countWaterOnEdge(int fixed, boolean isRow) {
		int cnt = 0;
		int max = isRow ? halfMap.getWidth() : halfMap.getHeight();

		for (int i = 0; i < max; i++) {
			int x = isRow ? i : fixed;
			int y = isRow ? fixed : i;

			Coordinate coord = new Coordinate(x, y);

			if (halfMap.getFields().get(coord).getTerrain() == Terrain.WATER) {
				cnt++;
			}
		}
		return cnt;
	}

	private void validateMinimumTerrainRatio() throws MapValidationFailedException {
		long sumGrass = halfMap.getFields().values().stream().filter(tile -> tile.getTerrain() == Terrain.GRASS)
				.count();
		long sumMountain = halfMap.getFields().values().stream().filter(tile -> tile.getTerrain() == Terrain.MOUNTAIN)
				.count();
		long sumWater = halfMap.getFields().values().stream().filter(tile -> tile.getTerrain() == Terrain.WATER)
				.count();

		boolean hasMinimumGrassFields = sumGrass >= MapConstants.MIN_GRASS_COUNT;
		boolean hasMinimumMountainFields = sumMountain >= MapConstants.MIN_MOUNTAIN_COUNT;
		boolean hasMinimumWaterFields = sumWater >= MapConstants.MIN_WATER_COUNT;

		if (!hasMinimumGrassFields) {
			String message = "(HalfMapValidator.hasMinimumTerrainRatio()): Total grass fields must be at least "
					+ MapConstants.MIN_GRASS_COUNT + " (current: " + sumGrass + ")";
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}
		if (!hasMinimumMountainFields) {
			String message = "(HalfMapValidator.hasMinimumTerrainRatio()): Total mountain fields must be at least "
					+ MapConstants.MIN_MOUNTAIN_COUNT + " (current: " + sumMountain + ")";
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}
		if (!hasMinimumWaterFields) {
			String message = "(HalfMapValidator.hasMinimumTerrainRatio()): Total water fields must be at least "
					+ MapConstants.MIN_WATER_COUNT + " (current: " + sumWater + ")";
			notifyObservers(message);
			throw new MapValidationFailedException(message);
		}
	}

	@Override
	public void addObserver(MapValidationObserver o) {
		observers.add(o);
	}

	@Override
	public void removeObserver(MapValidationObserver o) {
		observers.remove(o);
	}

	@Override
	public void notifyObservers(String message) {
		for (MapValidationObserver o : observers) {
			o.onValidationError(message);
		}
	}
}
