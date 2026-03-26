package netz.adaptor;

import data.Direction;
import messagesbase.messagesfromclient.EMove;

public class DirectionConverter {
	public EMove directionToEMove(Direction dir) {
		switch(dir) {
			case UP:
				return EMove.Up;
			case DOWN:
				return EMove.Down;
			case RIGHT:
				return EMove.Right;
			case LEFT:
				return EMove.Left;
		}
		return null;
	}
}
