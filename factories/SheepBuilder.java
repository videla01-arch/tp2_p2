package simulator.factories;

import org.json.JSONObject;
import simulator.misc.Utils;
import simulator.misc.Vector2D;
import simulator.model.Animal;
import simulator.model.SelectFirst;
import simulator.model.SelectionStrategy;
import simulator.model.Sheep;

public class SheepBuilder extends Builder<Animal> {

	private Factory<SelectionStrategy> strategyFactory;

	public SheepBuilder(Factory<SelectionStrategy> strategyFactory) {
		super("sheep", "Sheep");
		this.strategyFactory = strategyFactory;
	}

	@Override
	protected Animal createInstance(JSONObject data) {
		SelectionStrategy mateStrategy;
		if (data.has("mate_strategy")) {
			mateStrategy = strategyFactory.createInstance(data.getJSONObject("mate_strategy"));
		} else {
			mateStrategy = new SelectFirst();
		}
		SelectionStrategy dangerStrategy;
		if (data.has("danger_strategy")) {
			dangerStrategy = strategyFactory.createInstance(data.getJSONObject("danger_strategy"));
		} else {
			dangerStrategy = new SelectFirst();
		}
		Vector2D pos = null;
		if (data.has("pos")) {
			JSONObject posData = data.getJSONObject("pos");
			if (!posData.has("x_range") || !posData.has("y_range")) {
				throw new IllegalArgumentException("Posicion debe tener x_range e y_range");
			}
			double x_min = posData.getJSONArray("x_range").getDouble(0);
			double x_max = posData.getJSONArray("x_range").getDouble(1);
			double y_min = posData.getJSONArray("y_range").getDouble(0);
			double y_max = posData.getJSONArray("y_range").getDouble(1);
			
			
			if (x_min >= x_max) {
				throw new IllegalArgumentException("x_range: min debe ser menor que max");
			}
			if (y_min >= y_max) {
				throw new IllegalArgumentException("y_range: min debe ser menor que max");
			}
			if (x_min < 0 || y_min < 0) {
				throw new IllegalArgumentException("El rango de posiciones no puede ser negativo");
			}
			double x = x_min + Utils.RAND.nextDouble() * (x_max - x_min);
			double y = y_min + Utils.RAND.nextDouble() * (y_max - y_min);
			pos = new Vector2D(x, y);
		}

		return new Sheep(mateStrategy, dangerStrategy, pos);
	}
}