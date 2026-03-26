package exception;

public class PathNotExistException extends RuntimeException {
	public PathNotExistException() {
		super("No path to follow");
	}
}
