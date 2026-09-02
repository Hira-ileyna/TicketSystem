import 'package:flutter/material.dart';
import '../models/ticket.dart';
import 'status_chip.dart';
import 'priority_chip.dart';

/// EN: Compact list tile representing a single ticket, used in both the pool and
///     "my tickets" screens. Tapping it navigates to the detail screen.
/// TR: Havuz ve "üzerimdeki ticketlar" ekranlarında kullanılan, tek bir ticket'ı
///     temsil eden kompakt liste öğesi. Dokunulduğunda detay ekranına geçer.
class TicketListItem extends StatelessWidget {
  final Ticket ticket;
  final VoidCallback onTap;

  const TicketListItem({super.key, required this.ticket, required this.onTap});

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
      elevation: 0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(12),
        side: BorderSide(color: Colors.grey.shade200),
      ),
      child: InkWell(
        borderRadius: BorderRadius.circular(12),
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                ticket.title,
                style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 15),
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
              const SizedBox(height: 4),
              Text(
                ticket.description,
                style: TextStyle(color: Colors.grey.shade600, fontSize: 13),
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
              ),
              const SizedBox(height: 10),
              Wrap(
                spacing: 8,
                runSpacing: 4,
                crossAxisAlignment: WrapCrossAlignment.center,
                children: [
                  StatusChip(status: ticket.status),
                  PriorityChip(priority: ticket.priority),
                  Text('#${ticket.id}', style: TextStyle(fontSize: 12, color: Colors.grey.shade400)),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
