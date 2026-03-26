package mvc.data;

public interface MapValidationObservable {
	void addObserver(MapValidationObserver o);
	void removeObserver(MapValidationObserver o);
	void notifyObservers(String message);
}
