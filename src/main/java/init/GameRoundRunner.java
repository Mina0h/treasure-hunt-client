// Source code is decompiled from a .class file using FernFlower decompiler.
package init;

import data.Direction;
import exception.GameAlreadyEndedException;
import gamedomain.MyGameState;
import java.util.Optional;
import ki.StrategyController;
import mvc.model.GameMapModel;
import netz.ClientNetworkConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameRoundRunner {
	private final MyGameState gameState;
	private final ClientNetworkConverter converter;
	private final StrategyController strategy;
	private final GameMapModel gameMapModel;
	private static Logger logger = LoggerFactory.getLogger(GameRoundRunner.class);

	public GameRoundRunner(ClientNetworkConverter converter, MyGameState gameState, StrategyController strategy,
			GameMapModel gameMapModel) {
		this.gameState = gameState;
		this.converter = converter;
		this.strategy = strategy;
		this.gameMapModel = gameMapModel;
	}

	public void run() throws InterruptedException {

		while (converter.waitForMyTurn()) {
			
			Optional<Direction> nextMove = prepareAndDecideNextMove();
			try {
				this.converter.sendMove((Direction) nextMove.get());
			} catch (IllegalArgumentException var3) {
				logger.error("Move cannot be null!");
				continue;
			} catch (GameAlreadyEndedException exception) {
				logger.error(exception.getLocalizedMessage());
				break;
			}
		}

		converter.updateMyGameState(gameState);
		gameMapModel.setMap(gameState.getGameMap());

	}
	
	private Optional<Direction> prepareAndDecideNextMove() {
		logger.info("Move successfully sent to server!");
		converter.updateMyGameState(gameState);
		gameState.nextTurn();
		gameState.getGameMap().markVisited(gameState.getPlayerPos());

		gameMapModel.setMap(gameState.getGameMap());
		logger.info("[My Turn]: {}", gameState.getTurn());
		logger.info("[Mode]: {}", gameState.getSearchMode());
		
		return this.strategy.decideNextMove(this.gameState);
	}
}
