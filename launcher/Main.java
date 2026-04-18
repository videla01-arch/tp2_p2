package simulator.launcher;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.json.JSONObject;
import org.json.JSONTokener;

import simulator.factories.Factory;
import simulator.factories.Builder;
import simulator.factories.BuilderBasedFactory;
import simulator.factories.SelectFirstBuilder;
import simulator.factories.SelectClosestBuilder;
import simulator.factories.SelectYoungestBuilder;
import simulator.factories.SheepBuilder;
import simulator.factories.WolfBuilder;
import simulator.factories.DefaultRegionBuilder;
import simulator.factories.DynamicSupplyRegionBuilder;
import simulator.model.Animal;
import simulator.model.Region;
import simulator.model.SelectionStrategy;
import simulator.model.Simulator;
import simulator.view.MainWindow;
import simulator.control.Controller;
import simulator.misc.Utils;

public class Main {

	private enum ExecMode {
		BATCH("batch", "Batch mode"), GUI("gui", "Graphical User Interface mode");

		private String tag;
		private String desc;

		private ExecMode(String modeTag, String modeDesc) {
			tag = modeTag;
			desc = modeDesc;
		}

		public String getTag() {
			return tag;
		}

		public String getDesc() {
			return desc;
		}
	}

	// default values for some parameters
	//
	private final static Double DEFAULT_TIME = 10.0; // in seconds

	// some attributes to stores values corresponding to command-line parameters
	//
	private static Double time = null;
	private static String inFile = null;
	public static Double deltaTime = null;
	private static String outFile = null;
	private static boolean showViewer = false;
	private static ExecMode mode = ExecMode.GUI;
	public static Factory<SelectionStrategy> selectionStrategyFactory;
	public static Factory<Animal> animalsFactory;
	public static Factory<Region> regionsFactory;

	private static void parseArgs(String[] args) {

		// define the valid command line options
		//
		Options cmdLineOptions = buildOptions();

		// parse the command line as provided in args
		//
		CommandLineParser parser = new DefaultParser();
		try {
			CommandLine line = parser.parse(cmdLineOptions, args);
			parseHelpOption(line, cmdLineOptions);
			parseInFileOption(line);
			parseTimeOption(line);
			parseDeltaTimeOption(line);
			parseOutFileOption(line);
			parseSimpleViewerOption(line);
			parseModeOption(line);

			// if there are some remaining arguments, then something wrong is
			// provided in the command line!
			//
			String[] remaining = line.getArgs();
			if (remaining.length > 0) {
				String error = "Illegal arguments:";
				for (String o : remaining)
					error += (" " + o);
				throw new ParseException(error);
			}

		} catch (ParseException e) {
			System.err.println(e.getLocalizedMessage());
			System.exit(1);
		}

	}

	private static Options buildOptions() {
		Options cmdLineOptions = new Options();

		// help
		cmdLineOptions.addOption(Option.builder("h").longOpt("help").desc("Print this message.").build());

		cmdLineOptions.addOption(
				Option.builder("sv").longOpt("simple-viewer").desc("Show the viewer window in console mode.").build());

		// input file
		cmdLineOptions.addOption(Option.builder("i").longOpt("input").hasArg().desc("A configuration file.").build());

		cmdLineOptions.addOption(
				Option.builder("o").longOpt("output").hasArg().desc("Output file, where output is written.").build());

		// steps
		cmdLineOptions.addOption(Option.builder("t").longOpt("time").hasArg()
				.desc("An real number representing the total simulation time in seconds. Default value: " + DEFAULT_TIME
						+ ".")
				.build());

		cmdLineOptions.addOption(Option.builder("dt").longOpt("delta-time").hasArg()
				.desc("A double representing actual time, in seconds, per simulation step. Default value: 0.03. ")
				.build());
		//--mode
		cmdLineOptions.addOption(Option.builder("m").longOpt("mode").hasArg()
		        .desc("Execution Mode. Possible values: 'batch' (Batch mode), 'gui' (Graphical User Interface mode). Default value: 'gui'.")
		        .build());

		return cmdLineOptions;
	}
	
	private static void parseModeOption(CommandLine line)throws ParseException {
	    if (line.hasOption("m")) {
	        String modeStr = line.getOptionValue("m");
	        if (modeStr.equalsIgnoreCase("batch")) {
	            mode = ExecMode.BATCH;
	        } else if (modeStr.equalsIgnoreCase("gui")) {
	            mode = ExecMode.GUI;
	        } else {
	            throw new ParseException("Invalid mode");
	        }
	    }
	}

	private static void parseHelpOption(CommandLine line, Options cmdLineOptions) {
		if (line.hasOption("h")) {
			HelpFormatter formatter = new HelpFormatter();
			formatter.printHelp(Main.class.getCanonicalName(), cmdLineOptions, true);
			System.exit(0);
		}
	}

	private static void parseInFileOption(CommandLine line) throws ParseException {
		inFile = line.getOptionValue("i");
		if (mode == ExecMode.BATCH && inFile == null) {
			throw new ParseException("In batch mode an input configuration file is required");
		}
	}

	private static void parseOutFileOption(CommandLine line) throws ParseException {
		outFile = line.getOptionValue("o");
		if (mode == ExecMode.BATCH && outFile == null) {
			throw new ParseException("In batch mode an output configuration file is required");
		}
	}

	private static void parseTimeOption(CommandLine line) throws ParseException {
		String t = line.getOptionValue("t", DEFAULT_TIME.toString());
		try {
			time = Double.parseDouble(t);
			assert (time >= 0);
		} catch (Exception e) {
			throw new ParseException("Invalid value for time: " + t);
		}
	}

	private static void parseDeltaTimeOption(CommandLine line) throws ParseException {
		String dt = line.getOptionValue("dt", "0.03");
		try {
			deltaTime = Double.parseDouble(dt);
			assert (deltaTime >= 0);
		} catch (Exception e) {
			throw new ParseException("Invalid value for deltaTime: " + dt);
		}
	}

	private static void parseSimpleViewerOption(CommandLine line) {
		if (line.hasOption("sv"))
			showViewer = true;
	}

	private static void initFactories() {

		List<Builder<SelectionStrategy>> selectionStrategyBuilders = new ArrayList<>();
		selectionStrategyBuilders.add(new SelectFirstBuilder());
		selectionStrategyBuilders.add(new SelectClosestBuilder());
		selectionStrategyBuilders.add(new SelectYoungestBuilder());
		selectionStrategyFactory = new BuilderBasedFactory<>(selectionStrategyBuilders);

		List<Builder<Animal>> animalBuilders = new ArrayList<>();
		animalBuilders.add(new SheepBuilder(selectionStrategyFactory));
		animalBuilders.add(new WolfBuilder(selectionStrategyFactory));
		animalsFactory = new BuilderBasedFactory<>(animalBuilders);

		List<Builder<Region>> regionBuilders = new ArrayList<>();
		regionBuilders.add(new DefaultRegionBuilder());
		regionBuilders.add(new DynamicSupplyRegionBuilder());
		regionsFactory = new BuilderBasedFactory<>(regionBuilders);
	}

	private static JSONObject loadJSONFile(InputStream in) {
		return new JSONObject(new JSONTokener(in));
	}

	private static void start_batch_mode() throws Exception {
		InputStream is = new FileInputStream(new File(inFile));
		JSONObject datos = loadJSONFile(is);
		is.close();
		int w, h, c, r;
		w = datos.getInt("width");
		h = datos.getInt("height");
		c = datos.getInt("cols");
		r = datos.getInt("rows");

		OutputStream os = new FileOutputStream(new File(outFile));

		Simulator sim = new Simulator(c, r, w, h, animalsFactory, regionsFactory);

		Controller ct = new Controller(sim);
		ct.loadData(datos);
		ct.run(time, deltaTime, showViewer, os);

		os.close();

	}

	private static void start_GUI_mode() throws Exception {
	    //declaramos valores previos por si no los hay
		int width = 800;
	    int height = 600;
	    int cols = 20;
	    int rows = 15;
	    Controller ctrl = null;

	    if (inFile != null) {
	        try (InputStream is = new FileInputStream(new File(inFile))) {
	            JSONObject datos = loadJSONFile(is);
	            width = datos.getInt("width");
	            height = datos.getInt("height");
	            cols = datos.getInt("cols");
	            rows = datos.getInt("rows");
	            Simulator sim = new Simulator(cols, rows, width, height, animalsFactory, regionsFactory);
	            ctrl = new Controller(sim);
	            ctrl.loadData(datos);
	        }
	    } else {
	        Simulator sim = new Simulator(cols, rows, width, height, animalsFactory, regionsFactory);
	        ctrl = new Controller(sim);
	    }

	    final Controller finalCtrl = ctrl;
	    SwingUtilities.invokeAndWait(() -> new MainWindow(finalCtrl));
	}

	private static void start(String[] args) throws Exception {
		initFactories();
		parseArgs(args);
		switch (mode) {
		case BATCH:
			start_batch_mode();
			break;
		case GUI:
			start_GUI_mode();
			break;
		}
	}

	public static void main(String[] args) {
		Utils.RAND.setSeed(2147483647l); //comentar para que sea aleatorio de vd
		try {
			start(args);
		} catch (Exception e) {
			System.err.println("Something went wrong ...");
			System.err.println();
			e.printStackTrace();
		}
	}
}
