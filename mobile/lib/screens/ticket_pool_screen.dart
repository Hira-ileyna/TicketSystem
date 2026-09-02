import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../models/ticket.dart';
import '../providers/auth_provider.dart';
import '../providers/ticket_provider.dart';
import '../widgets/ticket_list_item.dart';
import 'ticket_detail_screen.dart';
import 'login_screen.dart';

/// EN: Main screen after login - two tabs: "Pool" (unassigned OPEN tickets any
///     employee can claim) and "My Tickets" (tickets currently assigned to me).
///     Both lists support pull-to-refresh.
/// TR: Girişten sonraki ana ekran - iki sekme: "Havuz" (herhangi bir çalışanın
///     üstlenebileceği atanmamış OPEN ticketlar) ve "Üzerimdeki İşler" (bana atanmış
///     ticketlar). Her iki liste de aşağı çekerek yenilemeyi destekler.
class TicketPoolScreen extends StatefulWidget {
  const TicketPoolScreen({super.key});

  @override
  State<TicketPoolScreen> createState() => _TicketPoolScreenState();
}

class _TicketPoolScreenState extends State<TicketPoolScreen> with SingleTickerProviderStateMixin {
  late final TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 2, vsync: this);

    // EN: Load both lists as soon as the screen mounts / TR: Ekran açılır açılmaz her iki listeyi de yükle
    WidgetsBinding.instance.addPostFrameCallback((_) {
      final ticketProvider = context.read<TicketProvider>();
      ticketProvider.loadPool();
      ticketProvider.loadMyTickets();
    });
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  Future<void> _openDetail(Ticket ticket) async {
    await Navigator.of(context).push(
      MaterialPageRoute(builder: (_) => TicketDetailScreen(ticketId: ticket.id)),
    );
    // EN: Refresh both lists after returning from detail (in case status changed)
    // TR: Detaydan dönüldüğünde her iki listeyi de yenile (durum değişmiş olabilir)
    if (!mounted) return;
    final ticketProvider = context.read<TicketProvider>();
    ticketProvider.loadPool();
    ticketProvider.loadMyTickets();
  }

  Future<void> _handleLogout() async {
    await context.read<AuthProvider>().logout();
    if (!mounted) return;
    Navigator.of(context).pushAndRemoveUntil(
      MaterialPageRoute(builder: (_) => const LoginScreen()),
      (route) => false,
    );
  }

  @override
  Widget build(BuildContext context) {
    final user = context.watch<AuthProvider>().user;

    return Scaffold(
      appBar: AppBar(
        title: Text(user?.companyName ?? 'Support Tickets'),
        bottom: TabBar(
          controller: _tabController,
          tabs: const [
            Tab(text: 'Pool'),
            Tab(text: 'My Tickets'),
          ],
        ),
        actions: [
          IconButton(icon: const Icon(Icons.logout), onPressed: _handleLogout),
        ],
      ),
      body: TabBarView(
        controller: _tabController,
        children: [
          _PoolTab(onTapTicket: _openDetail),
          _MyTicketsTab(onTapTicket: _openDetail),
        ],
      ),
    );
  }
}

/// EN: "Pool" tab content - unassigned tickets waiting to be claimed.
/// TR: "Havuz" sekmesi içeriği - üstlenilmeyi bekleyen atanmamış ticketlar.
class _PoolTab extends StatelessWidget {
  final void Function(Ticket) onTapTicket;
  const _PoolTab({required this.onTapTicket});

  @override
  Widget build(BuildContext context) {
    final ticketProvider = context.watch<TicketProvider>();

    return RefreshIndicator(
      onRefresh: () => context.read<TicketProvider>().loadPool(),
      child: _buildBody(
        loading: ticketProvider.loadingPool,
        tickets: ticketProvider.poolTickets,
        emptyMessage: 'Pool is empty — no unassigned tickets right now.',
        onTapTicket: onTapTicket,
      ),
    );
  }

  Widget _buildBody({
    required bool loading,
    required List<Ticket> tickets,
    required String emptyMessage,
    required void Function(Ticket) onTapTicket,
  }) {
    if (loading && tickets.isEmpty) {
      return const Center(child: CircularProgressIndicator());
    }
    if (tickets.isEmpty) {
      return ListView(
        // EN: ListView (not Center) so pull-to-refresh still works on an empty list
        // TR: Boş listede de aşağı çekerek yenileme çalışsın diye Center yerine ListView
        children: [
          const SizedBox(height: 120),
          Center(child: Text(emptyMessage, style: TextStyle(color: Colors.grey.shade500))),
        ],
      );
    }
    return ListView.builder(
      padding: const EdgeInsets.symmetric(vertical: 8),
      itemCount: tickets.length,
      itemBuilder: (context, index) {
        final ticket = tickets[index];
        return TicketListItem(ticket: ticket, onTap: () => onTapTicket(ticket));
      },
    );
  }
}

/// EN: "My Tickets" tab content - tickets currently assigned to the logged-in employee.
/// TR: "Üzerimdeki İşler" sekmesi içeriği - giriş yapan çalışana atanmış ticketlar.
class _MyTicketsTab extends StatelessWidget {
  final void Function(Ticket) onTapTicket;
  const _MyTicketsTab({required this.onTapTicket});

  @override
  Widget build(BuildContext context) {
    final ticketProvider = context.watch<TicketProvider>();

    return RefreshIndicator(
      onRefresh: () => context.read<TicketProvider>().loadMyTickets(),
      child: ticketProvider.loadingMy && ticketProvider.myTickets.isEmpty
          ? const Center(child: CircularProgressIndicator())
          : ticketProvider.myTickets.isEmpty
              ? ListView(
                  children: [
                    const SizedBox(height: 120),
                    Center(
                      child: Text('Nothing assigned to you yet.',
                          style: TextStyle(color: Colors.grey.shade500)),
                    ),
                  ],
                )
              : ListView.builder(
                  padding: const EdgeInsets.symmetric(vertical: 8),
                  itemCount: ticketProvider.myTickets.length,
                  itemBuilder: (context, index) {
                    final ticket = ticketProvider.myTickets[index];
                    return TicketListItem(ticket: ticket, onTap: () => onTapTicket(ticket));
                  },
                ),
    );
  }
}
