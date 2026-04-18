package simulator.model;

import org.json.JSONObject;
import org.json.JSONArray;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Region implements Entity, FoodSupplier, RegionInfo {

	protected List<Animal> animales;

	public Region() {
		animales = new ArrayList<>();
	}

	@Override
	public abstract double getfood(AnimalInfo a, double dt);
	
	

	@Override
	public abstract void update(double dt);
	// TODO Auto-generated method stub

	public abstract String toString();
	
	final void addAnimal(Animal a) {
		animales.add(a);
	}

	final void removeAnimal(Animal a) {
		animales.remove(a);
	}

	final List<Animal> getAnimals() {
		return Collections.unmodifiableList(animales);
	}

	public JSONObject asJSON() {
		JSONObject json = new JSONObject();
		JSONArray animalsArray = new JSONArray();
		for (Animal a : animales) {
			animalsArray.put(a.asJSON());
		}
		json.put("animals", animalsArray);
		return json;
	}
	
	public List<AnimalInfo> getAnimalsInfo() {
	    return new ArrayList<>(animales); 
	}

}
