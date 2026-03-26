package mapgen;

import java.util.Collection;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import messagesbase.messagesfromclient.PlayerHalfMapNode;
import netz.adaptor.FullMapConverter;

public class HalfMapGenerator_Tests  {
	private HalfMapGenerator generator = null;
	private FullMapConverter fullMapConverter  = null;
	
	@BeforeEach
	public void arrange() {
		generator = new HalfMapGenerator();
		fullMapConverter = new FullMapConverter();
	}
	
	@Test
    void halfmap_should_have_50_Nodes_after_conversion() {
        HalfMap halfmap = generator.generateMap();
        Collection<PlayerHalfMapNode> nodes = this.fullMapConverter.convertToPlayerHalfMapNodes(halfmap);
        
        int nodeCount = nodes.size();
        
        Assertions.assertEquals(nodeCount, 50, "Generated halfmap should have 50 Nodes");
    }
	
	
}
