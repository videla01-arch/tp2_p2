package simulator.view;

import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;

import simulator.control.Controller;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

import java.util.List;

class StatusBar extends JPanel implements EcoSysObserver {

    private JLabel timeLabel;
    private JLabel animalsLabel;
    private JLabel dimensionsLabel;
    private Controller ctrl;

    StatusBar(Controller ctrl) {
        this.ctrl = ctrl;
        initGUI();
        ctrl.addObserver(this);
    }

    private void initGUI() {
        this.setLayout(new FlowLayout(FlowLayout.LEFT));
        this.setBorder(BorderFactory.createBevelBorder(1));//borde en relieve

        timeLabel = new JLabel("Time: 0.000");
        this.add(timeLabel);
        this.add(createSeparator());

        animalsLabel = new JLabel("Animals: 0");
        this.add(animalsLabel);
        this.add(createSeparator());

        dimensionsLabel = new JLabel("Dimension: 0x0 0x0");
        this.add(dimensionsLabel);
    }


    private JSeparator createSeparator() {
        JSeparator s = new JSeparator(JSeparator.VERTICAL);
        s.setPreferredSize(new Dimension(10, 20));
        return s;
    }

    private void updateInfo(double time, MapInfo map, List<AnimalInfo> animals) {
        int numAnimals = animals.size();
        int width = map.getWidth();
        int height = map.getHeight();
        int cols = map.getCols();
        int rows = map.getRows();
        timeLabel.setText(String.format("Time: %.3f", time));//formateo con tres decimales
        animalsLabel.setText("Total Animals: " + numAnimals);
        dimensionsLabel.setText(String.format("Dimension: %dx%d %dx%d", width, height, cols, rows));
    }

    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        updateInfo(time, map, animals);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        updateInfo(time, map, animals);
    }

    @Override
    public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
        updateInfo(time, map, animals);
    }

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {}

    @Override
    public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
        updateInfo(time, map, animals);
    }
}