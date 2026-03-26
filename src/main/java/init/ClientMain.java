package init;
import exception.GameAlreadyEndedException;
import exception.PlayerNotFoundException;
import mvc.controller.GameController;
import netz.ClientNetworkConverter;

public class ClientMain {
	
	public static void main(String[] args) throws InterruptedException, PlayerNotFoundException, GameAlreadyEndedException {
		
		final String serverBaseUrl = args[1];
		final String gameId = args[2];
		
		final ClientNetworkConverter converter = new ClientNetworkConverter(serverBaseUrl, gameId);
		
		final GameController controller = new GameController(converter);
		controller.runGame();
	}
}
