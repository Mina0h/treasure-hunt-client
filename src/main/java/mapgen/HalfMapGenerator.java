package mapgen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import data.Coordinate;
import data.Terrain;
import data.Tile;

public class HalfMapGenerator {
	// Mindestanteile: 10% Berge, 48% Wiesen, 14% Wasser, 2% Burg
	private final int mountainFields;
	private final int waterFields;
	private final int grassFields;

	Random rand = new Random();

	public HalfMapGenerator() {
		mountainFields = MapConstants.MIN_MOUNTAIN_COUNT;
		waterFields = MapConstants.MIN_WATER_COUNT;
		grassFields = MapConstants.MIN_GRASS_COUNT;
	}

	public HalfMap generateMap() {
		Map<Coordinate, Tile> fields = assignWaterBorderTiles();
		int borderWaterCount = fields.size();
		int interiorWater = waterFields - borderWaterCount;

		List<Coordinate> emptyCoords = collectEmptyCoordinates(fields);
		List<Coordinate> remainingBorderCoords = getRemainingBorderCoords(emptyCoords);
		List<Coordinate> interiorCoords = new ArrayList<>(emptyCoords);
		interiorCoords.removeAll(remainingBorderCoords);

		int nextIndex = assignInteriorTiles(interiorCoords, fields, interiorWater);

		fillRemainingTilesRandomly(nextIndex, fields, interiorCoords);
		fillRemainingTilesRandomly(0, fields, remainingBorderCoords);
		setFortCandidates(fields);

		HalfMap map = new HalfMap(fields);
		return map;
	}

	private List<Coordinate> getRemainingBorderCoords(List<Coordinate> emptyCoords) {
		List<Coordinate> remainingBorderCoords = new ArrayList<>();
		Iterator<Coordinate> iter = emptyCoords.iterator();

		while (iter.hasNext()) {
			Coordinate coord = iter.next();
			if (coord.getX() == 0 || coord.getX() == MapConstants.WIDTH - 1 || coord.getY() == 0
					|| coord.getY() == MapConstants.HEIGHT - 1) {
				remainingBorderCoords.add(coord);
				iter.remove();
			}
		}

		return remainingBorderCoords;
	}

	private void setFortCandidates(Map<Coordinate, Tile> fields) {
		List<Coordinate> allGrassCoords = fields.entrySet().stream()
				.filter(coordinate -> coordinate.getValue().getTerrain() == Terrain.GRASS).map(Map.Entry::getKey)
				.collect(Collectors.toList());

		Collections.shuffle(allGrassCoords, rand);

		for (int i = 0; i < MapConstants.TOTAL_FORT_CANDIDATES; i++) {
			Coordinate candidate = allGrassCoords.get(i);
			fields.get(candidate).setFortCandidate(true);
		}
	}

	private void fillRemainingTilesRandomly(int nextIndex, Map<Coordinate, Tile> fields, List<Coordinate> coords) {
		int idx = nextIndex;

		while (idx < coords.size()) {
			Tile tile = (rand.nextInt(10) < 6) ? new Tile(Terrain.GRASS) : new Tile(Terrain.MOUNTAIN);
			fields.put(coords.get(idx++), tile);
		}
	}

	private int assignInteriorTiles(List<Coordinate> emptyCoords, Map<Coordinate, Tile> fields, int interiorWater) {
		Collections.shuffle(emptyCoords);

		int usedForWater = assignInteriorWaterFields(emptyCoords, fields, interiorWater);

		for (int i = 0; i < mountainFields && !emptyCoords.isEmpty(); i++) {
			Coordinate c = emptyCoords.remove(0);
			fields.put(c, new Tile(Terrain.MOUNTAIN));
		}

		for (int i = 0; i < grassFields && !emptyCoords.isEmpty(); i++) {
			Coordinate c = emptyCoords.remove(0);
			fields.put(c, new Tile(Terrain.GRASS));
		}

		return usedForWater;
	}

	private int assignInteriorWaterFields(List<Coordinate> emptyCoords, Map<Coordinate, Tile> fields,
			int interiorWater) {
		int countAssigned = 0;

		Iterator<Coordinate> iter = emptyCoords.iterator();

		while (iter.hasNext() && countAssigned < interiorWater) {
			Coordinate coord = iter.next();
			List<Coordinate> neighbors = coord.getNeighbors(MapConstants.WIDTH, MapConstants.HEIGHT);

			long countAdjacentWaterTiles = neighbors.stream().map(fields::get)
					.filter(tile -> tile != null && tile.getTerrain() == Terrain.WATER).count();
			if (countAdjacentWaterTiles < 2) {
				fields.put(coord, new Tile(Terrain.WATER));
				iter.remove();
				countAssigned++;
			}
		}
		return countAssigned;
	}

	private List<Coordinate> collectEmptyCoordinates(Map<Coordinate, Tile> fields) {
		List<Coordinate> coords = new ArrayList<>();

		for (int x = 0; x < MapConstants.WIDTH; x++) {
			for (int y = 0; y < MapConstants.HEIGHT; y++) {
				Coordinate c = new Coordinate(x, y);
				if (!fields.containsKey(c))
					coords.add(c);
			}
		}

		return coords;
	}

	private Map<Coordinate, Tile> assignWaterBorderTiles() {
		Map<Coordinate, Tile> borderFields = new HashMap<>();
		List<Coordinate> borderCoords = new ArrayList<>();

		generateBorderTiles(borderCoords);

		assignFourWaterTilesInBorder(borderFields, borderCoords);

		return borderFields;
	}

	private void assignFourWaterTilesInBorder(Map<Coordinate, Tile> borderFields, List<Coordinate> borderCoords) {
		List<Coordinate> leftBorderTiles = borderCoords.stream()
				.filter(coord -> coord.getX() == 0 && coord.getY() != 0 && coord.getY() != MapConstants.HEIGHT - 1)
				.collect(Collectors.toList());
		List<Coordinate> rightBorderTiles = borderCoords.stream().filter(coord -> coord.getX() == MapConstants.WIDTH - 1
				&& coord.getY() != 0 && coord.getY() != MapConstants.HEIGHT - 1).collect(Collectors.toList());
		List<Coordinate> bottomBorderTiles = borderCoords.stream().filter(coord -> coord.getY() == 0)
				.collect(Collectors.toList());
		List<Coordinate> upperBorderTiles = borderCoords.stream()
				.filter(coord -> coord.getY() == MapConstants.HEIGHT - 1).collect(Collectors.toList());

		setWaterBorderTiles(borderFields, leftBorderTiles);
		setWaterBorderTiles(borderFields, rightBorderTiles);
		setWaterBorderTiles(borderFields, bottomBorderTiles);
		setWaterBorderTiles(borderFields, upperBorderTiles);
	}

	private void setWaterBorderTiles(Map<Coordinate, Tile> borderFields, List<Coordinate> borderCoords) {
		Collections.shuffle(borderCoords);
		Coordinate coord = borderCoords.get(0);

		borderFields.put(coord, new Tile(Terrain.WATER));
	}

	private void generateBorderTiles(List<Coordinate> borderCoords) {
		for (int x = 0; x < MapConstants.WIDTH; x++) {
			borderCoords.add(new Coordinate(x, 0));
			borderCoords.add(new Coordinate(x, MapConstants.HEIGHT - 1));
		}

		for (int y = 0; y < MapConstants.HEIGHT; y++) {
			borderCoords.add(new Coordinate(0, y));
			borderCoords.add(new Coordinate(MapConstants.WIDTH - 1, y));
		}
	}
}
