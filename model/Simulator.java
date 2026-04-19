package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONObject;

import simulator.factories.Factory;

public class Simulator implements JSONable, Observable<EcoSysObserver> {

	private Factory<Animal> animalsFactory;
	private Factory<Region> regionsFactory;
	private RegionManager regionManager;
	private List<Animal> animals;
	private List<EcoSysObserver> observers;//lista de observers(objetos que quieren recibir notificaciones al haber cambios en la simulacion) 
	private double time;

	public Simulator(int cols, int rows, int width, int height, Factory<Animal> animalsFactory,
			Factory<Region> regionsFactory) {
		this.animalsFactory = animalsFactory;
		this.regionsFactory = regionsFactory;
		this.animals = new ArrayList<>();
		this.observers = new ArrayList<>();
		this.time = 0.0;
		this.regionManager = new RegionManager(cols, rows, width, height);
	}

	private void setRegion(int row, int col, Region r) {
		regionManager.setRegion(row, col, r);
		notifyOnSetRegion(row,col,r);
	}

	public void setRegion(int row, int col, JSONObject rJson) {
		Region r = regionsFactory.createInstance(rJson);
		setRegion(row, col, r);
	}

	private void addAnimal(Animal a) {
		animals.add(a);
		regionManager.registerAnimal(a);
		 notifyAnimalAdded(a);
	}

	public void addAnimal(JSONObject aJson) {
		Animal a = animalsFactory.createInstance(aJson);
		addAnimal(a);
	}

	public MapInfo getMapInfo() {
		return regionManager;
	}

	public List<? extends AnimalInfo> getAnimals() {
		return Collections.unmodifiableList(animals);
	}

	public double getTime() {
		return time;
	}

	public void advance(double dt) {
		time += dt;
		List<Animal> muertos = new ArrayList<>();
		for (Animal a : animals) {

			if (a.getState() == State.DEAD) {

				muertos.add(a);

			}

		}
		for (Animal a : muertos) {
			animals.remove(a);
			regionManager.unregisterAnimal(a);
		}
		for (Animal a : animals) {
			a.update(dt);
			regionManager.updateAnimalRegion(a);
		}

		regionManager.updateAllRegions(dt);
		List<Animal> bebes = new ArrayList<>();
		for (Animal a : animals) {
			if (a.isPregnant()) {
				bebes.add(a.deliverBaby());
			}
		}
		for (Animal bebe : bebes) {
			addAnimal(bebe);
		}
		notifyOnAdvance(dt);

	}

	public JSONObject asJSON() {
		JSONObject json = new JSONObject();
		json.put("time", time);
		json.put("state", regionManager.asJSON());
		return json;
	}
	
	public void reset(int cols, int rows, int width, int height) { //creamos nueva lista de animales, el tiempo a cero, nueva regionmngr y notificamos del reset
		this.animals = new ArrayList<>();
		this.time = 0.0;
		this.regionManager = new RegionManager(cols, rows, width, height);
		notifyOnReset();
	
	}
	
	public void addObserver(EcoSysObserver o) {//añadimos oberver si no existe ya y lo notificamos
		if(!observers.contains(o)) {
			
			observers.add(o);
		
			o.onRegister(time, regionManager, new ArrayList<>(animals));
		}
	}
	
	public void removeObserver(EcoSysObserver o) {
		observers.remove(o);
	}
	private void notifyOnAdvance(double dt) {
		  List<AnimalInfo> animals = new ArrayList<>(this.animals);
		  for(EcoSysObserver o : observers) {
			  o.onAdvance(time, regionManager, animals, dt);
		  }
	}
	
	private void notifyOnReset() {
		  List<AnimalInfo> animals = new ArrayList<>(this.animals);
		  for(EcoSysObserver o : observers) {
			  o.onReset(time, regionManager, animals);
		  }
	}
	private void notifyOnSetRegion(int row, int col, RegionInfo r) {
		  for(EcoSysObserver o : observers) {
			  o.onRegionSet(row, col,regionManager,r);
		  }
	}
	private void notifyAnimalAdded(Animal a) {
	    List<AnimalInfo> animals = new ArrayList<>(this.animals);
	    for (EcoSysObserver o : observers) {
	        o.onAnimalAdded(time, regionManager, animals, a);
	    }
	}
	
}
