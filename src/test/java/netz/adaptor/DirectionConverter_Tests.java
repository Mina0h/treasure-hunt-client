package netz.adaptor;

import java.text.MessageFormat;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import data.Direction;
import messagesbase.messagesfromclient.EMove;

public class DirectionConverter_Tests {
	private DirectionConverter directionConverter = null;

	@ParameterizedTest
	@CsvSource({ "UP, Up", "DOWN, Down", "LEFT, Left", "RIGHT, Right" })
	void direction_To_EMove_Should_Match(Direction internDirection, EMove networkDirection) {

		directionConverter = new DirectionConverter();

		EMove actualDirection = directionConverter.directionToEMove(internDirection);

		Assertions.assertEquals(networkDirection, actualDirection, MessageFormat.format(
				"Expected intern Terrain : {0} , Actual intern Terrain : {1}", networkDirection, actualDirection));
	}
}
