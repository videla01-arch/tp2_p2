package simulator.model;

import java.util.List;

public class SelectYoungest implements SelectionStrategy {

	@Override
	public Animal select(Animal a, List<Animal> as) {
		if (as.isEmpty()) {
			return null;
		}

		Animal youngest = as.get(0);
		double min = youngest.getAge();

		for (int i = 1; i < as.size(); i++) {
			Animal current = as.get(i);
			if (current.getAge() < min) {
				min = current.getAge();
				youngest = current;
			}
		}

		return youngest;
	}
}