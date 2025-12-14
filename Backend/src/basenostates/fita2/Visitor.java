package basenostates.fita2;

import basenostates.fita1.Partition;
import basenostates.fita1.Space;

// Defines the interface for Visitor pattern, enabling operations
// on Space and Partition objects, separates algorithm from the object structure.
public interface Visitor {
  void visitSpace(Space space);

  void visitPartition(Partition partition);
}
