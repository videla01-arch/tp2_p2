package simulator.model;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Wolf extends Animal {

	private Animal huntTarget;
	private SelectionStrategy huntingStrategy;
	
	final static double INIT_ENERGY = 100.0;
	final static double MUTATION_TOLERANCE = 0.2;
	final static double NEARBY_FACTOR = 60.0;
	final static double COLLISION_RANGE = 8;
	final static double HUNGER_DECAY_EXP_FACTOR = 0.007;
	final static double MAX_ENERGY = 100.0;
	final static double MAX_DESIRE = 100.0;
	final static String WOLF_GENETIC_CODE = "Wolf";
	final static double INIT_SIGHT_WOLF = 50;
	final static double INIT_SPEED_WOLF = 60;
	final static double BOOST_FACTOR_WOLF = 3.0;
	final static double MAX_AGE_WOLF = 14.0;
	final static double FOOD_THRSHOLD_WOLF = 50.0;
	final static double FOOD_DROP_BOOST_FACTOR_WOLF = 1.2;
	final static double FOOD_DROP_RATE_WOLF = 18.0;
	final static double FOOD_DROP_DESIRE_WOLF = 10.0;
	final static double FOOD_EAT_VALUE_WOLF = 50.0;
	final static double DESIRE_THRESHOLD_WOLF = 65.0;
	final static double DESIRE_INCREASE_RATE_WOLF = 30.0;
	final static double PREGNANT_PROBABILITY_WOLF = 0.75;

	public Wolf(SelectionStrategy mateStrategy, SelectionStrategy huntingStrategy, Vector2D pos) {
		super(WOLF_GENETIC_CODE, Diet.CARNIVORE, INIT_SIGHT_WOLF, INIT_SPEED_WOLF, mateStrategy, pos);
		this.huntingStrategy = huntingStrategy;
		this.huntTarget = null;
	}

	protected Wolf(Wolf p1, Animal p2) {
		super(p1, p2);
		this.huntingStrategy = p1.getHuntingStrategy();
		this.huntTarget = null;
	}

	public SelectionStrategy getHuntingStrategy() {
		return this.huntingStrategy;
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
			case HUNGER:
				updateHunger(dt);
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
			if (energy <= 0.0 || age > MAX_AGE_WOLF)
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
		quitarEnergia(FOOD_DROP_RATE_WOLF * dt);
		añadirDesire(DESIRE_INCREASE_RATE_WOLF * dt);

		if (energy < FOOD_THRSHOLD_WOLF)
			setState(State.HUNGER);
		else if (desire > DESIRE_THRESHOLD_WOLF)
			setState(State.MATE);
	}

	private void updateHunger(double dt) {
		if (huntTarget != null
				&& (huntTarget.getState() == State.DEAD || pos.distanceTo(huntTarget.getPosition()) > sightRange))
			huntTarget = null;
		if (huntTarget == null) {
			huntTarget = huntingStrategy.select(this,
					regionMngr.getAnimalsInRange(this, a -> a.getDiet() == Diet.HERBIVORE));
		}

		if (huntTarget == null) {
			if (this.pos.distanceTo(dest) < COLLISION_RANGE) {
				this.dest = new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
						Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
			}
			move(speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			age += dt;
			quitarEnergia(FOOD_DROP_RATE_WOLF * dt);
			añadirDesire(DESIRE_INCREASE_RATE_WOLF * dt);
		} else {
			this.dest = huntTarget.getPosition();
			move(BOOST_FACTOR_WOLF * speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			age += dt;
			quitarEnergia(FOOD_DROP_RATE_WOLF * FOOD_DROP_BOOST_FACTOR_WOLF * dt);
			añadirDesire(DESIRE_INCREASE_RATE_WOLF * dt);
			if (pos.distanceTo(huntTarget.getPosition()) < COLLISION_RANGE) {
				huntTarget.setState(State.DEAD);
				huntTarget = null;
				añadirEnergia(FOOD_EAT_VALUE_WOLF);
			}
		}

		if (energy > FOOD_THRSHOLD_WOLF) {
			if (desire < DESIRE_THRESHOLD_WOLF)
				setState(State.NORMAL);
			else
				setState(State.MATE);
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
				quitarEnergia(FOOD_DROP_RATE_WOLF * dt);
				añadirDesire(DESIRE_INCREASE_RATE_WOLF * dt);
			}
		} else {
			this.dest = mateTarget.getPosition();
			move(BOOST_FACTOR_WOLF * speed * dt * Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR));
			age += dt;
			quitarEnergia(FOOD_DROP_RATE_WOLF * FOOD_DROP_BOOST_FACTOR_WOLF * dt);
			añadirDesire(DESIRE_INCREASE_RATE_WOLF * dt);
			if (pos.distanceTo(mateTarget.getPosition()) < COLLISION_RANGE) {
				this.resetDesire();
				mateTarget.resetDesire();
				if (this.baby == null) {
					if (Utils.RAND.nextDouble() < 0.9)
						this.baby = new Wolf(this, mateTarget);
				}
				quitarEnergia(FOOD_DROP_DESIRE_WOLF);
				mateTarget = null;
			}
		}

		if (energy < FOOD_THRSHOLD_WOLF)
			setState(State.HUNGER);
		else if (desire < DESIRE_THRESHOLD_WOLF)
			setState(State.NORMAL);
	}

	@Override
	public Vector2D getDestination() {
		return this.dest;
	}

	@Override
	protected void setNormalStateAction() {
		this.huntTarget = null;
		this.mateTarget = null;
	}

	@Override
	protected void setMateStateAction() {
		this.huntTarget = null;
	}

	@Override
	protected void setHungerStateAction() {
		this.mateTarget = null;
	}

	@Override
	protected void setDangerStateAction() {
	}

	@Override
	protected void setDeadStateAction() {
		this.huntTarget = null;
		this.mateTarget = null;
	}
}