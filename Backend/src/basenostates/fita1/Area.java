package basenostates.fita1;

import basenostates.fita2.Visitor;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Represents a generic area within the building, serving as the root of the Composite pattern.
// Defines the common interface for both composite objects Partitions and leaf nodes Spaces.
// The Composite pattern allows treating individuals spaces and groups of spaces uniformly.
// Each area may belong to a parent partition, forming a hierarchy of nested areas.


public abstract class Area {

  private static final Logger logger = LoggerFactory.getLogger(Area.class);
  protected String id;
  protected String description;
  protected Partition father; // Apply when partition father

  public Area(String id, String description, Partition father) {
    this.id = id;
    this.description = description;
    this.father = father;
    logger.info("Area created with id: {}, description: {}, father: {}", id, description, father);
  }

  public String getId() {
    logger.debug("Getting ID of area: {}", id);
    return id;
  }

  public abstract void acceptVisitor(Visitor visitor);

  public abstract JSONObject toJson(int depth);
}
