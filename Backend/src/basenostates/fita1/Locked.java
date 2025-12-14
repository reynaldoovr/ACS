package basenostates.fita1;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// This class represents a specific state of a door, in specific the locked state
// It is a concrete implementation of DoorState class, following the State pattern.
// A door in this state can not be opened directly. The State pattern allows dynamic behavior
// changes for a Door object. This approach makes it easier to add or modify door behaviors.

public class Locked extends DoorState {

  private static final Logger logger = LoggerFactory.getLogger(Locked.class);

  public Locked(Door door) {
    super(door);
    this.name = "locked";
    logger.debug("Door " + door.getId() + " is now in locked state.");
  }

  @Override
  public void open() {
    logger.warn("Unlock the locked door to open.");
  }

  @Override
  public void close() {
    logger.info("Door is already closed and locked.");
  }

  @Override
  public void lock() {
    logger.info("Door is already locked.");
  }

  @Override
  public void unlock() {
    logger.info("Unlocking door " + door.getId() + " from locked stated");
    door.setState(new Unlocked(door)); //Transition to unlocked state
    logger.debug("Door " + door.getId() + " is now unlocked");
  }
}
