package mvc.model;

import messagesbase.messagesfromserver.EPlayerGameState;
import mvc.data.AbstractObservable;

public class GameStateModel extends AbstractObservable<GameStateModel>{
	private EPlayerGameState state;
	
	public void setGameState(EPlayerGameState state) {
        this.state = state;
        notifyObservers(this);
    }

    public EPlayerGameState getGameState() {
        return state;
    }
}
