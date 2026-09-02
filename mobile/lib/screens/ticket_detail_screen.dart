import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';
import '../models/ticket.dart';
import '../providers/auth_provider.dart';
import '../providers/ticket_provider.dart';
import '../services/api_service.dart';
import '../widgets/status_chip.dart';
import '../widgets/priority_chip.dart';

/// EN: Ticket detail & action screen - shows full description, the activity log
///     timeline, a note-adding field, and status-update action buttons appropriate
///     to the ticket's current state and the logged-in employee's relationship to it.
/// TR: Ticket detay & aksiyon ekranı - tam açıklamayı, aktivite geçmişi zaman
///     çizelgesini, not ekleme alanını ve ticket'ın mevcut durumuna ile çalışanın
///     ticket ile ilişkisine uygun durum güncelleme aksiyon butonlarını gösterir.
class TicketDetailScreen extends StatefulWidget {
  final int ticketId;
  const TicketDetailScreen({super.key, required this.ticketId});

  @override
  State<TicketDetailScreen> createState() => _TicketDetailScreenState();
}

class _TicketDetailScreenState extends State<TicketDetailScreen> {
  Ticket? _ticket;
  bool _loading = true;
  bool _submitting = false;
  String? _error;
  final _noteController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final ticket = await context.read<TicketProvider>().getTicketDetail(widget.ticketId);
      setState(() => _ticket = ticket);
    } catch (e) {
      setState(() => _error = ApiService.extractErrorMessage(e));
    } finally {
      setState(() => _loading = false);
    }
  }

  Future<void> _runAction(Future<void> Function() action) async {
    setState(() {
      _submitting = true;
      _error = null;
    });
    try {
      await action();
      await _load();
    } catch (e) {
      setState(() => _error = ApiService.extractErrorMessage(e));
    } finally {
      setState(() => _submitting = false);
    }
  }

  Future<void> _handleClaim() =>
      _runAction(() => context.read<TicketProvider>().claimTicket(widget.ticketId));

  Future<void> _handleResolve() => _runAction(() =>
      context.read<TicketProvider>().updateStatus(widget.ticketId, 'RESOLVED', note: 'Marked as resolved'));

  Future<void> _handleClose() => _runAction(() =>
      context.read<TicketProvider>().updateStatus(widget.ticketId, 'CLOSED', note: 'Ticket closed'));

  Future<void> _handleAddNote() async {
    final text = _noteController.text.trim();
    if (text.isEmpty) return;
    await _runAction(() => context.read<TicketProvider>().addNote(widget.ticketId, text));
    _noteController.clear();
  }

  @override
  Widget build(BuildContext context) {
    final user = context.watch<AuthProvider>().user;

    return Scaffold(
      appBar: AppBar(title: Text(_ticket != null ? '#${_ticket!.id}' : 'Ticket')),
      body: _loading
          ? const Center(child: CircularProgressIndicator())
          : _ticket == null
              ? Center(child: Text(_error ?? 'Ticket not found'))
              : _buildBody(user?.userId),
    );
  }

  Widget _buildBody(int? currentUserId) {
    final ticket = _ticket!;
    final isMine = ticket.assignedToId == currentUserId;
    final canClaim = ticket.assignedToId == null && ticket.status == 'OPEN';
    final canResolve = isMine && ticket.status == 'IN_PROGRESS';
    final canClose = isMine && ticket.status == 'RESOLVED';

    return RefreshIndicator(
      onRefresh: _load,
      child: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Text(ticket.title, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Wrap(spacing: 8, children: [
            StatusChip(status: ticket.status),
            PriorityChip(priority: ticket.priority),
          ]),
          const SizedBox(height: 16),

          _sectionLabel('Description'),
          Text(ticket.description, style: const TextStyle(fontSize: 14)),
          const SizedBox(height: 16),

          Row(
            children: [
              Expanded(child: _infoTile('Created By', ticket.createdByName)),
              Expanded(child: _infoTile('Assigned To', ticket.assignedToName ?? '— Unassigned —')),
            ],
          ),
          const SizedBox(height: 16),

          if (_error != null)
            Container(
              width: double.infinity,
              margin: const EdgeInsets.only(bottom: 12),
              padding: const EdgeInsets.all(10),
              decoration: BoxDecoration(color: Colors.red.shade50, borderRadius: BorderRadius.circular(8)),
              child: Text(_error!, style: TextStyle(color: Colors.red.shade700, fontSize: 13)),
            ),

          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: [
              if (canClaim)
                _actionButton('Claim Ticket', Colors.indigo, _handleClaim),
              if (canResolve)
                _actionButton('Mark as Resolved', Colors.green, _handleResolve),
              if (canClose)
                _actionButton('Close Ticket', Colors.blueGrey, _handleClose),
            ],
          ),

          const SizedBox(height: 24),
          _sectionLabel('Activity Log'),
          ...ticket.logs.map((log) => _logEntry(log.userName, log.action, log.note, log.createdAt)),

          const SizedBox(height: 24),
          _sectionLabel('Add a Note'),
          Row(
            children: [
              Expanded(
                child: TextField(
                  controller: _noteController,
                  decoration: const InputDecoration(
                    hintText: 'Write a comment...',
                    border: OutlineInputBorder(),
                    contentPadding: EdgeInsets.symmetric(horizontal: 12, vertical: 10),
                  ),
                ),
              ),
              const SizedBox(width: 8),
              IconButton.filled(
                onPressed: _submitting ? null : _handleAddNote,
                icon: const Icon(Icons.send),
              ),
            ],
          ),
          const SizedBox(height: 40),
        ],
      ),
    );
  }

  Widget _sectionLabel(String text) => Padding(
        padding: const EdgeInsets.only(bottom: 6),
        child: Text(text.toUpperCase(),
            style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold, color: Colors.grey.shade500, letterSpacing: 0.5)),
      );

  Widget _infoTile(String label, String value) => Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _sectionLabel(label),
          Text(value, style: const TextStyle(fontSize: 14)),
        ],
      );

  Widget _actionButton(String label, MaterialColor color, VoidCallback onPressed) {
    return ElevatedButton(
      onPressed: _submitting ? null : onPressed,
      style: ElevatedButton.styleFrom(backgroundColor: color, foregroundColor: Colors.white),
      child: Text(label),
    );
  }

  Widget _logEntry(String userName, String action, String? note, DateTime createdAt) {
    final formatted = DateFormat('MMM d, HH:mm').format(createdAt);
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            margin: const EdgeInsets.only(top: 4, right: 10),
            width: 8, height: 8,
            decoration: const BoxDecoration(color: Colors.indigo, shape: BoxShape.circle),
          ),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text.rich(TextSpan(children: [
                  TextSpan(text: userName, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13)),
                  TextSpan(text: ' · $action', style: TextStyle(color: Colors.grey.shade500, fontSize: 13)),
                ])),
                if (note != null && note.isNotEmpty)
                  Text(note, style: const TextStyle(fontSize: 13)),
                Text(formatted, style: TextStyle(fontSize: 11, color: Colors.grey.shade400)),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
