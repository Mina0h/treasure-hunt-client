package mvc.view;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import data.Coordinate;
import data.Tile;
import ki.GameMapData;
import mvc.data.MyObserver;
import mvc.model.GameMapModel;

public class GameMapView implements MyObserver<GameMapModel> {
	private static Logger logger = LoggerFactory.getLogger(GameMapView.class);
	
	@Override
    public void update(GameMapModel model) {
        GameMapData mapData = model.getMap();
        if (mapData == null) {
            logger.error("No Map Available");
            return;
        }
        for (int x = 0; x < mapData.getWidth(); x++) {
            for (int y = 0; y < mapData.getHeight(); y++) {
                Coordinate coord = new Coordinate(x, y);
                Tile tile = mapData.getFields().get(coord);
                String emoji = emojiForTile(tile);
                System.out.print(emoji);
            }
            System.out.println();
        }
        System.out.println();
    }

    public String emojiForTile(Tile tile) {
        if (tile == null) {
            return "✖️";
        }
        if (tile.hasPlayer() && tile.hasEnemy()) {
            return "🤬";
        } else if (tile.isTreasureDiscovered() && !tile.isTreasureCollected()) {
            return "💎️";
        } else if (tile.hasPlayer() && tile.isTreasureCollected()) {
            return "😎";
        } else if (tile.hasEnemy() && tile.isTreasureCollected()) {
            return "☠️";
        } else if (tile.hasPlayer()) {
            if (tile.hasEnemyFort()) {
                return "🥳";
            } else {
                return "🙂";
            }
        } else if (tile.hasEnemy() && tile.hasTreasure()) {
            return "💎";
        } else if (tile.hasEnemy() && tile.hasMyFort()) {
            return "👻";
        } else if (tile.hasEnemy()) {
            return "💀";
        } else if (tile.hasMyFort()) {
            return "🏰";
        } else if (tile.hasEnemyFort()) {
            return "🏯";
        } else {
            switch (tile.getTerrain()) {
                case GRASS:
                    return "🟢";
                case MOUNTAIN:
                    return "🟤";
                case WATER:
                    return "🔵";
                default:
                    return "✖️";
            }
        }
    }
}
