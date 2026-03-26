package netz.adaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;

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

public class FullMapConverter_Tests {

	private FullMapConverter fullMapConverter = null;
	private Method tileMethod;
    private FullMapNode node;
    
	@BeforeEach
	void setUp() throws NoSuchMethodException, SecurityException {
		fullMapConverter = new FullMapConverter();
		tileMethod = FullMapConverter.class
	            .getDeclaredMethod("setTile", FullMapNode.class);
		tileMethod.setAccessible(true);
		node = Mockito.mock(FullMapNode.class);
	}

	@ParameterizedTest
	@CsvSource({ "Grass, GRASS", "Water, WATER", "Mountain, MOUNTAIN" })
	void networkTerrain_To_Internal_Should_Match(ETerrain networkTerrain, Terrain internTerrain) {

		Terrain actualInternTerrain = fullMapConverter.convertToClientTerrain(networkTerrain);

		Assertions.assertEquals(internTerrain, actualInternTerrain, MessageFormat.format(
				"Expected intern Terrain : {0} , Actual intern Terrain : {1}", internTerrain, actualInternTerrain));
	}

	@Test
	void convertFullMapToGameMap_emptyNodes_returnsEmptyGameMap() {
		FullMap mockedfullMap = Mockito.mock(FullMap.class);
		Mockito.when(mockedfullMap.getMapNodes()).thenReturn(Collections.emptyList());

		GameMap gameMap = fullMapConverter.convertFullMapToGameMap(mockedfullMap);
		Assertions.assertTrue(gameMap.getFields().isEmpty());
	}

	@Test
    void convertToETerrain_shouldWork() {
        assertEquals(ETerrain.Grass,   fullMapConverter.convertToETerrain(data.Terrain.GRASS));
        assertEquals(ETerrain.Mountain,fullMapConverter.convertToETerrain(data.Terrain.MOUNTAIN));
        assertEquals(ETerrain.Water,   fullMapConverter.convertToETerrain(data.Terrain.WATER));
    }
	
	@Test
    void convertToClientTerrain_shouldWork() {
        // 올바르게 양방향 매핑되는지 확인
        assertEquals(data.Terrain.GRASS,    fullMapConverter.convertToClientTerrain(ETerrain.Grass));
        assertEquals(data.Terrain.MOUNTAIN, fullMapConverter.convertToClientTerrain(ETerrain.Mountain));
        assertEquals(data.Terrain.WATER,    fullMapConverter.convertToClientTerrain(ETerrain.Water));
	}
	
	@Test
    void convertToPlayerHalfMapNodes_shouldWork() {
        HalfMap halfMap = Mockito.mock(HalfMap.class);
        Map<Coordinate, Tile> fields = new HashMap<>();
        fields.put(new Coordinate(0,0), new Tile(data.Terrain.GRASS));
        fields.put(new Coordinate(1,0), new Tile(data.Terrain.MOUNTAIN));
        
        Mockito.when(halfMap.getFields()).thenReturn(fields);
        
        Collection<PlayerHalfMapNode> nodes = fullMapConverter.convertToPlayerHalfMapNodes(halfMap);
       
        List<PlayerHalfMapNode> list = nodes.stream()
            .filter(node -> node.getX()==0 && node.getY()==0).collect(Collectors.toList());
        Assertions.assertEquals(1, list.size());
    }
	
	@Test
    void setTile_treasureAndMyFortAndEnemyFort() throws Exception {
        Mockito.when(node.getTerrain()).thenReturn(messagesbase.messagesfromclient.ETerrain.Mountain);
        Mockito.when(node.getTreasureState()).thenReturn(ETreasureState.MyTreasureIsPresent);
        Mockito.when(node.getFortState()).thenReturn(EFortState.MyFortPresent);
        Mockito.when(node.getPlayerPositionState()).thenReturn(EPlayerPositionState.NoPlayerPresent);

        Tile tile = (Tile) tileMethod.invoke(fullMapConverter, node);

        Assertions.assertEquals(Terrain.MOUNTAIN, tile.getTerrain());
        Assertions.assertTrue(tile.hasTreasure());
        Assertions.assertTrue(tile.hasMyFort());
        Assertions.assertFalse(tile.hasEnemyFort());
    }
}

