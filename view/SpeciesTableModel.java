package simulator.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;
import simulator.model.State;

class SpeciesTableModel extends AbstractTableModel implements EcoSysObserver {

  // TODO definir atributos necesarios
	private List<String> geneticCodes;          // lista de especies (una por fila)
	private Map<String, Map<State, Integer>> counters;  // [especie][estado] = contador

	SpeciesTableModel(Controller ctrl) {
	    geneticCodes = new ArrayList<>();
	    counters = new HashMap<>();
	    ctrl.addObserver(this);   // registro como observador para recibir eventos
	}
  // TODO el resto de métodos van aquí …

  @Override
  public int getRowCount() {
	// TODO Auto-generated method stub
	return geneticCodes.size();
  }

  @Override
  public int getColumnCount() {
	// TODO Auto-generated method stub
	return 1+State.values().length;
  }

  @Override
  public Object getValueAt(int rowIndex, int columnIndex) {
	// TODO Auto-generated method stub
	if(columnIndex==0) {
		return geneticCodes.get(rowIndex);
	}else {
		return counters.get(geneticCodes.get(rowIndex)).get(State.values()[columnIndex-1]);
	}
  }

  @Override
  public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
	// TODO Auto-generated method stub
	  update(animals);
  }

  @Override
  public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
	// TODO Auto-generated method stub
	  update(animals);
  }

  @Override
  public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
	// TODO Auto-generated method stub
	  update(animals);
  }

  @Override
  public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
	// TODO Auto-generated method stub
	// no afecta a las especies, no hacemos nada
  }

  @Override
  public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
	// TODO Auto-generated method stub
	  update(animals);
  }
  
  private void update(List<AnimalInfo> animals) {
	    geneticCodes.clear();
	    counters.clear();
	    for (AnimalInfo a : animals) {
	        if (!counters.containsKey(a.getGeneticCode())) { //si no estaba lo añadimos 
	            geneticCodes.add(a.getGeneticCode());
	            Map<State, Integer> stateMap = new HashMap<>();
	            // inicializar contador de cada estado a 0 porque empezamos sin animales de esta especie
	            for (State s : State.values()) {
	                stateMap.put(s, 0);
	            }
	            counters.put(a.getGeneticCode(), stateMap);
	        }
	        
	        // incrementar contador del estado actual para este animal
	        Map<State, Integer> stateMap = counters.get(a.getGeneticCode());
	        stateMap.put(a.getState(), stateMap.get(a.getState()) + 1);
	    }
	    
	    fireTableDataChanged(); 
	}
  
  @Override
  public String getColumnName(int column) {
      if (column == 0) return "Species";
      return State.values()[column - 1].toString();
  }
}