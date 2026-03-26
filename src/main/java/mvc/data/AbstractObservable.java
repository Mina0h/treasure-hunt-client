package mvc.data;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractObservable<T> implements MyObservable<T> {
	private final List<MyObserver<T>> allObservers = new ArrayList<>();
	
	@Override
	public void addObserver(MyObserver<T> o) {
		allObservers.add(o);
	}
	
	@Override
	public void notifyObservers(T data) {
		allObservers.forEach(observer -> observer.update(data));
	}
	
	@Override
	public void removeObserver(MyObserver<T> o) {
		allObservers.remove(o);
	}
}
