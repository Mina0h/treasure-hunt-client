package mvc.data;

public interface MyObservable<T> {
	void addObserver(MyObserver<T> o);
	void notifyObservers(T data);
	void removeObserver(MyObserver<T> o);
}
