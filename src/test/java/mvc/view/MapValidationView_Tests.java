package mvc.view;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MapValidationView_Tests {
	@Test
    void check_errorMessageFormat_isCorrect () {
        MapValidationView view = new MapValidationView();
        String message = "Error Message";
        String expectedMessage = "[Map Validation Error]: Error Message";
        
        Assertions.assertEquals(expectedMessage, view.getErrorMessage(message));
    }
}
