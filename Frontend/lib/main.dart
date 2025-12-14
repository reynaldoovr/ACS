import 'package:flutter/material.dart';
import 'screen_partition.dart';
import 'screen_space.dart';
import 'screen_blank.dart';
import 'screen_thedrawer.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
   return MaterialApp(
      title:'ACS',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.blue),
        useMaterial3: true,
        textTheme: const TextTheme(
          bodyMedium: TextStyle(fontSize: 20),
        ),
      ),
     home: const ScreenTheDrawer(),
   );
  }
}

