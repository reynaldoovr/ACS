abstract class Area {
  String id;
  List<dynamic> children;

  Area(this.id, this.children);
}

class Partition extends Area {
  Partition(String id, List<Area> children) : super(id, children);
}

class Space extends Area {
  Space(String id, List<Door> children) : super(id, children);
}

class Door {
  String id;
  bool closed;
  String state;

  Door({required this.id, this.state = "unlocked", this.closed = true});

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'state': state,
      'closed': closed,
    };
  }
}

class Tree {
  late Area root;

  Tree(Map<String, dynamic> dec) {
    if (dec['class'] == "partition") {
      List<Area> children = <Area>[];
      for (var areaMap in dec['area'] ?? []) {
        if (areaMap['class'] == "partition") {
          children.add(
            Partition(areaMap['id'], <Area>[]),
          );
        } else if (areaMap['class'] == "space") {
          children.add(
            Space(areaMap['id'], <Door>[]),
          );
        } else {
          assert(false, "Unknown area class in JSON");
        }
      }
      root = Partition(dec['id'], children);
    } else if (dec['class'] == "space") {
      List<Door> children = <Door>[];
      for (var doorMap in dec['access_doors'] ?? []) {
        children.add(Door(
          id: doorMap['id'],
          state: doorMap['state'],
          closed: doorMap['closed'],
        ));
      }
      root = Space(dec['id'], children);
    } else {
      assert(false, "Unknown node class in JSON");
    }
  }
}
