package simulator.control;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.Simulator;
import simulator.view.SimpleObjectViewer;

public class Controller {
	private Simulator sim;

	public Controller(Simulator sim) {
		this.sim = sim;
	}
	private void loadDataRegion(JSONObject data) {
		JSONArray regionsArray = data.getJSONArray("regions");
		for (int i = 0; i < regionsArray.length(); i++) {
			JSONObject aux = regionsArray.getJSONObject(i);
			JSONArray rowR = aux.getJSONArray("row");
			int r1 = rowR.getInt(0);
			int r2 = rowR.getInt(1);
			JSONArray colR = aux.getJSONArray("col");
			int c1 = colR.getInt(0);
			int c2 = colR.getInt(1);
			JSONObject spec = aux.getJSONObject("spec");
			for (int row = r1; row <= r2; row++) {
				for (int col = c1; col <= c2; col++) {
					sim.setRegion(row, col, spec);
				}
			}
		}
	}

	public void loadData(JSONObject data) {
		if (data.has("regions")) {
			loadDataRegion(data);
		}

		JSONArray animalsArray = data.getJSONArray("animals");
		for (int i = 0; i < animalsArray.length(); i++) {
			JSONObject aux = animalsArray.getJSONObject(i);
			int amount = aux.getInt("amount");
			JSONObject spec = aux.getJSONObject("spec");
			for (int j = 0; j < amount; j++) {
				sim.addAnimal(spec);
			}
		}
	}

	private List<SimpleObjectViewer.ObjInfo> toAnimalsInfo(List<? extends AnimalInfo> animals) {
		List<SimpleObjectViewer.ObjInfo> ol = new ArrayList<>(animals.size());
		for (AnimalInfo a : animals) {
			ol.add(new SimpleObjectViewer.ObjInfo(a.getGeneticCode(), (int) a.getPosition().getX(),
					(int) a.getPosition().getY(), (int) Math.round(a.getAge()) + 2));
		}
		return ol;
	}

	public void run(double t, double dt, boolean sv, OutputStream out) {
		PrintStream p = new PrintStream(out);
		JSONObject ini = sim.asJSON();
		SimpleObjectViewer view = null;
		if (sv) {
			MapInfo m = sim.getMapInfo();
			view = new SimpleObjectViewer("[ECOSYSTEM]", m.getWidth(), m.getHeight(), m.getCols(), m.getRows());
			view.update(toAnimalsInfo(sim.getAnimals()), sim.getTime(), dt);
		}
		while (sim.getTime() <= t) {
			sim.advance(dt);
			if (sv) {
				view.update(toAnimalsInfo(sim.getAnimals()), sim.getTime(), dt);
			}
		}
		if (sv) {
			view.close();
		}
		JSONObject fin = sim.asJSON();
		JSONObject output = new JSONObject();
		output.put("in", ini);
		output.put("out", fin);
		p.println(output.toString());
	}
	
	public void reset(int cols, int rows, int width, int height) {
		sim.reset(cols, rows, width, height);
	}
	public void setRegions(JSONObject rs) {
		loadDataRegion(rs);
	}
	public void advance(double dt) {
		sim.advance(dt);
	}
	public void addObserver(EcoSysObserver o) {
		sim.addObserver(o);
	}
	public void removeObserver(EcoSysObserver o) {
		sim.removeObserver(o);
	}
}
