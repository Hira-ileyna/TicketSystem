import 'package:flutter/material.dart';

/// EN: Small colored chip representing a ticket's priority.
/// TR: Ticket önceliğini temsil eden küçük renkli chip.
class PriorityChip extends StatelessWidget {
  final String priority;
  const PriorityChip({super.key, required this.priority});

  MaterialColor _swatch() {
    switch (priority) {
      case 'LOW':
        return Colors.grey;
      case 'MEDIUM':
        return Colors.lightBlue;
      case 'HIGH':
        return Colors.orange;
      case 'CRITICAL':
        return Colors.red;
      default:
        return Colors.grey;
    }
  }

  @override
  Widget build(BuildContext context) {
    final swatch = _swatch();
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: swatch.shade50,
        borderRadius: BorderRadius.circular(20),
      ),
      child: Text(
        priority,
        style: TextStyle(fontSize: 11, fontWeight: FontWeight.w600, color: swatch.shade700),
      ),
    );
  }
}
