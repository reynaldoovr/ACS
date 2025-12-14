import 'requests.dart' show getTree;
import 'screen_space.dart';
import 'tree.dart';
import 'package:flutter/material.dart';

class ScreenPartition extends StatefulWidget {
  final String id;

  const ScreenPartition({super.key, required this.id});

  @override
  State<ScreenPartition> createState() => _ScreenPartitionState();
}

class _ScreenPartitionState extends State<ScreenPartition> {
  late Future<Tree> futureTree;

  @override
  void initState() {
    super.initState();
    futureTree = getTree(widget.id);
  }

  Widget _buildRow(Area area, int index) {
    assert(area is Partition || area is Space);
    if (area is Partition) {
      return ListTile(
        leading: const Icon(Icons.space_dashboard_outlined),
        title: Text('Partition: ${area.id}'),
        onTap: () => _navigateDownPartition(area.id),
      );
    } else if (area is Space) {
      return ListTile(
        leading: const Icon(Icons.crop_square_outlined),
        title: Text('Space: ${area.id}'),
        onTap: () => _navigateDownSpace(area.id),
      );
    }
    return const SizedBox.shrink();
  }

  void _navigateDownPartition(String childId) {
    Navigator.of(context)
        .push(MaterialPageRoute<void>(
      builder: (context) => ScreenPartition(id: childId),
    ))
        .then((value) {
      setState(() {
        futureTree = getTree(widget.id);
      });
    });
  }

  void _navigateDownSpace(String childId) {
    Navigator.of(context)
        .push(MaterialPageRoute<void>(
      builder: (context) => ScreenSpace(id: childId),
    ))
        .then((value) {
      setState(() {
        futureTree = getTree(widget.id);
      });
    });
  }

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<Tree>(
      future: futureTree,
      builder: (context, snapshot) {
        if (snapshot.connectionState == ConnectionState.waiting) {
          return const Scaffold (
            body: Center(child: CircularProgressIndicator()),
          );
        } else if (snapshot.hasError) {
          return Scaffold(
            body: Center(
              child: Text('Error: ${snapshot.error}'),
            ),
          );
        } else if (snapshot.hasData) {
          final Tree tree = snapshot.data!;
          print("Children: ${tree.root.children}");
          return Scaffold(
            appBar: AppBar(
              title: Text(tree.root.id),
              actions: [
                IconButton(
                  icon: const Icon(Icons.home),
                  onPressed: () {
                    Navigator.of(context).pushAndRemoveUntil(
                      MaterialPageRoute<void>(
                        builder: (context) => const ScreenPartition(id: 'ROOT'),
                      ),
                          (Route<dynamic> route) => false,
                    );
                  },
                ),
              ],
            ),
            body: ListView.separated(
              padding: const EdgeInsets.all(16.0),
              itemCount: tree.root.children.length,
              itemBuilder: (context, index) =>
                  _buildRow(tree.root.children[index], index),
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
