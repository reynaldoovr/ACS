package basenostates.requests;

import basenostates.fita1.Area;
import basenostates.fita1.DirectoryAreas;
import org.json.JSONObject;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
public class RequestChildren implements Request {

  private static final Logger logger = LoggerFactory.getLogger(RequestChildren.class);
  private final String areaId;
  private JSONObject jsonTree; // 1 level tree, root and children

  public RequestChildren(String areaId) {
    this.areaId = areaId;
  }

  public String getAreaId() {
    return areaId;
  }

  @Override
  public JSONObject answerToJson() {
    return jsonTree;
  }

  @Override
  public String toString() {
    return "RequestChildren{areaId=" + areaId + "}";
  }

  public void process() {
    logger.info("Processing get_children request for areaId = {}", areaId);
    Area area = DirectoryAreas.getInstance().findAreaById(areaId);
    if(area == null) {
      logger.warn("Area with id" + areaId + " not found");
      jsonTree = new JSONObject();
      jsonTree.put("error", "Area not found");
    } else {
      jsonTree = area.toJson(1);
      logger.debug("Generated JSON tree for areaId =" + areaId);
    }
  }
}
