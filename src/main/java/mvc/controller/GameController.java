// Source code is decompiled from a .class file using FernFlower decompiler.
package mvc.controller;

import exception.GameAlreadyEndedException;
import exception.MapValidationFailedException;
import exception.PlayerNotFoundException;
import gamedomain.MyGameState;
import init.GameInitializer;
import init.GameRoundRunner;
import java.util.Collection;
import ki.StrategyController;
import mapgen.HalfMap;
import mapgen.HalfMapGenerator;
import mapgen.HalfMapValidator;
import messagesbase.messagesfromclient.PlayerHalfMapNode;
import messagesbase.messagesfromserver.EPlayerGameState;
import messagesbase.messagesfromserver.PlayerState;
import mvc.model.GameMapModel;
import mvc.model.GameStateModel;
import mvc.view.GameMapView;
import mvc.view.GameStateView;
import mvc.view.MapValidationView;
import netz.ClientNetworkConverter;
import netz.adaptor.FullMapConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import playertInfo.FirstName;
import playertInfo.PlayerRegisterInfo;
import playertInfo.SecondName;
import playertInfo.UId;

public class GameController {
	private final ClientNetworkConverter converter;
	private final GameInitializer initializer;
	private MyGameState gameState;
	private final StrategyController strategy = new StrategyController();
	private final FullMapConverter fullMapConverter = new FullMapConverter();
	private final GameMapModel gameMapModel = new GameMapModel();
	private final GameStateModel gameStateModel = new GameStateModel();
	private final MapValidationView validationView = new MapValidationView();
	private static final Logger logger = LoggerFactory.getLogger(GameController.class);

	public GameController(ClientNetworkConverter converter) {
		this.converter = converter;
		this.initializer = new GameInitializer(converter);
		this.gameMapModel.addObserver(new GameMapView());
		this.gameStateModel.addObserver(new GameStateView());
	}

	public void runGame() throws InterruptedException, PlayerNotFoundException, GameAlreadyEndedException {
		this.initializeAndRegisterGame();
		if (this.generateAndsendHalfMapToServer()) {
			this.setUpGameState();
			this.playRounds();
		}

		this.endGame();
	}

	private void initializeAndRegisterGame() {
		PlayerRegisterInfo playerInfo = new PlayerRegisterInfo(new FirstName("Hyeon Min"), new SecondName("Oh"),
				new UId("ohh95"));
		this.initializer.initialize(playerInfo);
	}

	private boolean generateAndsendHalfMapToServer() throws InterruptedException {
		
		HalfMap halfMap = generateValidHalfMap();
		
		return sendHalfMapToServer(halfMap);
	}
	
	private boolean sendHalfMapToServer(HalfMap halfMap) throws InterruptedException {
		Collection<PlayerHalfMapNode> nodes = this.fullMapConverter.convertToPlayerHalfMapNodes(halfMap);
		try {
			logger.info("Trying to send it to server.");
			converter.sendHalfMap(nodes);
			return true;
		} catch (IllegalArgumentException e) {
			logger.error(e.getLocalizedMessage());
			return false;
		} catch (GameAlreadyEndedException e) {
			logger.error(e.getLocalizedMessage());
			return false;
		}
	}
	
	private HalfMap generateValidHalfMap() {
		HalfMapGenerator mapGenerator = new HalfMapGenerator();
		HalfMap halfMap;
		while (true) {
			halfMap = mapGenerator.generateMap();

			try {
				HalfMapValidator validator = new HalfMapValidator(halfMap);
				validator.addObserver(this.validationView);
				validator.validate();
				break;
			} catch (MapValidationFailedException e) {
				logger.error("Halfmap was invalid! ; " + e.getMessage());
				logger.info("Regenerating Half Map...");
				continue;
			} catch (IllegalArgumentException e) {
				logger.error("HalfMap was null.");
				logger.info("Regenerating Half Map...");
				continue;
			}
		}
		logger.info("Halfmap sucessfully generated!");
		return halfMap;
	}
	
	private void setUpGameState() throws PlayerNotFoundException, GameAlreadyEndedException {
		this.gameState = this.converter.createGameState();
		this.gameMapModel.setMap(this.gameState.getGameMap());
		logger.info("Player Position: {}", this.gameState.getPlayerPos());
		logger.info("Current Search Mode: {}", this.gameState.getSearchMode());
		logger.info("Game Start^v^!!!");
	}

	private void playRounds() throws InterruptedException {
		logger.info("Call GameRoundRunner");
		GameRoundRunner roundRunner = new GameRoundRunner(this.converter, this.gameState, this.strategy,
				this.gameMapModel);
		roundRunner.run();
	}

	private void endGame() {
		this.gameMapModel.setMap(this.gameState.getGameMap());
		EPlayerGameState gameState = ((PlayerState) this.converter.getPlayerState(this.converter.fetchGameState())
				.get()).getState();
		this.gameStateModel.setGameState(gameState);
		logger.info("Game ended!");
		EPlayerGameState playerState = ((PlayerState) this.converter.getPlayerState(this.converter.fetchGameState())
				.get()).getState();
		String endState = playerState.toString();
		logger.info(endState);
	}
}
