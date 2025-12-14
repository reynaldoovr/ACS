import 'package:flutter/material.dart';

class ScreenBlank extends StatelessWidget {
  const ScreenBlank({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text ("ACS"),
        backgroundColor: Theme.of(context).colorScheme.primary,
        foregroundColor: Theme.of(context).colorScheme.onPrimary,
      ),
      body: const Center(
        child: Text(
            "This screen is a white screen",
            style: TextStyle(fontSize: 16),
        ),
      ),
    );
  }
}