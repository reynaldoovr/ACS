package basenostates.requests;

import basenostates.fita1.*;
import basenostates.fita2.AreaFinderVisitor;
import basenostates.fita2.DoorCollectorVisitor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class RequestArea implements Request {

  private static final Logger logger = LoggerFactory.getLogger(RequestArea.class);

  private final String credential;
  private final String action;
  private final String areaId;
  private final LocalDateTime requestDateTime;
  private final ArrayList<RequestReader> requests = new ArrayList<>();


  @SuppressWarnings("checkstyle:LineLength")
  public RequestArea(String credential, String action, LocalDateTime dateTime, String areaId) {
    this.credential = credential;
    this.action = action;
    this.areaId = areaId;
    this.requestDateTime = dateTime;
    logger.debug("RequestArea created with credential: " + credential + ", action: " + action + " ,areaId" + areaId + " ,dateTime: " + dateTime);
  }

  public String getAction() {
    return action;
  }

  @Override
  public JSONObject answerToJson() {
    JSONObject json = new JSONObject();

    json.put("action", action);
    json.put("areaId", areaId);

    JSONArray requestJson = new JSONArray();
    for (RequestReader requestReader : requests) {
      requestJson.put(requestReader.answerToJson());
    }
    json.put("requestsDoors", requestJson);

    //json.put("todo", "request areas not yet implemented");
    json.put("status", "request processed successfully");
    logger.debug("JSON answer generated: " + json);
    return json;
  }

  @Override
  public String toString() {

    return "Request{"
        + "credential=" + credential
        + ", action=" + action
        + ", now=" + LocalDateTime.now()
        + ", areaId=" + areaId
        + ", requests=" + requests
        + "}";
  }

  // processing the request of an area is creating the corresponding door requests and forwarding
  // them to all of its doors. For some it may be authorized and action will be done, for others
  // it won't be authorized and nothing will happen to them.
  @SuppressWarnings("checkstyle:LineLength")
  public void process() {
    logger.info("Processing request fo area: " + areaId + " ,action " + action + " ,credential " + credential);
    User user = DirectoryUserGroups.findUserByCredential(credential);
    if (user == null) {
      logger.warn("User with credential " + credential + " not found.");
      return;
    }

    if (!user.canSendRequest(requestDateTime)) {
      logger.warn("User not authorized to send request at this time.");
      return;
    }

    AreaFinderVisitor areaFinder = new AreaFinderVisitor(areaId);
    DirectoryAreas.getRootArea().acceptVisitor(areaFinder);
    Area area = areaFinder.getFoundArea();
    if (area == null) {
      logger.warn("Area " + areaId + " not found.");
      return;
    }

    DoorCollectorVisitor doorCollector = new DoorCollectorVisitor();
    area.acceptVisitor(doorCollector);
    ArrayList<Door> doorsInArea = doorCollector.getDoors();

    if (doorsInArea.isEmpty()) {
      logger.warn("No doors found in area " + areaId);
      return;
    }

    for (Door door : doorsInArea) {
      logger.debug("Processing door " + door.getId() + " in area " + areaId);
      RequestReader requestReader = new RequestReader(credential, action, requestDateTime, door.getId());
      requestReader.process();
      requests.add(requestReader);
    }
    logger.info("Finished processing request for area " + areaId);

  }
}
