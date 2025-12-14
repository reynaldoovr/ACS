package basenostates.fita1;

import basenostates.fita2.Visitor;
import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Represents an indivisible area (e.g., a room) in the building's hierarchy,
// following the Composite pattern.A Spaces is a leaf node that can not contain
// other areas and serves as the endpoint of the hierarchy.
// Manages the doors proving access to it and supports visitor operations for traversal and actions.

public class Space extends Area {

  private static final Logger logger = LoggerFactory.getLogger(Space.class);
  private final ArrayList<Door> doors;

  @SuppressWarnings("checkstyle:LineLength")
  public Space(String id, String description, Partition father) {
    super(id, description, father);

    if (father != null) {
      logger.info("Space created with id: " + id + " ,description: " + description + " ,father: " + father);
    } else {
      logger.warn("Space created with id: " + id + " ,description: " + description + " ,but no father wa provided");
    }
    this.doors = new ArrayList<>();
  }

  public void setDoorGivingAccess(Door door) {
    doors.add(door);
    logger.debug("Door" + door.getId() + "added to space " + id);
  }

  public ArrayList<Door> getDoors() {
    return doors;
  }

  public void acceptVisitor(Visitor visitor) {
    visitor.visitSpace(this);
  }

  public String toString() {
    String result = "Space{id='" + id + "', description=" + description + "'}";
    logger.debug("Space toString called:" + result);
    return result;
  }

  @Override
  public JSONObject toJson(int depth) {
    JSONObject json = new JSONObject();
    json.put("class", "space");
    json.put("id", this.id);
    json.put("description" , this.description);

    JSONArray jsonDoors = new JSONArray();
    for(Door d : this.doors) {
      jsonDoors.put(d.toJson());
    }
    json.put("access_doors", jsonDoors);
    return json;
  }
}
