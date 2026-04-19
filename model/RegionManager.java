package simulator.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

import org.json.JSONArray;
import org.json.JSONObject;

public class RegionManager implements AnimalMapView {

	private int cols;
	private int rows;
	private int width;
	private int height;
	private int regionWidth;
	private int regionHeight;
	private Region[][] regions;
	private Map<Animal, Region> animalRegion;

	public RegionManager(int cols, int rows, int width, int height) {
		this.cols = cols;
		this.rows = rows;
		this.width = width;
		this.height = height;
		this.regionWidth = width / cols;
		this.regionHeight = height / rows;
		this.regions = new Region[rows][cols];
		for (int i = 0; i < rows; i++)
			for (int j = 0; j < cols; j++)
				this.regions[i][j] = new DefaultRegion();
		this.animalRegion = new HashMap<>();
	}

	@Override
	public int getCols() {
		// TODO Auto-generated method stub
		return cols;
	}

	@Override
	public int getRows() {
		// TODO Auto-generated method stub
		return rows;
	}

	@Override
	public int getWidth() {
		// TODO Auto-generated method stub
		return width;
	}

	@Override
	public int getHeight() {
		// TODO Auto-generated method stub
		return height;
	}

	@Override
	public int getRegionWidth() {
		// TODO Auto-generated method stub
		return regionWidth;
	}

	@Override
	public int getRegionHeight() {
		// TODO Auto-generated method stub
		return regionHeight;
	}

	public void setRegion(int row, int col, Region r) {
		Region oldRegion = regions[row][col];
		List<Animal> animales = oldRegion.getAnimals();
		regions[row][col] = r;
		for (Animal a : animales) {
			r.addAnimal(a);
			animalRegion.put(a, r);
		}
	}

	public void registerAnimal(Animal a) {
		a.init(this);
		int col = (int) (a.getPosition().getX() / regionWidth);
		int row = (int) (a.getPosition().getY() / regionHeight);
		regions[row][col].addAnimal(a);
		animalRegion.put(a, regions[row][col]);

	}

	public void unregisterAnimal(Animal a) {
		animalRegion.get(a).removeAnimal(a);
		animalRegion.remove(a);

	}

	public void updateAnimalRegion(Animal a) {
		int col = (int) (a.getPosition().getX() / regionWidth);
		int row = (int) (a.getPosition().getY() / regionHeight);
		  col = Math.max(0, Math.min(cols - 1, col));
		    row = Math.max(0, Math.min(rows - 1, row));
		if (animalRegion.get(a) != regions[row][col]) {
			regions[row][col].addAnimal(a);
			animalRegion.get(a).removeAnimal(a);
			animalRegion.put(a, regions[row][col]);
		}
	}

	public void updateAllRegions(double dt) {
		for (Region[] fila : regions) {
			for (Region r : fila) {
				r.update(dt);
			}
		}
	}

	@Override
	public double getfood(AnimalInfo a, double dt) {
		// TODO Auto-generated method stub
		if (animalRegion.get(a) == null)
			throw new IllegalStateException("Animal no registrado en ninguna region");
		return animalRegion.get(a).getfood(a, dt);

	}

	@Override
	public List<Animal> getAnimalsInRange(Animal e, Predicate<Animal> filter) {
		// TODO Auto-generated method stub
		List<Animal> sol = new ArrayList<>();
		// reducimos la zona de busqueda a las posibles regiones que estan en vision del
		// animal por eficiencia
		double x_max = (e.getPosition().getX() + e.getSightRange());
		double x_min = (e.getPosition().getX() - e.getSightRange());
		double y_max = (e.getPosition().getY() + e.getSightRange());
		double y_min = (e.getPosition().getY() - e.getSightRange());

		int col_min = (int) (x_min / regionWidth);
		int col_max = (int) (x_max / regionWidth);
		int row_min = (int) (y_min / regionHeight);
		int row_max = (int) (y_max / regionHeight);

		col_min = Math.max(0, col_min);
		col_max = Math.min(cols - 1, col_max);
		row_min = Math.max(0, row_min);
		row_max = Math.min(rows - 1, row_max);

		// comprobamos realmente si estan en su campo de vision

		for (int i = row_min; i <= row_max; i++) {
			for (int j = col_min; j <= col_max; j++) {

				for (Animal a : regions[i][j].getAnimals()) {
					if (a != e && e.getPosition().distanceTo(a.getPosition()) <= e.getSightRange() && filter.test(a)) {
						sol.add(a);
					}
				}
			}
		}
		return sol;
	}

	public JSONObject asJSON() {
		JSONObject json = new JSONObject();
		JSONArray regionsArray = new JSONArray();

		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				JSONObject regionObj = new JSONObject();
				regionObj.put("row", i);
				regionObj.put("col", j);
				regionObj.put("data", regions[i][j].asJSON());
				regionsArray.put(regionObj);
			}
		}

		json.put("regions", regionsArray);
		return json;
	}
	@Override
    public Iterator<MapInfo.RegionData> iterator() {
        return new RegionIterator();
    }
	
	private class RegionIterator implements Iterator<MapInfo.RegionData>{ //usamos el iterador para acceder a las regiones desde la gui
		private int col=0;
		private int row=0;
		
		@Override
		public boolean hasNext() {
			// TODO Auto-generated method stub
			return row<rows;
		}
		@Override
		public RegionData next() {
			// TODO Auto-generated method stub
			if(!hasNext())throw new NoSuchElementException();
			MapInfo.RegionData data = new MapInfo.RegionData(row,col,regions[row][col]);
			col++;//recorremos por filas
			if(col>=cols) {
				col=0;
				row++;
			}
			return data;
		}
		
	}
	
	
}
