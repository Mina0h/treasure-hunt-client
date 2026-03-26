package netz.adaptor;

import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import messagesbase.messagesfromserver.EPlayerGameState;
import messagesbase.messagesfromserver.GameState;
import messagesbase.messagesfromserver.PlayerState;
import netz.ClientNetwork;
import netz.ClientNetworkConverter;

public class ClientNetworkConverter_Tests {
	private ClientNetworkConverter converter;
	private ClientNetwork mockedNetwork;

	@BeforeEach
	void setUp() {
		converter = new ClientNetworkConverter();
		mockedNetwork = Mockito.mock(ClientNetwork.class);
		converter.setClientNetwork(mockedNetwork);
		converter.setUId("player");
	}

	@Test
	void registerPlayer_null_throwsIllegalArgumentException() {
		ClientNetwork network = new ClientNetwork("gameId");
		Assertions.assertThrows(IllegalArgumentException.class, () -> network.registerPlayer(null));
	}

	@Test
	void isGameEnded_returnsTrue_whenPlayerState_equalsWon() {
		GameState mockedState = Mockito.mock(GameState.class);
		PlayerState mockedPlayer = Mockito.mock(PlayerState.class);

		Mockito.when(mockedPlayer.getUAccount()).thenReturn("player");
		Mockito.when(mockedPlayer.getState()).thenReturn(EPlayerGameState.Won);
		Mockito.when(mockedState.getPlayers()).thenReturn(Set.of(mockedPlayer));

		Mockito.when(mockedNetwork.getLatestGameState()).thenReturn(mockedState);

		Assertions.assertTrue(converter.isGameEnded());
	}

	@Test
	void isMyTurn_whenPlayerState_equalsMustAct() {
		GameState mockedState = Mockito.mock(GameState.class);
		PlayerState mockedPlayer = Mockito.mock(PlayerState.class);

		Mockito.when(mockedPlayer.getUAccount()).thenReturn("player");
		Mockito.when(mockedPlayer.getState()).thenReturn(EPlayerGameState.MustAct);
		Mockito.when(mockedState.getPlayers()).thenReturn(Set.of(mockedPlayer));
		Mockito.when(mockedNetwork.getLatestGameState()).thenReturn(mockedState);

		Assertions.assertTrue(converter.isMyTurn());
	}
}
