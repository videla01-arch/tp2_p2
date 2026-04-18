package simulator.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.table.AbstractTableModel;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.Diet;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

class RegionsTableModel extends AbstractTableModel implements EcoSysObserver {

    //fila, columna y descripcion de cada region
    private List<Integer> rows;
    private List<Integer> cols;
    private List<String> descs;

    private Map<String, Map<Diet, Integer>> counters;
    // guardamos la ultima lista de animales para usarla en onRegionSet 
    private List<AnimalInfo> lastAnimals;

    RegionsTableModel(Controller ctrl) {
        rows = new ArrayList<>();
        cols = new ArrayList<>();
        descs = new ArrayList<>();
        counters = new HashMap<>();
        ctrl.addObserver(this);   
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return 3 + Diet.values().length;
    }

    @Override
    public String getColumnName(int column) {
        switch (column) {
            case 0: return "Row";
            case 1: return "Col";
            case 2: return "Desc.";
            default: return Diet.values()[column - 3].toString();
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        switch (columnIndex) {
            case 0: return rows.get(rowIndex);
            case 1: return cols.get(rowIndex);
            case 2: return descs.get(rowIndex);
            default:
                String key = rows.get(rowIndex) + "," + cols.get(rowIndex);
                Diet d = Diet.values()[columnIndex - 3];
                // getOrDefault evita null pointer si la region o dieta no existen
                return counters.getOrDefault(key, new HashMap<>()).getOrDefault(d, 0);
        }
    }

    // actualiza los datos a partir del mapa actual y la lista de animales
    private void update(MapInfo map, List<AnimalInfo> animals) {
        if (map == null) return;
        this.lastAnimals = animals;   // guardamos para onRegionSet

        // reiniciamos estructuras para recalcular desde cero
        rows.clear();
        cols.clear();
        descs.clear();
        counters.clear();

        // recorremos todas las regiones usando el iterador de mapinfo
        for (MapInfo.RegionData rd : map) {
            rows.add(rd.row());
            cols.add(rd.col());
            descs.add(rd.r().toString());   // usa el toString de la region
            String key = rd.row() + "," + rd.col();
            // inicializamos contadores a 0 para esta region
            Map<Diet, Integer> dietMap = new HashMap<>();
            for (Diet d : Diet.values()) {
                dietMap.put(d, 0);
            }
            counters.put(key, dietMap);
        }

        // contar animales por region y dieta
        for (AnimalInfo a : animals) {
            // calculamos la region del animal a partir de su posicion absoluta
            int col = (int) (a.getPosition().getX() / map.getRegionWidth());
            int row = (int) (a.getPosition().getY() / map.getRegionHeight());
            // ajustamos limites 
            col = Math.max(0, Math.min(map.getCols() - 1, col));
            row = Math.max(0, Math.min(map.getRows() - 1, row));
            String key = row + "," + col;
            Diet diet = a.getDiet();
            // incrementamos el contador de la dieta para esa region
            if (counters.containsKey(key)) {
                Map<Diet, Integer> dietMap = counters.get(key);
                dietMap.put(diet, dietMap.get(diet) + 1);
            }
        }

        fireTableDataChanged();  
    }


    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        update(map, animals);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        update(map, animals);
    }

    @Override
    public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
        update(map, animals);
    }

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
        // onRegionSet no recibe la lista de animales usamos la ultima conocida si existe
        if (lastAnimals != null) {
            update(map, lastAnimals);
        }
    }

    @Override
    public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
        update(map, animals);
    }
}