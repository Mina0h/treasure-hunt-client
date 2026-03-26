package data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Coordinate {
	private final int x;
	private final int y;

	private static Logger logger = LoggerFactory.getLogger(Coordinate.class);

	public Coordinate(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
	}

	public List<Coordinate> getNeighbors(int width, int height) {
		List<Coordinate> neighbors = new ArrayList<>();

		int startPosX = Math.max(0, x - 1);
		int endPosX = Math.min(width - 1, x + 1);
		int startPosY = Math.max(0, y - 1);
		int endPosY = Math.min(height - 1, y + 1);

		for (int r = startPosX; r <= endPosX; r++) {
			for (int c = startPosY; c <= endPosY; c++) {
				if (r == x && c == y) {
					continue;
				}
				neighbors.add(new Coordinate(r, c));
			}
		}

		return Collections.unmodifiableList(neighbors);
	}

	public List<Coordinate> getStraightNeighbors(int width, int height) {
		List<Coordinate> neighbors = new ArrayList<>();

		if (x > 0)
			neighbors.add(new Coordinate(x - 1, y)); // LEFT
		if (x < width - 1)
			neighbors.add(new Coordinate(x + 1, y)); // RIGHT
		if (y > 0)
			neighbors.add(new Coordinate(x, y - 1)); // UP
		if (y < height - 1)
			neighbors.add(new Coordinate(x, y + 1)); // DOWN

		return Collections.unmodifiableList(neighbors);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		Coordinate other = (Coordinate) obj;
		return this.x == other.x && this.y == other.y;
	}

	@Override
	public int hashCode() {
		return 31 * x + y;
	}

	public int distanceTo(Coordinate coord) {
		return Math.abs(this.x - coord.getX()) + Math.abs(this.y - coord.getY());
	}

	@Override
	public String toString() {
		return "(" + x + "," + y + ")";
	}

	public Direction getDirectionTo(Coordinate target) {
		int dx = target.getX() - this.x;
		int dy = target.getY() - this.y;

		if (dx == -1 && dy == 0)
			return Direction.LEFT;
		if (dx == 1 && dy == 0)
			return Direction.RIGHT;
		if (dx == 0 && dy == -1)
			return Direction.UP;
		if (dx == 0 && dy == 1)
			return Direction.DOWN;

		logger.info("Invalid getDirectionTo: From (" + x + "," + y + ") → To (" + target.getX() + "," + target.getY()
				+ ")");
		throw new IllegalArgumentException("Invalid move!");
	}

	public Coordinate getNextPos(Direction move) {
		int nextX = this.getX();
		int nextY = this.getY();

		switch (move) {
		case UP -> nextY -= 1;
		case DOWN -> nextY += 1;
		case LEFT -> nextX -= 1;
		case RIGHT -> nextX += 1;
		}
		return new Coordinate(nextX, nextY);
	}

}
