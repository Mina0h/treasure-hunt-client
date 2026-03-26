package mvc.view;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import mvc.data.MapValidationObserver;

public class MapValidationView implements MapValidationObserver{
	private static Logger logger = LoggerFactory.getLogger(MapValidationView.class);

	@Override
	public void onValidationError(String message) {
		logger.error("[Map Validation Error]: " + message);
	}
	
	public String getErrorMessage(String message) {
		return "[Map Validation Error]: " + message;
	}
}
