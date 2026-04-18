package simulator.factories;

import org.json.JSONObject;

import simulator.model.DynamicSupplyRegion;
import simulator.model.Region;

public class DynamicSupplyRegionBuilder extends Builder<Region> {
	
	final static double FOOD_EAT_RATE_HERBS = 60.0;
	final static double FOOD_SHORTAGE_TH_HERBS = 5.0;
	final static double FOOD_SHORTAGE_EXP_HERBS = 2.0;
	final static double INIT_FOOD = 1000.0;
	final static double FACTOR = 2.0;

	public DynamicSupplyRegionBuilder() {
		super("dynamic", "Dynamic supply region");
	}

	@Override
	protected Region createInstance(JSONObject data) {
		// TODO Auto-generated method stub
		double factor = FACTOR;
		if (data.has("factor"))
			factor = data.getDouble("factor");
		if (factor < 0) {
			throw new IllegalArgumentException("Factor no puede ser negativo");
		}
		double food = INIT_FOOD;
		if (data.has("food"))
			food = data.getDouble("food");
		if (food <= 0) {
			throw new IllegalArgumentException("Food debe ser positivo");
		}

		return new DynamicSupplyRegion(food, factor);
	}
	@Override
	protected void fillInData(JSONObject data) {
	    data.put("factor", "food increase factor (optional, default 2.0)");
	    data.put("food", "initial amount of food (optional, default 100.0)");
	}
}
