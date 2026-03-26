package playertInfo;

public record GameId(String gameId) {
	public GameId {
		if (gameId.isBlank() || gameId == null) {
			throw new IllegalArgumentException("Game Id cannot be null!");
		}
	}
}
