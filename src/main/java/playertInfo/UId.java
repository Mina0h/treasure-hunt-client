package playertInfo;

public record UId(String uId) {
	public UId {
		if(uId.isBlank() || uId == null) {
			throw new IllegalArgumentException("UId cannot be null!");
		}
	}
}
