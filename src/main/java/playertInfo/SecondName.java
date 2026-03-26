package playertInfo;

public record SecondName(String secondName) {
	public SecondName {
		if (secondName.isBlank() || secondName == null) {
			throw new IllegalArgumentException("Second name cannot be null!");
		}
	}
}
