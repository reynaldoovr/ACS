package basenostates.fita1;

import basenostates.requests.RequestReader;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Represents a physical door that connects two spaces in the system.
// Each door has a unique state (e.g., locked, unlocked, or propped), and handles
// requests such as opening or locking.
// The State pattern allows modification of door behavior by encapsulating state-specific logic.

public class Door {

  private static final Logger logger = LoggerFactory.getLogger(Door.class);
  private final String id;
  private boolean closed; // physically
  private DoorState state;
  private final Space fromSpace;
  private final Space toSpace;


  @SuppressWarnings("checkstyle:LineLength")
  public Door(String id, Space fromSpace, Space toSpace) {
    this.id = id;
    this.fromSpace = fromSpace;
    this.toSpace = toSpace;
    this.closed = true;
    this.state = new Unlocked(this);
    logger.info("Door " + id + " created connecting spaces " + fromSpace.getId() + " and " + toSpace.getId() + "Initial state: " + state.getName() + " ,closed: " + closed);
  }

  public void processRequest(RequestReader request) {
    // it is the Door that process the request because the door has and knows
    // its state, and if closed or open
    logger.debug("Processing request for doors " + id + " :" + request);
    if (request.isAuthorized()) {
      String action = request.getAction();
      doAction(action);
    } else {
      logger.warn("Request not authorized for door: " + id);
    }
    request.setDoorStateName(getStateName());
  }

  @SuppressWarnings("checkstyle:LineLength")
  private void doAction(String action) {
    logger.debug("Executing action " + action + " on door: " + id);

    switch (action) {
      case Actions.OPEN:
        if (state instanceof Unlocked || state instanceof UnlockShortly) {
          if (closed) {
            closed = false;
            logger.info("Door " + id + "opened");
          } else {
            logger.warn("Can't open door " + id + " because it's already open");
          }
        } else {
          logger.warn("Can't open door " + id + " because it's locked");
        }
        break;
      case Actions.CLOSE:
        if (closed) {
          logger.warn("Can't close door " + id + " because it's already closed");
        } else {
          closed = true;
          logger.info("Door " + id + " is now closed.");
        }
        break;
      case Actions.LOCK:
        logger.info("Locking door: " + id);
        state.lock();
        break;
      case Actions.UNLOCK:
        logger.info("Unlocking door: " + id);
        state.unlock();
        break;
      case Actions.UNLOCK_SHORTLY:
        if (state instanceof Locked) {
          logger.info("Unlocking door: " + id + "temporarily.");
          UnlockShortly unlockShortlyState = new UnlockShortly(this);
          setState(unlockShortlyState);
          Clock.getInstance().addObserver(unlockShortlyState);
          logger.info("Door is now temporarily unlocked");
        } else {
          logger.warn("If door is not locked, can't unlock shortly");
        }
        break;
      default:
        assert false : "Unknown action " + action;
        System.exit(-1);
    }
    logger.info("Action completed " + action + " on door: " + id + ". New state: " + getStateName() + ", closed: " + closed);
  }

  public boolean isClosed() {
    return closed;
  }

  public void setClosed(boolean closed) {
    this.closed = closed;
    logger.debug("Door " + id + " set to closed " + closed);
  }

  public void setState(DoorState state) {
    this.state = state;
    logger.debug("Door " + id + " state set to " + state.getName());
  }

  public String getId() {
    return id;
  }

  public String getStateName() {
    return state.getName();
  }

  public Space getFromSpace() {
    return fromSpace;
  }

  public Space getToSpace() {
    return toSpace;
  }

  @Override
  public String toString() {
    return "Door{"
        + ", id='" + id + '\''
        + ", closed=" + closed
        + ", state=" + getStateName()
        + "}";
  }

  public JSONObject toJson() {
    JSONObject json = new JSONObject();
    json.put("id", id);
    json.put("state", getStateName());
    json.put("closed", closed);
    return json;
  }
}
