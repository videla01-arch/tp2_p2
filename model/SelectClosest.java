package simulator.model;

import java.util.List;

public class SelectClosest implements SelectionStrategy {

	@Override
	public Animal select(Animal a, List<Animal> as) {
		if (as.isEmpty()) {
			return null;
		}
		Animal closest = as.get(0);
		double min = a.getPosition().distanceTo(closest.getPosition());

		for (int i = 1; i < as.size(); i++) {
			Animal current = as.get(i);
			double distance = a.getPosition().distanceTo(current.getPosition());
			if (distance < min) {
				min = distance;
				closest = current;
			}
		}

		return closest;
	}
}