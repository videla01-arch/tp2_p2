package simulator.factories;

import org.json.JSONObject;

public abstract class Builder<T> {
	private String typeTag;
	private String desc;

	public Builder(String typeTag, String desc) {
		if (typeTag == null || desc == null)
			throw new IllegalArgumentException("El tipo o la descripcion no pueden estar vacios");
		this.typeTag = typeTag;
		this.desc = desc;
	}

	public String getTypeTag() {
		return typeTag;
	}

	public JSONObject getInfo() {
		JSONObject info = new JSONObject();
		info.put("type", typeTag);
		info.put("desc", desc);
		JSONObject data = new JSONObject();
		fillInData(data);
		info.put("data", data);
		return info;
	}

	protected void fillInData(JSONObject o) {
		
	}

	@Override
	public String toString() {
		return desc;
	}

	protected abstract T createInstance(JSONObject data);
}