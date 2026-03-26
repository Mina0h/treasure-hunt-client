package mvc.view;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import messagesbase.messagesfromserver.EPlayerGameState;

public class GameStateView_Tests {
	private GameStateView stateView;;
	@BeforeEach
	void setUp() {
		stateView = new GameStateView();
	}
	
	@Test
	void check_stateUpdated_whenPlayerWon() {
		 String message = stateView.messageForState(EPlayerGameState.Won);
		 Assertions.assertEquals(message, "YOU WIN😎👍🏻");
	}
	
	@Test
	void check_stateUpdated_whenPlayerLost() {
		String message = stateView.messageForState(EPlayerGameState.Lost);
        Assertions.assertEquals(message, "YOU LOSE🫥👎🏻");
	}
	
	@Test
    void check_nullState_returnsNull() {
        Assertions.assertNull(stateView.messageForState(null));
    }
} 
