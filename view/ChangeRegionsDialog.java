package simulator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import org.json.JSONObject;

import simulator.control.Controller;
import simulator.launcher.Main;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.MapInfo;
import simulator.model.RegionInfo;

class ChangeRegionsDialog extends JDialog implements EcoSysObserver {

    private DefaultComboBoxModel<String> regionsModel;
    private DefaultComboBoxModel<String> fromRowModel;
    private DefaultComboBoxModel<String> toRowModel;
    private DefaultComboBoxModel<String> fromColModel;
    private DefaultComboBoxModel<String> toColModel;

    private DefaultTableModel dataTableModel;
    private Controller ctrl;
    private List<JSONObject> regionsInfo;

    private String[] headers = { "Key", "Value", "Description" };
    private JTable paramsTable;
    private int status;
    private JComboBox<String> regionsCombo;   // para obtener el indice seleccionado

    ChangeRegionsDialog(Controller ctrl) {
        super((Frame) null, true);
        this.ctrl = ctrl;
        initGUI();
        ctrl.addObserver(this);      // registrar como observador
    }

    private void initGUI() {
        setTitle("Change Regions");
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        setContentPane(mainPanel);

        // panel de ayuda 
        JPanel helpPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        helpPanel.add(new JLabel("Select a region type, the rows/cols interval, and provide values for the parameters in the Value column (default values are used for parameters with no value)."));
        mainPanel.add(helpPanel);

        // panel de la tabla de parametros
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Parameters"));
        dataTableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;   // solo columna "Value" editable
            }
        };
        dataTableModel.setColumnIdentifiers(headers);
        paramsTable = new JTable(dataTableModel);
        tablePanel.add(new JScrollPane(paramsTable), BorderLayout.CENTER);
        mainPanel.add(tablePanel);

        // panel de seleccion de tipo de region y rangos
        JPanel selectionPanel = new JPanel();
        selectionPanel.setLayout(new BoxLayout(selectionPanel, BoxLayout.Y_AXIS));
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Region selection"));

        // combobox de tipo de region
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typePanel.add(new JLabel("Region type:"));
        regionsModel = new DefaultComboBoxModel<>();
        regionsCombo = new JComboBox<>(regionsModel);
        regionsCombo.addActionListener(e -> onRegionTypeSelected());
        typePanel.add(regionsCombo);
        selectionPanel.add(typePanel);

        // paneles de rangos
        JPanel rangesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        // from row
        rangesPanel.add(new JLabel("From row:"));
        fromRowModel = new DefaultComboBoxModel<>();
        rangesPanel.add(new JComboBox<>(fromRowModel));
        // to row
        rangesPanel.add(new JLabel("To row:"));
        toRowModel = new DefaultComboBoxModel<>();
        rangesPanel.add(new JComboBox<>(toRowModel));
        // from col
        rangesPanel.add(new JLabel("From col:"));
        fromColModel = new DefaultComboBoxModel<>();
        rangesPanel.add(new JComboBox<>(fromColModel));
        // to col
        rangesPanel.add(new JLabel("To col:"));
        toColModel = new DefaultComboBoxModel<>();
        rangesPanel.add(new JComboBox<>(toColModel));
        selectionPanel.add(rangesPanel);
        mainPanel.add(selectionPanel);

        // panel de botones OK y Cancel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> bttnOK());
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> {
            status = 0;
            setVisible(false);
        });
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel);

        // obtener informacion de regiones desde la factoria 
        regionsInfo = Main.regionsFactory.getInfo();
        // llenar el combobox de tipos con la descripcion de cada region
        for (JSONObject info : regionsInfo) {
            regionsModel.addElement(info.getString("desc"));
        }

        setPreferredSize(new Dimension(700, 400));
        pack();
        setResizable(false);
        setVisible(false);
    }

    // se llama cuando el usuario selecciona un tipo de region en el combobox
    private void onRegionTypeSelected() {
        int idx = regionsCombo.getSelectedIndex();
        if (idx < 0) return;
        JSONObject info = regionsInfo.get(idx);
        // obtener el objeto "data" (puede no existir)
        JSONObject data = info.has("data") ? info.getJSONObject("data") : new JSONObject();
        // limpiar modelo de tabla
        dataTableModel.setRowCount(0);
        // para cada clave del objeto data, añadir una fila
        for (String key : data.keySet()) {
            String description = data.getString(key);
            dataTableModel.addRow(new Object[]{key, "", description});
        }
    }

    // llamado al pulsar OK
    private void bttnOK() {
        try {
            // 1. obtener el tipo de region seleccionado
            int selectedIdx = regionsCombo.getSelectedIndex();
            if (selectedIdx < 0) throw new IllegalArgumentException("No region type selected");
            String regionType = regionsInfo.get(selectedIdx).getString("type");

            // 2. obtener rangos de filas y columnas
            int rowFrom = Integer.parseInt((String) fromRowModel.getSelectedItem());
            int rowTo   = Integer.parseInt((String) toRowModel.getSelectedItem());
            int colFrom = Integer.parseInt((String) fromColModel.getSelectedItem());
            int colTo   = Integer.parseInt((String) toColModel.getSelectedItem());

            // validar rangos
            if (rowFrom > rowTo || colFrom > colTo) {
                throw new IllegalArgumentException("Invalid range: 'from' must be <= 'to'");
            }

            // 3. construir objeto region_data con los valores de la tabla
            JSONObject regionData = new JSONObject();
            for (int i = 0; i < dataTableModel.getRowCount(); i++) {
                String key = (String) dataTableModel.getValueAt(i, 0);
                String value = (String) dataTableModel.getValueAt(i, 1);
                if (value != null && !value.trim().isEmpty()) {
                    // intentar convertir a numero si es posible
                    try {
                        double d = Double.parseDouble(value);
                        regionData.put(key, d);
                    } catch (NumberFormatException e) {
                        regionData.put(key, value);
                    }
                }
            }

            // 4. construir JSON final segun el enunciado
            JSONObject spec = new JSONObject();
            spec.put("type", regionType);
            if (regionData.length() > 0) {
                spec.put("data", regionData);
            }
            JSONObject regionEntry = new JSONObject();
            regionEntry.put("row", new int[]{rowFrom, rowTo});
            regionEntry.put("col", new int[]{colFrom, colTo});
            regionEntry.put("spec", spec);
            JSONObject root = new JSONObject();
            root.put("regions", new JSONObject[]{regionEntry});

            // 5. enviar al controlador
            ctrl.setRegions(root);
            status = 1;
            setVisible(false);
        } catch (Exception e) {
            ViewUtils.showErrorMsg(this, "Error changing regions: " + e.getMessage());
        }
    }

    // actualiza los combobox de coordenadas con los valores actuales del mapa
    private void updateRanges(MapInfo map) {
        if (map == null) return;
        fromRowModel.removeAllElements();
        toRowModel.removeAllElements();
        fromColModel.removeAllElements();
        toColModel.removeAllElements();

        for (int i = 0; i < map.getRows(); i++) {
            String s = String.valueOf(i);
            fromRowModel.addElement(s);
            toRowModel.addElement(s);
        }
        for (int i = 0; i < map.getCols(); i++) {
            String s = String.valueOf(i);
            fromColModel.addElement(s);
            toColModel.addElement(s);
        }
        // seleccionar rango completo por defecto
        if (map.getRows() > 0) {
            fromRowModel.setSelectedItem("0");
            toRowModel.setSelectedItem(String.valueOf(map.getRows() - 1));
        }
        if (map.getCols() > 0) {
            fromColModel.setSelectedItem("0");
            toColModel.setSelectedItem(String.valueOf(map.getCols() - 1));
        }
    }

    public void open(Frame parent) {
        setLocation(
            parent.getLocation().x + parent.getWidth() / 2 - getWidth() / 2,
            parent.getLocation().y + parent.getHeight() / 2 - getHeight() / 2);
        pack();
        setVisible(true);
    }

    // --- metodos de EcoSysObserver ---
    @Override
    public void onRegister(double time, MapInfo map, List<AnimalInfo> animals) {
        updateRanges(map);
    }

    @Override
    public void onReset(double time, MapInfo map, List<AnimalInfo> animals) {
        updateRanges(map);
    }

    @Override
    public void onAnimalAdded(double time, MapInfo map, List<AnimalInfo> animals, AnimalInfo a) {
        // no necesario
    }

    @Override
    public void onRegionSet(int row, int col, MapInfo map, RegionInfo r) {
        // las dimensiones no cambian, no hacemos nada
    }

    @Override
    public void onAdvance(double time, MapInfo map, List<AnimalInfo> animals, double dt) {
        // no necesario
    }
}