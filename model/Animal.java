package simulator.model;

import simulator.misc.Vector2D;
import org.json.JSONObject;
import org.json.JSONArray;
import simulator.misc.Utils;

public abstract class Animal implements Entity, AnimalInfo {

	protected String geneticCode;
	protected Diet diet;
	protected State state;
	protected Vector2D pos;
	protected Vector2D dest;
	protected double energy;
	protected double speed;
	protected double age;
	protected double desire;
	protected double sightRange;
	protected Animal mateTarget;
	protected Animal baby;
	protected AnimalMapView regionMngr;
	protected SelectionStrategy mateStrategy;
	
	final static double INIT_ENERGY = 100.0;
	final static double MUTATION_TOLERANCE = 0.2;
	final static double NEARBY_FACTOR = 60.0;
	final static double COLLISION_RANGE = 8;
	final static double HUNGER_DECAY_EXP_FACTOR = 0.007;
	final static double MAX_ENERGY = 100.0;
	final static double MAX_DESIRE = 100.0;

	protected Animal(String geneticCode, Diet diet, double sightRange, double initSpeed, SelectionStrategy mateStrategy,
			Vector2D pos) throws IllegalArgumentException {
		if (geneticCode == null)
			throw new IllegalArgumentException("geneticCode no debe estar vacia");
		if (sightRange < 0)
			throw new IllegalArgumentException("sightRange debe ser un numero positivo");
		if (initSpeed < 0)
			throw new IllegalArgumentException("initSpeed debe ser un numero positivo");
		if (mateStrategy == null)
			throw new IllegalArgumentException("mateStrategy no debe estar vacia");
		this.geneticCode = geneticCode;
		this.diet = diet;
		this.state = State.NORMAL;
		this.pos=pos;
		this.sightRange = sightRange;
		this.speed = Utils.getRandomizedParameter(initSpeed, 0.1);
		this.mateStrategy = mateStrategy;
		this.energy = INIT_ENERGY;
		this.desire = 0.0;
		this.dest = null;
		this.mateTarget = null;
		this.baby = null;
		this.regionMngr = null;
	}

	protected Animal(Animal p1, Animal p2) {
		this.dest = null;
		this.mateTarget = null;
		this.baby = null;
		this.regionMngr = null;
		this.state = State.NORMAL;
		this.energy = INIT_ENERGY;
		this.desire = 0.0;
		this.geneticCode = p1.getGeneticCode();
		this.diet = p1.getDiet();
		this.mateStrategy = p2.getMateStrategy();
		this.energy = (p1.getEnergy() + p2.getEnergy()) / 2;
		this.pos = p1.getPosition()
				.plus(Vector2D.get_random_vector(-1, 1).scale(NEARBY_FACTOR * (Utils.RAND.nextGaussian() + 1)));
		this.sightRange = Utils.getRandomizedParameter((p1.getSightRange() + p2.getSightRange()) / 2, MUTATION_TOLERANCE);
		this.speed = Utils.getRandomizedParameter((p1.getSpeed() + p2.getSpeed()) / 2, MUTATION_TOLERANCE);

	}

	public void init(AnimalMapView regMngr) {
		this.regionMngr = regMngr;
		if (this.pos == null) {
			this.pos = new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
					Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
		} else {
			// ajustar posicion de ser necesario
			if (isOutOfMap())
				adjustPosition();
		}
		// posicion aleatoria para el destino
		this.dest = new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
				Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
	}

	public Animal deliverBaby() {
		Animal babyret = this.baby;
		if (babyret != null)
			babyret.pos = this.pos;// para que aparezca en la misma posicion que la madre
		this.baby = null;
		return babyret;
	}

	@Override
	public State getState() {
		// TODO Auto-generated method stub

		return this.state;
	}

	public SelectionStrategy getMateStrategy() {
		return this.mateStrategy;
	}

	protected void move(double speed) {
		pos = pos.plus(dest.minus(pos).direction().scale(speed));
	}

	protected void setState(State state) {
		this.state = state;
		switch (state) {
		case NORMAL:
			setNormalStateAction();
			break;
		case HUNGER:
			setHungerStateAction();
			break;
		case MATE:
			setMateStateAction();
			break;
		case DANGER:
			setDangerStateAction();
			break;
		case DEAD:
			setDeadStateAction();
			break;

		}
	}

	abstract protected void setNormalStateAction();

	abstract protected void setMateStateAction();

	abstract protected void setHungerStateAction();

	abstract protected void setDangerStateAction();

	abstract protected void setDeadStateAction();

	public JSONObject asJSON() {
		JSONObject json = new JSONObject();
		JSONArray posArray = new JSONArray();
		posArray.put(pos.getX());
		posArray.put(pos.getY());
		json.put("pos", posArray);
		json.put("gcode", geneticCode);
		json.put("diet", diet.toString());
		json.put("state", state.toString());
		return json;
	}

	@Override
	public String getGeneticCode() {
		// TODO Auto-generated method stub
		return this.geneticCode;
	}

	@Override
	public Diet getDiet() {
		// TODO Auto-generated method stub
		return this.diet;
	}

	@Override
	public double getSpeed() {
		// TODO Auto-generated method stub
		return this.speed;
	}

	@Override
	public double getSightRange() {
		// TODO Auto-generated method stub
		return this.sightRange;
	}

	@Override
	public double getEnergy() {
		// TODO Auto-generated method stub
		return this.energy;
	}

	@Override
	public double getAge() {
		// TODO Auto-generated method stub
		return this.age;
	}

	@Override
	public boolean isPregnant() {
		// TODO Auto-generated method stub
		return this.baby != null;
	}

	@Override
	public void update(double dt) {
		// TODO Auto-generated method stub

	}

	protected void resetDesire() {
		this.desire = 0.0;
	}

	protected void añadirEnergia(double x) {
		energy += x;
		energy = Math.max(0.0, Math.min(MAX_ENERGY, energy));
	}

	protected void quitarEnergia(double x) {
		energy -= x;
		energy = Math.max(0.0, Math.min(MAX_ENERGY  , energy));
	}

	protected void añadirDesire(double x) {
		desire += x;
		desire = Math.max(0.0, Math.min(MAX_DESIRE, desire));
	}

	protected void quitarDesire(double x) {
		desire -= x;
		desire = Math.max(0.0, Math.min(MAX_DESIRE, desire));
	}

	protected boolean isOutOfMap() {
		return pos.getX() < 0 || pos.getX() >= regionMngr.getWidth() || pos.getY() < 0
				|| pos.getY() >= regionMngr.getHeight();
	}

	protected void adjustPosition() {
		double x = pos.getX();
		double y = pos.getY();
		double width = regionMngr.getWidth();
		double height = regionMngr.getHeight();

		while (x >= width)
			x = (x - width);
		while (x < 0)
			x = (x + width);
		while (y >= height)
			y = (y - height);
		while (y < 0)
			y = (y + height);

		pos = new Vector2D(x, y);
	}
	
	

}
