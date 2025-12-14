package basenostates.fita2;

import java.util.ArrayList;

import basenostates.fita1.Area;
import basenostates.fita1.Partition;
import basenostates.fita1.Space;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// This class implements the Visitor pattern to locate a specific area within a building's
// hierarchy by its ID. It traverses both spaces and partitions, identifying the target area
// and collecting all spaces visited during the search.
// The visitor pattern decouples the traversal logic from the area classes.

public class AreaFinderVisitor implements Visitor {

  private final String id;
  private Area foundArea;
  private final ArrayList<Space> spaces;
  private static final Logger logger = LoggerFactory.getLogger(AreaFinderVisitor.class);

  public AreaFinderVisitor(String id) {
    this.id = id;
    this.foundArea = null;
    this.spaces = new ArrayList<>();
  }

  public Area getFoundArea() {
    return foundArea;
  }

  public ArrayList<Space> getSpaces() {
    return spaces;
  }

  @Override
  public void visitSpace(Space space) {
    logger.debug("Visiting Spaces: " + space.getId());
    if (space.getId().equals(id)) {
      logger.info("Area found: " + space.getId());
      foundArea = space;
    }

    spaces.add(space);
    logger.debug("Added Spaces: " + space.getId());
  }

  public void visitPartition(Partition partition) {
    logger.debug("Visiting Partition: " + partition.getId());
    if (partition.getId().equals(id)) {
      logger.info("Area found: " + partition.getId());
      foundArea = partition;
    }
    for (Area child : partition.getAreas()) {
      if (foundArea == null) {
        child.acceptVisitor(this);
      }
    }
  }
}
