package simulator.model;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Sheep extends Animal {

	private Animal dangerSource;
	private SelectionStrategy dangerStrategy;
	
	final static double INIT_ENERGY = 100.0;
	final static double MUTATION_TOLERANCE = 0.2;
	final static double NEARBY_FACTOR = 60.0;
	final static double COLLISION_RANGE = 8;
	final static double HUNGER_DECAY_EXP_FACTOR = 0.007;
	final static double MAX_ENERGY = 100.0;
	final static double MAX_DESIRE = 100.0;
	final static String SHEEP_GENETIC_CODE = "Sheep";
	final static double INIT_SIGHT_SHEEP = 40;
	final static double INIT_SPEED_SHEEP = 35;
	final static double BOOST_FACTOR_SHEEP = 2.0;
	final static double MAX_AGE_SHEEP = 8;
	final static double FOOD_DROP_BOOST_FACTOR_SHEEP = 1.2;
	final static double FOOD_DROP_RATE_SHEEP = 20.0;
	final static double DESIRE_THRESHOLD_SHEEP = 65.0;
	final static double DESIRE_INCREASE_RATE_SHEEP = 40.0;
	final static double PREGNANT_PROBABILITY_SHEEP = 0.9;

	public Sheep(SelectionStrategy mateStrategy, SelectionStrategy dangerStrategy, Vector2D pos) {
		super(SHEEP_GENETIC_CODE, Diet.HERBIVORE, INIT_SIGHT_SHEEP, INIT_SPEED_SHEEP, mateStrategy, pos);
		this.dangerStrategy = dangerStrategy;
		this.dangerSource = null;
	}

	protected Sheep(Sheep p1, Animal p2) {
		super(p1, p2);
		this.dangerStrategy = p1.getDangerStrategy();
		this.dangerSource = null;
	}

	public SelectionStrategy getDangerStrategy() {
		return this.dangerStrategy;
	}

	@Override
	public Vector2D getPosition() {
		return this.pos;
	}

	@Override
	public void update(double dt) {

		if (this.state != State.DEAD) {
			switch (this.state) {
			case NORMAL:
				updateNormal(dt);
				break;
			case DANGER:
				updateDanger(dt);
				break;
			case MATE:
				updateMate(dt);
				break;
			default:
				break;
			}

			if (isOutOfMap()) {
				adjustPosition();
				setState(State.NORMAL);
			}
			if (energy <= 0.0 || age > MAX_AGE_SHEEP)
				setState(State.DEAD);
			if (this.state != State.DEAD) {
				añadirEnergia(regionMngr.getfood(this, dt));
			}
		}

	}

	private void updateNormal(double dt) {
		if (this.pos.distanceTo(dest) < COLLISION_RANGE) {
			this.dest = new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
					Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
		}
		move(speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
		age += dt;
		quitarEnergia(FOOD_DROP_RATE_SHEEP * dt);
		añadirDesire(DESIRE_INCREASE_RATE_SHEEP * dt);
		if (dangerSource == null) {
			dangerSource = dangerStrategy.select(this,
					regionMngr.getAnimalsInRange(this, a -> a.getDiet() == Diet.CARNIVORE));
		}
		if (dangerSource != null)
			setState(State.DANGER);
		else if (desire > DESIRE_THRESHOLD_SHEEP)
			setState(State.MATE);

	}

	private void updateDanger(double dt) {
		if (dangerSource != null && dangerSource.getState() == State.DEAD)
			dangerSource = null;
		if (dangerSource == null) {
			if (this.pos.distanceTo(dest) < COLLISION_RANGE) {
				this.dest = new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
						Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
			}
			move(speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			age += dt;
			quitarEnergia(FOOD_DROP_RATE_SHEEP * dt);
			añadirDesire(DESIRE_INCREASE_RATE_SHEEP * dt);
		} else {
			dest = pos.plus(pos.minus(dangerSource.getPosition()).direction());
			move(BOOST_FACTOR_SHEEP * speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			age += dt;
			quitarEnergia(FOOD_DROP_RATE_SHEEP * FOOD_DROP_BOOST_FACTOR_SHEEP * dt);
			añadirDesire(DESIRE_INCREASE_RATE_SHEEP * dt);
		}
		if (dangerSource == null || pos.distanceTo(dangerSource.getPosition()) > sightRange) {
			dangerSource = dangerStrategy.select(this,
					regionMngr.getAnimalsInRange(this, a -> a.getDiet() == Diet.CARNIVORE));
			if (dangerSource == null) {
				if (desire > DESIRE_THRESHOLD_SHEEP)
					setState(State.MATE);
				else
					setState(State.NORMAL);
			}
		}

	}

	private void updateMate(double dt) {
		if (mateTarget != null
				&& (mateTarget.getState() == State.DEAD || pos.distanceTo(mateTarget.getPosition()) > sightRange))
			mateTarget = null;
		if (mateTarget == null) {
			mateTarget = mateStrategy.select(this,
					regionMngr.getAnimalsInRange(this, a -> a.getGeneticCode().equals(this.getGeneticCode())));
			if (mateTarget == null) {
				if (this.pos.distanceTo(dest) < COLLISION_RANGE) {
					this.dest = new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
							Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
				}
				move(speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
				age += dt;
				quitarEnergia(FOOD_DROP_RATE_SHEEP * dt);
				añadirDesire(DESIRE_INCREASE_RATE_SHEEP * dt);
			}
		} else {
			this.dest = mateTarget.getPosition();
			move(BOOST_FACTOR_SHEEP * speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			age += dt;
			quitarEnergia(FOOD_DROP_RATE_SHEEP * FOOD_DROP_BOOST_FACTOR_SHEEP * dt);
			añadirDesire(DESIRE_INCREASE_RATE_SHEEP * dt);
			if (pos.distanceTo(mateTarget.getPosition()) < COLLISION_RANGE) {
				this.resetDesire();
				mateTarget.resetDesire();
				if (this.baby == null) {
					if (Utils.RAND.nextDouble() < PREGNANT_PROBABILITY_SHEEP)
						this.baby = new Sheep(this, mateTarget);
				}
				mateTarget = null;
			}
		}

		if (dangerSource == null)
			dangerSource = dangerStrategy.select(this,
					regionMngr.getAnimalsInRange(this, a -> a.getDiet() == Diet.CARNIVORE));
		if (dangerSource != null)
			setState(State.DANGER);
		else if (desire < DESIRE_THRESHOLD_SHEEP)
			setState(State.NORMAL);
	}

	@Override
	public Vector2D getDestination() {
		return this.dest;
	}

	@Override
	protected void setNormalStateAction() {
		this.dangerSource = null;
		this.mateTarget = null;

	}

	@Override
	protected void setMateStateAction() {
		this.dangerSource = null;

	}

	@Override
	protected void setHungerStateAction() {

	}

	@Override
	protected void setDangerStateAction() {
		this.mateTarget = null;
	}

	@Override
	protected void setDeadStateAction() {
		this.dangerSource = null;
		this.mateTarget = null;

	}

}