import 'requests.dart' show getTree, sendRequest, BASE_URL;
import 'screen_blank.dart';
import 'tree.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

class ScreenSpace extends StatefulWidget {
  final String id;
  const ScreenSpace({super.key, required this.id});

  @override
  _ScreenSpaceState createState() => _ScreenSpaceState();
}

class _ScreenSpaceState extends State<ScreenSpace> {
  late Future<Tree> futureTree;

  // Auxiliar
  final DateTime testDateTime = DateTime(2025, 1, 10, 10, 0);

  @override
  void initState() {
    super.initState();
    futureTree = getTree(widget.id);
  }

  Future<void> lockDoor(Door door) async {
    if (!door.closed) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Door must be closed to lock it')),
      );
      return;
    }

    if (door.state == 'locked') {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Door is already locked')),
      );
      return;
    }

    await lockUnlockDoor(door, 'lock');
  }

  Future<void> unlockDoor(Door door) async {
    if (door.state == 'unlocked') {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Door is already unlocked')),
      );
      return;
    }

    await lockUnlockDoor(door, 'unlock');
  }

  Future<void> openDoor(Door door) async {
    if (door.state == 'locked') {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Door must be unlocked to open it')),
      );
      return;
    }

    if (!door.closed) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Door is already opened')),
      );
      return;
    }

    final DateFormat dateFormatter = DateFormat('yyyy-MM-ddTHH:mm');
    String strNow = dateFormatter.format(DateTime.now());
    // String strNow = dateFormatter.format(testDateTime);
    Uri uri = Uri.parse(
        "$BASE_URL/reader?credential=11343&action=open&datetime=$strNow&doorId=${door.id}");
    try {
      await sendRequest(uri);
      setState(() {
        futureTree = getTree(widget.id);
      });
    } catch (e) {
      print("Error in open the door ${door.id}: $e");
    }
  }

  Future<void> closeDoor(Door door) async {
    if (door.closed) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Door must be opened to close it')),
      );
      return;
    }

    final DateFormat dateFormatter = DateFormat('yyyy-MM-ddTHH:mm');
    String strNow = dateFormatter.format(DateTime.now());
    // String strNow = dateFormatter.format(testDateTime);
    Uri uri = Uri.parse(
        "$BASE_URL/reader?credential=11343&action=close&datetime=$strNow&doorId=${door.id}");
    try {
      await sendRequest(uri);
      setState(() {
        futureTree = getTree(widget.id);
      });
    } catch (e) {
      print("Error in close the door ${door.id}: $e");
    }
  }

  Future<void> lockUnlockDoor(Door door, String action) async {
    assert((action == 'lock') || (action == 'unlock'));
    final DateFormat dateFormatter = DateFormat('yyyy-MM-ddTHH:mm');

    String strNow = dateFormatter.format(DateTime.now());
    // String strNow = dateFormatter.format(testDateTime);

    Uri uri = Uri.parse(
        "$BASE_URL/reader?credential=11343&action=$action&datetime=$strNow&doorId=${door.id}");
    print('$action ${door.id}, uri: $uri');
    try {
      await sendRequest(uri);
      setState(() {
        futureTree = getTree(widget.id);
      });
    } catch (e) {
      print("Error in do $action in the door ${door.id}: $e");
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Error in do $action in the door ${door.id}")),
      );
    }
  }

  Widget _buildDoorIcons(Door door) {
    IconData doorIcon = Icons.sensor_door;
    if (!door.closed) {
      doorIcon = Icons.sensor_door_outlined;
    }
    IconData lockIcon = door.state == 'locked' ? Icons.lock : Icons.lock_open;

    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        IconButton(
          icon: Icon(doorIcon),
          tooltip: (!door.closed) ? 'Close door' : 'Open Door',
          onPressed: () async {
            if (!door.closed) {
              await closeDoor(door);
            } else {
              await openDoor(door);
            }
          },
        ),
        IconButton(
          icon: Icon(lockIcon),
          tooltip: (door.state == 'locked') ? 'Unlock door' : 'Lock Door',
          onPressed: () async {
            if (door.state == 'locked') {
              await unlockDoor(door);
            } else {
              await lockDoor(door);
            }
          },
        )
      ],
    );
  }

  Color _getDoorColor(Door door) {
    if (!door.closed) {
      return Colors.green;
    } else {
      return Colors.red;
    }
  }

  Color _getLockColor(Door door) {
    if (door.state == 'locked') {
      return Colors.red;
    } else {
      return Colors.green;
    }
  }

  IconData _getDoorIcon(Door door) {
    return (!door.closed) ? Icons.sensor_door_outlined : Icons.door_front_door;
  }

  IconData _getLockIcon(Door door) {
    return (door.state == 'locked') ? Icons.lock : Icons.lock_open;
  }

  Widget buildRow(Door door, int index) {
    return ListTile(
      title: Text('Door: ${door.id}'),
      trailing: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          IconButton(
            icon: Icon(
              _getDoorIcon(door),
              color: _getDoorColor(door),
            ),
            tooltip: (!door.closed) ? 'Close door' : 'Open door',
            onPressed: () async {
              if (!door.closed) {
                await closeDoor(door);
              } else {
                await openDoor(door);
              }
            },
          ),
          IconButton(
            icon: Icon(
              _getLockIcon(door),
              color: _getLockColor(door),
            ),
            tooltip: door.state == 'locked' ? 'Unlock door' : 'Lock door',
            onPressed: () async {
              if (door.state == 'locked') {
                await unlockDoor(door);
              } else {
                await lockDoor(door);
              }
            },
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<Tree>(
      future: futureTree,
      builder: (context, snapshot) {
        if (snapshot.connectionState == ConnectionState.waiting) {
          return const Scaffold(
            body: Center(child: CircularProgressIndicator()),
          );
        } else if (snapshot.hasError) {
          return Scaffold(
            body: Center(child: Text('Error: ${snapshot.error}')),
          );
        } else if (snapshot.hasData) {
          final Tree tree = snapshot.data!;
          return Scaffold(
            appBar: AppBar(
              title: Text(tree.root.id),
              actions: [
                IconButton(
                  icon: const Icon(Icons.home),
                  onPressed: () {
                    Navigator.of(context).push(
                      MaterialPageRoute<void>(
                        builder: (context) => const ScreenBlank(),
                      ),
                    );
                  },
                ),
              ],
            ),
            body: ListView.separated(
              padding: const EdgeInsets.all(16.0),
              itemCount: tree.root.children.length,
              itemBuilder: (context, index) =>
                  buildRow(tree.root.children[index], index),
              separatorBuilder: (_, __) => const Divider(),
            ),
          );
        } else {
          return const Scaffold(
            body: Center(child: Text('No data available')),
          );
        }
      },
    );
  }
}
