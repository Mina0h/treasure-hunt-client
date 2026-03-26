package mvc.model;

import ki.GameMapData;
import mvc.data.AbstractObservable;

public class GameMapModel extends AbstractObservable<GameMapModel> {
	private GameMapData mapData;
	
	public void setMap(GameMapData mapData) {
		this.mapData = mapData;
		notifyObservers(this);
	}
	
	public GameMapData getMap() {
		return mapData;
	}
}

