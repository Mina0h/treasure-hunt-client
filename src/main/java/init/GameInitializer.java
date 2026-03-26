package init;

import netz.ClientNetworkConverter;
import playertInfo.PlayerRegisterInfo;

public class GameInitializer {
	private final ClientNetworkConverter converter;

    public GameInitializer(ClientNetworkConverter converter) {
        this.converter = converter;
    }

    public void initialize(PlayerRegisterInfo playerInfo) {
        converter.initializeGame();
        converter.registerPlayer(
            playerInfo.firstName().firstName(),
            playerInfo.secondName().secondName(),
            playerInfo.uId().uId()
        );
    }
}
