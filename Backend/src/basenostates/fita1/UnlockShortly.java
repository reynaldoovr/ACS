package basenostates.fita1;

import java.util.Observable;
import java.util.Observer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// This class represents a temporary unlock state, allowing it to remain unlocked
// for a limited duration.Implements DoorState and follows the State pattern,
// ensuring behavior is encapsulated fot this specific state.The door automatically
// transitions to Locked or Propped state after seconds depend on it is closed or open.
// Acts as an Observer to the Clock, receiving updates to manage the time-based transition.
public class UnlockShortly extends DoorState implements Observer {

  private static final Logger logger = LoggerFactory.getLogger(UnlockShortly.class);
  private int secondsElapsed;

  public UnlockShortly(Door door) {
    super(door);
    this.name = "unlock_shortly";
    this.secondsElapsed = 0;
    logger.info("Door " + door.getId() + " entered unlock_shortly state.");
  }

  @Override
  public void open() {
    if (!door.isClosed()) {
      logger.warn("Door " + door.getId() + " is already open.");
    } else {
      door.setClosed(false);
      logger.info("Door " + door.getId() + "is now open.");
    }
  }

  @Override
  public void close() {
    if (door.isClosed()) {
      logger.warn("Door " + door.getId() + "is already closed.");
    } else {
      door.setClosed(true);
      logger.info("Door " + door.getId() + "is now closed.");
    }
  }

  @Override
  public void lock() {
    logger.warn("Can't lock while the door " + door.getId() + " is in unlock shortly state");
  }

  public void unlock() {
    logger.warn("Door " + door.getId() + "is already temporarily unlocked");
  }


  @SuppressWarnings("checkstyle:LineLength")
  @Override
  public void update(Observable o, Object arg) {
    if (o == null) {
      logger.error("Observable is null during update for door " + door.getId());
      return;
    }
    secondsElapsed++;
    logger.debug("UnlockShortly update for door: " + door.getId() + ". Seconds elapsed: " + secondsElapsed);
    if (secondsElapsed >= 10) {
      if (door.isClosed()) {
        door.setState(new Locked(door));
        logger.info("Door has returned to locked: " + door.getId());
      } else {
        door.setState(new Propped(door));
        logger.warn("Door has turned propped: " + door.getId() + " after timeout");
      }
      Clock.getInstance().deleteObserver(this);
      logger.debug("Door " + door.getId() + " is no longer observed by hte Clock");
    }
  }
}
