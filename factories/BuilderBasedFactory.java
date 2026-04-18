package simulator.factories;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;

public class BuilderBasedFactory<T> implements Factory<T> {
	private Map<String, Builder<T>> builders;
	private List<JSONObject> buildersInfo;

	public BuilderBasedFactory() {
		// Create a HashMap for builders, and a LinkedList buildersInfo
		// …
		builders = new HashMap<>();
		buildersInfo = new ArrayList<>();
	}

	public BuilderBasedFactory(List<Builder<T>> builders) {
		this();
		for (Builder<T> b : builders) {
			addBuilder(b);
		}
		// call addBuilder(b) for each builder b in builder
		// …
	}

	public void addBuilder(Builder<T> b) {
		// add an entry "b.getTypeTag() |−> b" to builders.
		// ...
		builders.put(b.getTypeTag(), b);
		// add b.getInfo() to buildersInfo
		// ...
		buildersInfo.add(b.getInfo());
	}

	@Override
	public T createInstance(JSONObject info) {
		if (info == null) {
			throw new IllegalArgumentException("’info’ cannot be null");
		}

		// Look for a builder with a tag equals to info.getString("type"), in the
		// map _builder, and call its createInstance method and return the result
		// if it is not null. The value you pass to createInstance is the following
		// because 'data' is optional:
		//
		// info.has("data") ? info.getJSONObject("data") : new JSONObject()
		// …

		Builder<T> b = builders.get(info.getString("type"));
		if (b != null) {
			T ret = b.createInstance(info.has("data") ? info.getJSONObject("data") : new JSONObject());
			if (ret != null)
				return ret;
			else
				throw new IllegalArgumentException("Unrecognized ‘info’:" + info.toString());
		} else
			throw new IllegalArgumentException("Unrecognized ‘info’:" + info.toString());

		// If no builder is found or the result is null ...

	}

	@Override
	public List<JSONObject> getInfo() {
		return Collections.unmodifiableList(buildersInfo);
	}

}
