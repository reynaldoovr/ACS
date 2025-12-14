package basenostates.fita1;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// This class represents the propped state of a door, a concrete implementation of DoorState,
// following the State pattern. In this state, the door is intentionally kept open and
// can not be locked until it is closed, this is the only action the User can do to the door.
public class Propped extends DoorState {

  private static final Logger logger = LoggerFactory.getLogger(Propped.class);

  public Propped(Door door) {
    super(door);
    this.name = "propped";
    logger.info("Door " + door.getId() + "entered propped state.");
  }

  @Override
  public void open() {
    logger.warn("Door " + door.getId() + " is already open and propped");
  }

  @Override
  public void close() {
    logger.debug("Closing propped door: " + door.getId());
    door.setClosed(true);
    door.setState(new Locked(door));
    logger.info("Door " + door.getId() + " is now closed and locked");
  }

  @Override
  public void lock() {
    if (door.isClosed()) {
      logger.debug("Locking a closed door " + door.getId() + "in propped state");
      door.setState(new Locked(door));
      logger.info("Door" + door.getId() + "is now closed and locked");
    } else {
      logger.warn("Can't lock a propped door" + door.getId() + ", first close the door.");
    }
  }

  @Override
  public void unlock() {
    if (door.isClosed()) {
      logger.debug("Unlocking a closed door " + door.getId() + " in propped state");
      door.setState(new Unlocked(door));
      logger.info("Door" + door.getId() + "is now unlocked");
    } else {
      logger.warn("Door" + door.getId() + "is now open and propped, close the door before unlock");
    }
  }
}
