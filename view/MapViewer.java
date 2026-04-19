package simulator.view;

import simulator.model.AnimalInfo;
import simulator.model.MapInfo;
import simulator.model.State;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@SuppressWarnings("serial")
public class MapViewer extends AbstractMapViewer {

	private int width;
	private int height;
	private int rows;
	private int cols;
	int rWidth;
	int rHeight;

	State currentState;

	volatile private Collection<AnimalInfo> objs;
	volatile private Double time;

	private static class SpeciesInfo {//guarda info de cada especie (necesario para no tener que modificar en caso de añadir nuevas)
		private Integer count;
		private Color color;

		SpeciesInfo(Color color) {
			count = 0;
			this.color = color;
		}
	}

	Map<String, SpeciesInfo> kindsInfo = new HashMap<>();//mapa para asociar codigo genetico con la info

	private Font textFont = new Font("Arial", Font.BOLD, 12);
	private boolean showHelp;

	public MapViewer() {
		initGUI();
	}

	private void initGUI() {
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				switch (e.getKeyChar()) {
				case 'h':
					showHelp = !showHelp;
					repaint();
					break;
				case 's':
					// cambiar currState al siguiente de forma circular: null -> primer estado -> ... -> ultimo -> null
					State[] states = State.values();
					if (currentState == null) {
						currentState = states[0];
					} else {
						int idx = -1;
						for (int i = 0; i < states.length; i++) {
							if (states[i] == currentState) {
								idx = i;
								break;
							}
						}
						if (idx + 1 < states.length) {
							currentState = states[idx + 1];
						} else {
							currentState = null;
						}
					}
					repaint();
				default:
				}
			}
		});

		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				requestFocus();
			}
		});

		currentState = null;
		showHelp = true;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		Graphics2D gr = (Graphics2D) g;
		gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		gr.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		g.setFont(textFont);
		gr.setBackground(Color.WHITE);
		gr.clearRect(0, 0, width, height);

		if (objs != null)
			drawObjects(gr, objs, time);

		// mostrar ayuda si showHelp es true
		if (showHelp) {
			g.setColor(Color.BLACK);
			g.drawString("h: toggle help", 10, 20);
			g.drawString("s: show animals of a specific state", 10, 35);
		}
	}

	private boolean visible(AnimalInfo a) {
		return currentState == null || a.getState() == currentState;
	}

	private void drawObjects(Graphics2D g, Collection<AnimalInfo> animals, Double time) {

	    // dibujar grid de regiones
	    g.setColor(Color.LIGHT_GRAY);
	    for (int i = 1; i < cols; i++) {
	        int x = i * rWidth;
	        g.drawLine(x, 0, x, height);
	    }
	    for (int i = 1; i < rows; i++) {
	        int y = i * rHeight;
	        g.drawLine(0, y, width, y);
	    }

	    for (AnimalInfo a : animals) {
	        if (!visible(a))
	            continue;

	        SpeciesInfo speciesInfo = kindsInfo.get(a.getGeneticCode());

	        // si es primera vez que vemos esta especie, crear su informacion con color
	        if (speciesInfo == null) {
	            Color col = ViewUtils.getColor(a.getGeneticCode());
	            speciesInfo = new SpeciesInfo(col);
	            kindsInfo.put(a.getGeneticCode(), speciesInfo);
	        }

	        // incrementar contador de la especie para mostrarlo al final
	        speciesInfo.count++;

	        // dibujar animal: tamaño relativo a la edad, centrado en su posicion
	        int x = (int) a.getPosition().getX();
	        int y = (int) a.getPosition().getY();
	        int size = (int) (a.getAge() / 2 + 2);
	        g.setColor(speciesInfo.color);
	        g.fillRoundRect(x - size / 2, y - size / 2, size, size, size / 2, size / 2);
	    }

	    // dibujar informacion de todas las especies (color, nombre y contador)
	    int y = height - 20;
	    for (Entry<String, SpeciesInfo> e : kindsInfo.entrySet()) {
	        String species = e.getKey();
	        SpeciesInfo info = e.getValue();
	        g.setColor(info.color);
	        g.fillRect(10, y - 12, 10, 10);
	        g.setColor(Color.BLACK);
	        g.drawString(species + ": " + info.count, 25, y);
	        y -= 15;
	    }

	    // etiqueta del estado visible (si no es null)
	    if (currentState != null) {
	        g.setColor(Color.BLACK);
	        String stateText = "State: " + currentState.toString();
	        g.drawString(stateText, 10, y);
	        y -= 15;
	    }

	    // etiqueta del tiempo con 3 decimales
	    if (time != null) {
	        g.setColor(Color.BLACK);
	        String timeText = String.format("Time: %.3f", time);
	        g.drawString(timeText, 10, y);
	        y -= 15;
	    }

	    // resetear contador para el proximo frame
	    for (Entry<String, SpeciesInfo> e : kindsInfo.entrySet()) {
	        e.getValue().count = 0;
	    }
	}

	void drawStringWithRect(Graphics2D g, int x, int y, String s) {
		Rectangle2D rect = g.getFontMetrics().getStringBounds(s, g);
		g.drawString(s, x, y);
		g.drawRect(x - 1, y - (int) rect.getHeight(), (int) rect.getWidth() + 1, (int) rect.getHeight() + 5);
	}

	@Override
	public void update(List<AnimalInfo> objs, Double time) {
		this.objs = objs;
		this.time = time;
		repaint();
	}

	@Override
	public void reset(double time, MapInfo map, List<AnimalInfo> animals) {
		this.width = map.getWidth();
		this.height = map.getHeight();
		this.cols = map.getCols();
		this.rows = map.getRows();
		this.rWidth = map.getRegionWidth();
		this.rHeight = map.getRegionHeight();

		setPreferredSize(new Dimension(map.getWidth(), map.getHeight()));

		update(animals, time);
	}
}