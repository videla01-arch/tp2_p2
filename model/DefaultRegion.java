package simulator.model;

public class DefaultRegion extends Region {

	
	final static double FOOD_EAT_RATE_HERBS = 60.0;
	final static double FOOD_SHORTAGE_TH_HERBS = 5.0;
	final static double FOOD_SHORTAGE_EXP_HERBS = 2.0;
	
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
			return FOOD_EAT_RATE_HERBS * Math.exp(-Math.max(0, n - FOOD_SHORTAGE_TH_HERBS) * FOOD_SHORTAGE_EXP_HERBS) * dt;
		}

	}

	@Override
	public void update(double dt) {
		// TODO Auto-generated method stub

	}

	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return "DefaultRegion";
	}
	
	

}
