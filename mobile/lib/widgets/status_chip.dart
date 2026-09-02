import 'package:flutter/material.dart';

/// EN: Small colored chip representing a ticket's status. / TR: Ticket durumunu temsil eden küçük renkli chip.
class StatusChip extends StatelessWidget {
  final String status;
  const StatusChip({super.key, required this.status});

  Color _bgColor() {
    switch (status) {
      case 'OPEN':
        return Colors.blue.shade50;
      case 'IN_PROGRESS':
        return Colors.amber.shade50;
      case 'RESOLVED':
        return Colors.green.shade50;
      case 'CLOSED':
        return Colors.grey.shade200;
      default:
        return Colors.grey.shade100;
    }
  }

  Color _textColor() {
    switch (status) {
      case 'OPEN':
        return Colors.blue.shade700;
      case 'IN_PROGRESS':
        return Colors.amber.shade800;
      case 'RESOLVED':
        return Colors.green.shade700;
      case 'CLOSED':
        return Colors.grey.shade600;
      default:
        return Colors.grey.shade700;
    }
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(color: _bgColor(), borderRadius: BorderRadius.circular(20)),
      child: Text(
        status.replaceAll('_', ' '),
        style: TextStyle(fontSize: 11, fontWeight: FontWeight.w600, color: _textColor()),
      ),
    );
  }
}
