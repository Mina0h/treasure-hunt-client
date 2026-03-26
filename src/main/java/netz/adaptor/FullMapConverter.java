package netz.adaptor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import data.Coordinate;
import data.Terrain;
import data.Tile;
import ki.GameMap;
import mapgen.HalfMap;
import messagesbase.messagesfromclient.ETerrain;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromserver.EFortState;
import messagesbase.messagesfromserver.EPlayerPositionState;
import messagesbase.messagesfromserver.ETreasureState;
import messagesbase.messagesfromserver.FullMap;
import messagesbase.messagesfromserver.FullMapNode;

public class FullMapConverter {
	public Collection<PlayerHalfMapNode> convertToPlayerHalfMapNodes(HalfMap halfMap) {
		Collection<PlayerHalfMapNode> nodes = new ArrayList<>();
		
		for(Map.Entry<Coordinate, Tile> entry : halfMap.getFields().entrySet()) {
			Coordinate coord = entry.getKey();
			Tile tile = entry.getValue();
			
			PlayerHalfMapNode node = new PlayerHalfMapNode(
					coord.getX(), coord.getY(), tile.isFortCandidate(), convertToETerrain(tile.getTerrain())
					);
			nodes.add(node);
		}
		
		return nodes;
	}
	
	public ETerrain convertToETerrain(Terrain terrain) {
		switch(terrain) {
			case GRASS:
				return ETerrain.Grass;
			case MOUNTAIN:
				return ETerrain.Mountain;
			case WATER:
				return ETerrain.Water;
		}
		return null;
	}
	
	public GameMap convertFullMapToGameMap(FullMap fullMap) {
		Collection<FullMapNode> mapNodes = fullMap.getMapNodes();	
		Map<Coordinate, Tile> fields = new HashMap<>();
		
		int maxX = 0;
		int maxY = 0;
		
		for(FullMapNode mapNode : mapNodes) {
			Coordinate coord = new Coordinate(mapNode.getX(), mapNode.getY());
			Tile tile = setTile(mapNode);
			
			fields.put(coord, tile);
			
			maxX = Math.max(maxX, mapNode.getX());
			maxY = Math.max(maxY, mapNode.getY());
		}
		
		return new GameMap(fields, maxX + 1, maxY + 1);
	}
	
	private Tile setTile(FullMapNode mapNode) {
		Terrain terrain = convertToClientTerrain(mapNode.getTerrain());
		
		boolean hasTreasure = mapNode.getTreasureState() == ETreasureState.MyTreasureIsPresent ? true : false;
		boolean hasMyFort = mapNode.getFortState() == EFortState.MyFortPresent ? true : false;
		boolean hasEnemyFort = mapNode.getFortState() == EFortState.EnemyFortPresent ? true : false;
		boolean hasPlayer = (mapNode.getPlayerPositionState() 
				== EPlayerPositionState.MyPlayerPosition) || (mapNode.getPlayerPositionState() == EPlayerPositionState.BothPlayerPosition) ? true : false;
		boolean hasEnemy = (mapNode.getPlayerPositionState() 
				== EPlayerPositionState.EnemyPlayerPosition) || (mapNode.getPlayerPositionState() == EPlayerPositionState.BothPlayerPosition) ? true : false;
		
		Tile tile = new Tile(terrain);
		tile.setTreasure(hasTreasure);
		tile.setMyFort(hasMyFort);
		tile.setEnemyhFort(hasEnemyFort);
		tile.setPlayer(hasPlayer);
		tile.setEnemy(hasEnemy);
		
		return tile;
	}
	
	public Terrain convertToClientTerrain(ETerrain terrain) {
		switch(terrain) { 
			case Grass:
				return Terrain.GRASS;
			case Mountain:
				return Terrain.MOUNTAIN;
			case Water:
				return Terrain.WATER;
		}
		return null;
	}
}
