package simulator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

import simulator.control.Controller;

public class MainWindow extends JFrame {//jframe es la vnetana principal del programa

	  private Controller ctrl;//el controller funciona como intermediario entre la gui y el simulator

	  public MainWindow(Controller ctrl) {
	    super("[ECOSYSTEM SIMULATOR]");
	    this.ctrl = ctrl;
	    initGUI();
	  }

	  private void initGUI() {
	    JPanel mainPanel = new JPanel(new BorderLayout());
	    setContentPane(mainPanel);

	    // TODO crear ControlPanel y añadirlo en PAGE_START de mainPanel
	    ControlPanel controlPanel = new ControlPanel(ctrl); //barra de botones en la parte superior
        mainPanel.add(controlPanel, BorderLayout.PAGE_START);

	    // TODO crear StatusBar y añadirlo en PAGE_END de mainPanel
        StatusBar statusBar = new StatusBar(ctrl);//barra inferior que mostrara los animales, el tiempo y las dimensiones
        mainPanel.add(statusBar, BorderLayout.PAGE_END);
	    // Definición del panel de tablas (usa un BoxLayout vertical)
	    JPanel contentPanel = new JPanel();
	    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS)); //Y_AXIS apila los componentes verticalmente
	    mainPanel.add(contentPanel, BorderLayout.CENTER);

	    // TODO crear la tabla de especies y añadirla a contentPanel.
	    //      Usa setPreferredSize(new Dimension(500, 250)) para fijar su tamaño
        InfoTable speciesTable = new InfoTable("Species", new SpeciesTableModel(ctrl));
        speciesTable.setPreferredSize(new Dimension(500, 250));
        contentPanel.add(speciesTable);
	    // TODO crear la tabla de regiones.
	    //      Usa setPreferredSize(new Dimension(500, 250)) para fijar su tamaño
        InfoTable regionsTable = new InfoTable("Regions", new RegionsTableModel(ctrl));
        regionsTable.setPreferredSize(new Dimension(500, 250));
        contentPanel.add(regionsTable);

	    // TODO llama a ViewUtils.quit(MainWindow.this) en el método windowClosing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ViewUtils.quit(MainWindow.this);
            }
        });

	    setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
	    pack();
	    setVisible(true);
	   }
	}