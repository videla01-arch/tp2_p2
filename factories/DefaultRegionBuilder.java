package simulator.factories;

import org.json.JSONObject;

import simulator.model.DefaultRegion;
import simulator.model.Region;

public class DefaultRegionBuilder extends Builder<Region> {

	public DefaultRegionBuilder() {
		super("default", "Default region");
		// TODO Auto-generated constructor stub
	}

	@Override
	protected Region createInstance(JSONObject data) {
		// TODO Auto-generated method stub
		return new DefaultRegion();
	}
	@Override
	protected void fillInData(JSONObject data) {} 
	   

}
