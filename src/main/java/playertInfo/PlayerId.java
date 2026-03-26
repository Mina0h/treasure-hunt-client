package playertInfo;

public record PlayerId(String playerId) {
	public PlayerId {
		if (playerId.isBlank() || playerId == null) {
			throw new IllegalArgumentException("Player Id cannot be null!");
		}
	}
}
