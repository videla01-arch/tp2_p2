package simulator.model;

public interface Observable<T> { //define los metodos para añadir  o eliminar observers
	  void addObserver(T o);
	  void removeObserver(T o);
}