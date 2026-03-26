package netz;

import java.util.Collection;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import data.Coordinate;
import data.Direction;
import data.SearchMode;
import exception.GameAlreadyEndedException;
import exception.PlayerNotFoundException;
import gamedomain.MyGameState;
import ki.GameMap;
import messagesbase.UniquePlayerIdentifier;
import messagesbase.messagesfromclient.EMove;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromclient.PlayerMove;
import messagesbase.messagesfromclient.PlayerRegistration;
import messagesbase.messagesfromserver.EPlayerGameState;
import messagesbase.messagesfromserver.EPlayerPositionState;
import messagesbase.messagesfromserver.GameState;
import messagesbase.messagesfromserver.PlayerState;
import netz.adaptor.DirectionConverter;
import netz.adaptor.FullMapConverter;
import netz.adaptor.GameStateUpdater;

public class ClientNetworkConverter {
	private ClientNetwork clientNetwork;
	private String serverBaseUrl = null;
	private UniquePlayerIdentifier playerID;
	private String uId;

	private String gameStateId = null;

	private FullMapConverter fullMapConverter = new FullMapConverter();
	private DirectionConverter directionConverter = new DirectionConverter();
	private GameStateUpdater gameStateUpdater = new GameStateUpdater();

	private static Logger logger = LoggerFactory.getLogger(ClientNetworkConverter.class);

	public ClientNetworkConverter(String url, String gameId) {
		this.serverBaseUrl = url;
		clientNetwork = new ClientNetwork(gameId);
		this.uId = null;
	}
	public ClientNetworkConverter() { }

    public void setClientNetwork(ClientNetwork clientNetwork) {
        this.clientNetwork = clientNetwork;
    }
    public void setServerBaseUrl(String url) {
        this.serverBaseUrl = url;
    }
    public void setUId(String uId) {
        this.uId = uId;
    }
    
	public void initializeGame() {
		clientNetwork.initializeGame(serverBaseUrl);
		logger.info("✅ Game successfully initialized!");
	}

	public void registerPlayer(String firstname, String lastname, String uId) {
		this.uId = uId;
		playerID = clientNetwork.registerPlayer(new PlayerRegistration(firstname, lastname, uId));
	}

	public boolean isMyTurn() {
		GameState state = fetchGameState();
		return state.getPlayers().stream()
				.anyMatch(p -> p.getUAccount().equals(uId) && p.getState() == EPlayerGameState.MustAct);
	}

	public boolean isGameEnded() {
		GameState state = fetchGameState();
		return state.getPlayers().stream().filter(player -> player.getUAccount().equals(uId))
				.map(player -> player.getState() == EPlayerGameState.Lost || player.getState() == EPlayerGameState.Won)
				.findFirst().orElse(true);
	}

	public Optional<PlayerState> getPlayerState(GameState state) {
		Optional<PlayerState> playerState = state.getPlayers().stream()
				.filter(player -> player.getUAccount().equals(this.uId)).findFirst();

		return playerState;
	}

	public void sendHalfMap(Collection<PlayerHalfMapNode> mapNodes) throws GameAlreadyEndedException, InterruptedException {
		Thread.sleep(ClientNetwork.QUERY_INTERVAL);
		logger.info("✉️ Send my halfmap to server.");
		if (!waitForMyTurn()) {
			throw new GameAlreadyEndedException("❗Cannot send halfmap - Game already ended");
		}
		clientNetwork.sendHalfMap(mapNodes);
		return;
	}
	
	public void sendMove(Direction direction) throws GameAlreadyEndedException {
		logger.info("✉️ Send Move to server.");
		EMove eMove = directionConverter.directionToEMove(direction);
		if (!waitForMyTurn()) {
			throw new GameAlreadyEndedException("❗Cannot send Move - Game already ended");
		}

		clientNetwork.sendMove(PlayerMove.of(playerID, eMove));
		return;
	}

	private Optional<Coordinate> getPlayerPosition(GameState serverGameState) {
		return serverGameState.getMap().getMapNodes().stream()
				.filter(node -> node.getPlayerPositionState() == EPlayerPositionState.MyPlayerPosition
						|| node.getPlayerPositionState() == EPlayerPositionState.BothPlayerPosition)
				.map(node -> new Coordinate(node.getX(), node.getY())).findFirst();
	}

	private Optional<Coordinate> getEnemyPosition(GameState serverGameState) {
		return serverGameState.getMap().getMapNodes().stream()
				.filter(node -> node.getPlayerPositionState() == EPlayerPositionState.EnemyPlayerPosition
						|| node.getPlayerPositionState() == EPlayerPositionState.BothPlayerPosition)
				.map(node -> new Coordinate(node.getX(), node.getY())).findFirst();
	}

	public MyGameState createGameState() throws PlayerNotFoundException, GameAlreadyEndedException {
		if (!waitForMyTurn()) {
			throw new GameAlreadyEndedException("❗Cannot send Move - Game already ended");
		}
		GameState state = fetchGameState();
		GameMap gameMap = fullMapConverter.convertFullMapToGameMap(state.getMap());
		Coordinate playerPos = getPlayerPosition(state)
				.orElseThrow(() -> new PlayerNotFoundException("Player Position not retrieved"));
		Coordinate enemyPos = getEnemyPosition(state)
				.orElseThrow(() -> new PlayerNotFoundException("Enemy Position not retrieved"));

		gameStateId = state.getGameStateId();
		logger.info("✅ Game State successfully created!");
		return new MyGameState(gameMap, playerPos, enemyPos);
	}

	public void updateMyGameState(MyGameState gameState) {
		GameState state = fetchGameState();

		if (!state.getGameStateId().equals(this.gameStateId)) {
			GameMap newMap = fullMapConverter.convertFullMapToGameMap(state.getMap());
			gameStateUpdater.updateGameState(gameState, newMap);
			Coordinate playerPos = (Coordinate) this.getPlayerPosition(state).orElseThrow(() -> {
				return new IllegalStateException("Player Position not retrieved");
			});
			Coordinate enemyPos = (Coordinate) this.getEnemyPosition(state).orElseThrow(() -> {
				return new IllegalStateException("Enemy Position not retrieved");
			});
			boolean isTreasureCollected = ((PlayerState) this.getPlayerState(state).orElseThrow(() -> {
				return new IllegalStateException("PlayerState not retrieved");
			})).hasCollectedTreasure();
			this.gameStateUpdater.setTreasureState(isTreasureCollected, gameState, playerPos);
			SearchMode newMode = isTreasureCollected ? SearchMode.FORT : SearchMode.TREASURE;
			gameState.updateGameState(newMap, playerPos, enemyPos, isTreasureCollected, newMode);
			gameStateId = state.getGameStateId();
		}
	}

	public GameState fetchGameState() {
		GameState state = clientNetwork.getLatestGameState();
		return state;
	}
	
	public boolean waitForMyTurn() {
	    while (true) {
	        GameState gameState = fetchGameState();  
	        PlayerState playerState = getPlayerState(gameState).orElseThrow();
	        if (playerState.getState() == EPlayerGameState.Lost || playerState.getState() == EPlayerGameState.Won) {
	            return false;
	        }
	        if (playerState.getState() == EPlayerGameState.MustAct) {
	            return true;
	        }
	        logger.info("PlayerState: " + playerState.toString());
	    }
	}
}
