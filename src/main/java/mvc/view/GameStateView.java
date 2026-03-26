package mvc.view;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import messagesbase.messagesfromserver.EPlayerGameState;
import mvc.data.MyObserver;
import mvc.model.GameStateModel;

public class GameStateView implements MyObserver<GameStateModel>{
	private static Logger logger = LoggerFactory.getLogger(GameStateView.class);
	
	@Override
    public void update(GameStateModel model) {
        EPlayerGameState state = model.getGameState();
        if (state == null) {
            logger.error("Game State cannot be null!");
            return;
        }  
        switch (state) {
            case Won:
                System.out.println("YOU WIN😎👍🏻");
                break;
            case Lost:
            	System.out.println("YOU LOSE🫥👎🏻");
                break;
            default:
        }
    }
	
	public String messageForState(EPlayerGameState state) {
        if (state == null) {
            return null;
        }
        switch (state) {
            case Won:
                return "YOU WIN😎👍🏻";
            case Lost:
                return "YOU LOSE🫥👎🏻";
            default:
                return null;
        }
    }

}
