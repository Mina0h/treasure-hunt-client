package ki;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import data.Coordinate;
import data.SearchMode;
import data.Terrain;


public class PathFinder {
	private Map<Coordinate,Integer> gCost;
    private Map<Coordinate,Integer> fCost;
    private Map<Coordinate,Coordinate> pathHistory;
    private Set<Coordinate> closedSet;
    private PriorityQueue<Coordinate> openQueue;
    private Coordinate target;
    private GameMapData mapData;
    private SearchMode mode;
    
    private static Logger logger = LoggerFactory.getLogger(PathFinder.class);
    private final static int PENALTY = 50;
    
    public List<Coordinate> calculateShortestPath(Coordinate from, Coordinate target, GameMapData mapData, SearchMode mode){
    	initializeFields(target, mapData, mode, from);
        
        if (mapData.getTerrainAt(target) == Terrain.WATER) {
            logger.error("Target coordinate {} is a WATER field!", target);
            return Collections.emptyList();
        }

        while (!openQueue.isEmpty()) {
            Coordinate current = openQueue.poll();

            if (current.equals(target)) return reconstructPath(pathHistory, current, from);
            closedSet.add(current);

            for (Coordinate neighbor : current.getStraightNeighbors(mapData.getWidth(), mapData.getHeight())) {
            	processNeighbor(neighbor, current);
            }
        }

        logger.error("Target unreachable! Cannot find path from {} to {}", from, target);
        return Collections.emptyList();
    }
    
    private void initializeFields(Coordinate target, GameMapData mapData, SearchMode mode, Coordinate from){
		this.target = target;
        this.mapData = mapData;
        this.mode    = mode;
        this.gCost   = new HashMap<>();
        this.fCost   = new HashMap<>();
        this.pathHistory = new HashMap<>();
        this.closedSet   = new HashSet<>();
        this.openQueue   = new PriorityQueue<>(Comparator.comparingInt(fCost::get));
        gCost.put(from, 0);
        fCost.put(from, heuristic(from, target));
        openQueue.add(from);
	}
    
    private void processNeighbor(Coordinate neighbor, Coordinate current) {
    	if(mode == SearchMode.TREASURE && !mapData.isInMyHalf(neighbor)) return;
        
    	Terrain neighborTerrain = mapData.getTerrainAt(neighbor);
        if (neighborTerrain == Terrain.WATER || closedSet.contains(neighbor)) return;
        
        int terrainCost = neighborTerrain.getCost();
        terrainCost = calculateTerrainCost(neighbor, neighborTerrain, terrainCost);
        updateNeighbor(neighbor, current, terrainCost);

    }
    
    private void updateNeighbor(Coordinate neighbor, Coordinate current, int terrainCost) {
    	int newGCost = gCost.getOrDefault(current, Integer.MAX_VALUE) + terrainCost;

        if (newGCost < gCost.getOrDefault(neighbor, Integer.MAX_VALUE)) {
        	pathHistory.put(neighbor, current);
            gCost.put(neighbor, newGCost);

            int fValue = newGCost + heuristic(neighbor, target);
            fCost.put(neighbor, fValue);

            if (!openQueue.contains(neighbor)) {
            	openQueue.add(neighbor);
            }
        }
    }
    
    private int calculateTerrainCost(Coordinate neighbor, Terrain neighborTerrain, int terrainCost) {
    	if(mode == SearchMode.FORT && mapData.isInMyHalf(neighbor) && neighborTerrain ==Terrain.MOUNTAIN) {
        	terrainCost = PENALTY;
        }

        if(neighborTerrain == Terrain.MOUNTAIN) {
        	terrainCost = applyMountainPenalty(neighbor, terrainCost);
        	if (countAdjacentGrass(neighbor, mapData) >= 4) {
                terrainCost -= 10;   
                if (terrainCost < 1) terrainCost = 1;
            }
        }
        
        if(mapData.isVisited(neighbor)) terrainCost = PENALTY;
        
        return terrainCost;
    }
    
    private int countAdjacentGrass(Coordinate coord, GameMapData mapData) {
		return (int) coord.getNeighbors(mapData.getWidth(), mapData.getHeight()).stream()
				.filter(neighbor -> mapData.getTerrainAt(neighbor) == Terrain.GRASS)
				.filter(neighbor -> !mapData.isVisited(neighbor)).count();
	}
    
    private int applyMountainPenalty(Coordinate neighbor, int terrainCost) {
    	List<Coordinate> aroundNeighbor = neighbor.getNeighbors(mapData.getWidth(), mapData.getHeight());
    	long countVisitedNeighbor = aroundNeighbor.stream().filter(coord -> mapData.isVisited(coord)).count();
    	List<Coordinate> unvisitedNeighbors = aroundNeighbor.stream().filter(coord->mapData.getTerrainAt(coord)==Terrain.GRASS).toList();
    	long unvisitedNeighborGrassCount = unvisitedNeighbors.stream().filter(coord->mapData.getTerrainAt(coord)==Terrain.GRASS).count();
    	
    	if(countVisitedNeighbor >= 6 || neighbor.getNeighbors(mapData.getWidth(), mapData.getHeight()).size() <5
    			|| unvisitedNeighborGrassCount <2) {terrainCost = 100;}
    	return terrainCost;
    	
    }
    
    private int heuristic(Coordinate a, Coordinate b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    private List<Coordinate> reconstructPath(Map<Coordinate, Coordinate> cameFrom, Coordinate current, Coordinate start){
        LinkedList<Coordinate> path = new LinkedList<>();
        Coordinate iter = current;
        
        while (iter != null) {
            path.addFirst(iter);
            if (iter.equals(start)) break;
            iter = cameFrom.get(iter);
        }
        
        if (!path.isEmpty() && path.getFirst().equals(start)) {
            path.removeFirst();
        }

        return path;
    }
}