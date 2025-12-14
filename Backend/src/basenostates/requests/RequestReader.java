package basenostates.requests;

import java.time.LocalDateTime;
import java.util.ArrayList;

import basenostates.fita1.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestReader implements Request {

  private static final Logger logger = LoggerFactory.getLogger(RequestReader.class);
  private final String credential; // who
  private final String action;     // what
  private final LocalDateTime now; // when
  private final String doorId;     // where
  private String userName;
  private boolean authorized;
  private final ArrayList<String> reasons; // why not authorized
  private String doorStateName;
  private boolean doorClosed;

  @SuppressWarnings("checkstyle:LineLength")
  public RequestReader(String credential, String action, LocalDateTime now, String doorId) {
    this.credential = credential;
    this.action = action;
    this.doorId = doorId;
    this.reasons = new ArrayList<>();
    this.now = now;
    logger.debug("RequestReader created: credential= " + credential + " ,action=" + action + " ,doorId= " + doorId + " ,now= " + now);
  }

  public void setDoorStateName(String name) {
    doorStateName = name;
  }

  public String getAction() {
    return action;
  }

  public boolean isAuthorized() {
    return authorized;
  }

  public void addReason(String reason) {
    reasons.add(reason);
  }

  @Override
  public String toString() {
    if (userName == null) {
      userName = "unknown";
    }
    return "Request{"
        + "credential=" + credential
        + ", userName=" + userName
        + ", action=" + action
        + ", now=" + now
        + ", doorID=" + doorId
        + ", closed=" + doorClosed
        + ", authorized=" + authorized
        + ", reasons=" + reasons
        + "}";
  }

  public JSONObject answerToJson() {
    JSONObject json = new JSONObject();
    json.put("authorized", authorized);
    json.put("action", action);
    json.put("doorId", doorId);
    json.put("closed", doorClosed);
    json.put("state", doorStateName);
    json.put("reasons", new JSONArray(reasons));
    logger.debug("JSON response generated: " + json);
    return json;
  }

  @SuppressWarnings({"checkstyle:MissingJavadocMethod", "checkstyle:LineLength"})
  public void process() {
    logger.info("Processing request: credential= " + credential + " ,action=" + action + " ,doorId= " + doorId);
    User user = DirectoryUserGroups.findUserByCredential(credential);
    Door door = DirectoryAreas.findDoorById(doorId);

    if (door == null) {
      logger.error("Door wit id " + doorId + " not found");
      return;
    }

    authorize(user, door);
    logger.info("Authorization result for door" + door.getId() + ": " + authorized);

    logger.debug("Before processing request on door: " + door.getId() + ", door state: " + door.getStateName());
    door.processRequest(this);
    logger.debug("After processing request on door: " + door.getId() + ", door state: " + door.getStateName());
    doorClosed = door.isClosed();
  }

  @SuppressWarnings("checkstyle:LineLength")
  private void authorize(User user, Door door) {
    if (user == null) {
      authorized = false;
      addReason("User does not exist");
      logger.warn("Authorization failed: User with credential " + credential + " does not exist.");
    } else {
      Space fromSpace = door.getFromSpace();
      Space toSpace = door.getToSpace();
      logger.info("Authorizing user " + user + " for door " + door.getId());

      if (!user.canSendRequest(now)) {
        authorized = false;
        addReason("Not within work schedule");
        logger.warn("Authorization failed: Request not within work schedule");

      } else if (!user.canBeInSpace(fromSpace) || !user.canBeInSpace(toSpace)) {
        authorized = false;
        addReason("User isn't allowed to do the action");
        logger.warn("Authorization failed:User isn't allowed in fromSpace: " + fromSpace.getId());

      } else if (!user.canDoAction(action, door.getFromSpace(), now)) {
        authorized = false;
        addReason("User isn't allowed to do the action");
        logger.warn("Authorization failed: User isn't allowed to perform the action" + action);
      } else {
        authorized = true;
        logger.info("Authorization successful for user " + user.getCredential() + " on door " + door.getId());
      }
    }
  }

}

