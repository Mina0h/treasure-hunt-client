package playertInfo;

public record FirstName(String firstName) {
	public FirstName {
		if (firstName.isBlank() || firstName == null) {
			throw new IllegalArgumentException("First name cannot be null!");
		}
	}
}
