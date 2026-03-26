package playertInfo;

public record PlayerRegisterInfo(FirstName firstName, SecondName secondName, UId uId) {
	public PlayerRegisterInfo {
		if (firstName == null || secondName == null || uId == null) {
			throw new IllegalArgumentException("First name, Second name and uId cannot be null!");
		}
	}
}
