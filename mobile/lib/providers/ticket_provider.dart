import 'package:flutter/foundation.dart';
import '../models/ticket.dart';
import '../services/api_service.dart';
import '../services/ticket_service.dart';

/// EN: Holds the "pool" and "my tickets" lists plus loading/error state, so screens
///     stay thin and simply call refresh/claim/updateStatus and rebuild on notifyListeners.
/// TR: "Havuz" ve "üzerimdeki ticketlar" listelerini ve yükleme/hata durumunu tutar;
///     ekranlar sade kalır ve sadece refresh/claim/updateStatus çağırıp notifyListeners ile yeniden çizilir.
class TicketProvider extends ChangeNotifier {
  final TicketService _ticketService;

  TicketProvider(ApiService apiService) : _ticketService = TicketService(apiService);

  List<Ticket> poolTickets = [];
  List<Ticket> myTickets = [];

  bool loadingPool = false;
  bool loadingMy = false;
  String? error;

  Future<void> loadPool() async {
    loadingPool = true;
    error = null;
    notifyListeners();
    try {
      final result = await _ticketService.getTicketPool();
      poolTickets = result.content;
    } catch (e) {
      error = ApiService.extractErrorMessage(e);
    } finally {
      loadingPool = false;
      notifyListeners();
    }
  }

  Future<void> loadMyTickets() async {
    loadingMy = true;
    error = null;
    notifyListeners();
    try {
      final result = await _ticketService.getMyAssignedTickets();
      myTickets = result.content;
    } catch (e) {
      error = ApiService.extractErrorMessage(e);
    } finally {
      loadingMy = false;
      notifyListeners();
    }
  }

  Future<Ticket> getTicketDetail(int id) => _ticketService.getTicketById(id);

  Future<void> claimTicket(int id) async {
    await _ticketService.claimTicket(id);
    await Future.wait([loadPool(), loadMyTickets()]);
  }

  Future<void> updateStatus(int id, String status, {String? note}) async {
    await _ticketService.updateStatus(id, status, note: note);
    await loadMyTickets();
  }

  Future<void> addNote(int id, String note) async {
    await _ticketService.addNote(id, note);
  }
}
