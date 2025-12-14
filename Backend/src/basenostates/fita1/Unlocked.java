package basenostates.fita1;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// This class represents the unlocked state of a door, enabling opening and closing operations.
// Implements the DoorState class, following the State pattern to encapsulate behavior
// for this specific state. Transition to a locked state requires the door to be close.

public class Unlocked extends DoorState {
  private static final Logger logger = LoggerFactory.getLogger(Unlocked.class);

  public Unlocked(Door door) {
    super(door);
    this.name = "unlocked";
    logger.info("Door " + door.getId() + "entered unlocked state");
  }

  @Override
  public void open() {
    if (!door.isClosed()) {
      logger.warn("Door" + door.getId() + " is already open");
    } else {
      door.setClosed(false);
      logger.info("Door" + door.getId() + " is now open");
    }
  }

  @Override
  public void close() {
    if (door.isClosed()) {
      logger.warn("Door " + door.getId() + "is already closed.");
    } else {
      door.setClosed(true);
      logger.info("Door " + door.getId() + "is now closed");
    }
  }

  @SuppressWarnings("checkstyle:LineLength")
  @Override
  public void lock() {
    if (!door.isClosed()) {
      logger.warn("Can not lock the door" + door.getId() + " because is open door. Close the door first to lock.");
    } else {
      door.setState(new Locked(door)); //Transition a lock state
      logger.info("Door " + door.getId() + " transitioned to locked stated");
    }
  }

  @Override
  public void unlock() {
    logger.warn("Door " + door.getId() + " is already unlocked.");
  }
}

