package simulator.model;

import simulator.misc.Utils;

public class DynamicSupplyRegion extends Region {

	private double food;
	private double factor;
	final static double FOOD_EAT_RATE_HERBS = 60.0;
	final static double FOOD_SHORTAGE_TH_HERBS = 5.0;
	final static double FOOD_SHORTAGE_EXP_HERBS = 2.0;
	final static double INIT_FOOD = 100.0;
	final static double FACTOR = 2.0;

	public DynamicSupplyRegion(double ini, double fc) {
		if (ini <= 0) {
			throw new IllegalArgumentException("La comida inicial debe ser positiva");
		}
		if (fc < 0) {
			throw new IllegalArgumentException("El factor de crecimiento no puede ser negativo");
		}
		this.food = ini;
		this.factor = fc;
	}

	@Override
	public double getfood(AnimalInfo a, double dt) {
		// TODO Auto-generated method stub
		if (a.getDiet() == Diet.CARNIVORE)
			return 0.0;
		else {
			int n = 0;
			for (Animal aux : animales) {
				if (aux.getDiet() == Diet.HERBIVORE) {
					n++;
				}
			}
			double ret = Math.min(food, FOOD_EAT_RATE_HERBS * Math.exp(-Math.max(0, n - FOOD_SHORTAGE_TH_HERBS) * FOOD_SHORTAGE_EXP_HERBS) * dt);
			food -= ret;
			return ret;
		}
	}

	@Override
	public void update(double dt) {
		// TODO Auto-generated method stub
		if (Utils.RAND.nextDouble() < 0.5) {
			food += dt * factor;
		}
	}

	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return "DynamicSupplyRegion";
	}

}
