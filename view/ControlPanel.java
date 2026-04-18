package simulator.view;

import java.awt.BorderLayout;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;

import org.json.JSONObject;
import org.json.JSONTokener;

import simulator.control.Controller;
import simulator.launcher.Main;

class ControlPanel extends JPanel {

	  private Controller ctrl;
	  private ChangeRegionsDialog changeRegionsDialog;

	  private JToolBar toolBar;
	  private JFileChooser fc;
	  private boolean stopped = true; // utilizado en los botones de run/stop
	  
	  private JButton quitButton;
	  private JButton openButton;
	  private JButton viewerButton;
	  private JButton regionsButton;
	  private JButton runButton;
	  private JButton stopButton;
	  private JSpinner stepsSpinner;
	  private JTextField deltaTimeField;

	 

	  ControlPanel(Controller ctrl) {
	    this.ctrl = ctrl;
	    initGUI();
	  }
	  
	  private ImageIcon loadIcon(String name) {
		    return new ImageIcon(Thread.currentThread().getContextClassLoader().getResource("icons/" + name));
		}

	  private void initGUI() {
	    setLayout(new BorderLayout());
	    toolBar = new JToolBar();
	    add(toolBar, BorderLayout.PAGE_START);

	    // TODO crear los diferentes botones/atributos y añadirlos a la toolBar.
	    //      Todos ellos han de tener su correspondiente tooltip. Puedes utilizar
	    //      this.toolaBar.addSeparator() para añadir la línea de separación vertical
	    //      entre las componentes que lo necesiten.

	    // Open
	    openButton = new JButton();
        openButton.setToolTipText("Open configuration");
        openButton.setIcon(new ImageIcon(getClass().getClassLoader().getResource("icons/open.png")));
        openButton.addActionListener(e -> openFile());
        toolBar.add(openButton);
        toolBar.addSeparator();
        // Viewer
	    viewerButton = new JButton();
	    viewerButton.setToolTipText("Open map viewer");
	    viewerButton.setIcon(new ImageIcon(getClass().getClassLoader().getResource("icons/viewer.png")));
	    viewerButton.addActionListener(e -> new MapWindow(ViewUtils.getWindow(this), ctrl));
	    toolBar.add(viewerButton);
	    toolBar.addSeparator();

	    // Regions
	    regionsButton = new JButton();
	    regionsButton.setToolTipText("Change regions");
	    regionsButton.setIcon(new ImageIcon(getClass().getClassLoader().getResource("icons/regions.png")));
	    regionsButton.addActionListener(e -> changeRegionsDialog.open(ViewUtils.getWindow(this)));
	    toolBar.add(regionsButton);
	    toolBar.addSeparator();

	    // etiqueta Steps
	    toolBar.add(new JLabel("Steps:"));
	    // Spinner para pasos
	    stepsSpinner = new JSpinner();
	    stepsSpinner.setToolTipText("Simulation steps");
	    stepsSpinner.setValue(1);
	    toolBar.add(stepsSpinner);
	    toolBar.addSeparator();

	    // etiqueta Delta-Time
	    toolBar.add(new JLabel("Delta-Time:"));
	    // dt
	    deltaTimeField = new JTextField(5);
	    deltaTimeField.setToolTipText("Delta-time (seconds)");
	    deltaTimeField.setText(String.valueOf(Main.deltaTime));
	    toolBar.add(deltaTimeField);
	    toolBar.addSeparator();

	    // Run
	    runButton = new JButton();
	    runButton.setToolTipText("Run simulation");
	    runButton.setIcon(new ImageIcon(getClass().getClassLoader().getResource("icons/run.png")));
	    runButton.addActionListener(e -> runSimulation());
	    toolBar.add(runButton);
	    toolBar.addSeparator();

	    // Stop 
	    stopButton = new JButton();
	    stopButton.setToolTipText("Stop simulation");
	    stopButton.setIcon(new ImageIcon(getClass().getClassLoader().getResource("icons/stop.png")));
	    stopButton.setEnabled(false);
	    stopButton.addActionListener(e -> stopped = true);
	    toolBar.add(stopButton);
	    toolBar.addSeparator();
      
	    // Quit Button
	    this.toolBar.add(Box.createGlue()); // this aligns the button to the right
	    this.toolBar.addSeparator();
	    this.quitButton = new JButton();
	    this.quitButton.setToolTipText("Quit");
	    // TODO cargar la imagen como un recurso usando el ClassLoader y NO usando una ruta absoluta o relativa
	    quitButton.setIcon(new ImageIcon(getClass().getClassLoader().getResource("icons/exit.png")));
	    this.quitButton.addActionListener((e) -> ViewUtils.quit(this));
	    this.toolBar.add(quitButton);

	    // TODO Inicializar this.fc con una instancia de JFileChooser. Para que siempre
	    // abre en la carpeta de ejemplos puedes usar:
	    //
	    fc = new JFileChooser();
	   this.fc.setCurrentDirectory(new File(System.getProperty("user.dir") + "/resources/examples"));

	    // TODO Inicializar this.changeRegionsDialog con instancias del diálogo de cambio
	    // de regiones
	   changeRegionsDialog = new ChangeRegionsDialog(ctrl);

	  }
	  // TODO el resto de métodos van aquí…
	  private void openFile() {
        int result = fc.showOpenDialog(ViewUtils.getWindow(this));
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try (InputStream is = new FileInputStream(file)) {
                JSONObject data = new JSONObject(new JSONTokener(is));
                int w = data.getInt("width");
                int h = data.getInt("height");
                int cols = data.getInt("cols");
                int rows = data.getInt("rows");
                ctrl.reset(cols, rows, w, h);
                ctrl.loadData(data);
            } catch (Exception e) {
                ViewUtils.showErrorMsg(this, "Error loading file: " + e.getMessage());
            }
        }
	  }
  
	  private void runSimulation() {
        stopped = false;
        openButton.setEnabled(false);
        viewerButton.setEnabled(false);
        regionsButton.setEnabled(false);
        runButton.setEnabled(false);
        stopButton.setEnabled(true);
        int steps = (int)stepsSpinner.getValue();
        double dt;
        try {
            dt = Double.parseDouble(deltaTimeField.getText().trim());
            if (dt <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            ViewUtils.showErrorMsg(this, "Invalid delta-time.");
            dt = Main.deltaTime;
            deltaTimeField.setText(String.valueOf(dt));
        }

        runSim(steps, dt);
    }
    private void runSim(int n, double dt) {
        if (n > 0 && !this.stopped) {
            try {
                this.ctrl.advance(dt);
                SwingUtilities.invokeLater(() -> runSim(n - 1, dt));
            } catch (Exception e) {
                // TODO llamar a ViewUtils.showErrorMsg con el mensaje de error que corresponda
                ViewUtils.showErrorMsg(this, "Simulation error: " + e.getMessage());
                // TODO activar todos los botones
                openButton.setEnabled(true);
                viewerButton.setEnabled(true);
                regionsButton.setEnabled(true);
                runButton.setEnabled(true);
                stopButton.setEnabled(false);
                this.stopped = true;
            }
        } else {
            // TODO activar todos los botones
        	 openButton.setEnabled(true);
             viewerButton.setEnabled(true);
             regionsButton.setEnabled(true);
             runButton.setEnabled(true);
             stopButton.setEnabled(false);
            this.stopped = true;
        }
    }
	}