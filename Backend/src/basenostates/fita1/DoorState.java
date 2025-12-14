package basenostates.fita1;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Abstract class representing the state of a door.
// The state pattern allows us to easily add or modify door behaviors depending on its state.
// This class applies the State design pattern that allows the Door object
// change his behavior.

public abstract class DoorState {
  private static final Logger logger = LoggerFactory.getLogger(DoorState.class);
  protected Door door;
  protected String name;

  public DoorState(Door door) {
    this.door = door;
    logger.debug("Initialized DoorsState for door" + door.getId() + " with state " + getName());
  }

  public String getName() {
    return name;
  }

  public abstract void open();

  public abstract void close();

  public abstract void lock();

  public abstract void unlock();
}
