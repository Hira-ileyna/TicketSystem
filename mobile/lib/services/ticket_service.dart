import '../models/ticket.dart';
import 'api_service.dart';

/// EN: Ticket-related network calls - pool listing, my-assigned tickets, claiming,
///     status updates and adding notes. Mirrors the backend's TicketController endpoints.
/// TR: Ticket ile ilgili ağ çağrıları - havuz listeleme, üzerimdeki ticketlar, üstlenme,
///     durum güncelleme ve not ekleme. Backend'in TicketController uç noktalarını yansıtır.
class TicketService {
  final ApiService api;
  TicketService(this.api);

  Future<PagedResult<Ticket>> getTicketPool({int page = 0, int size = 20}) async {
    final response = await api.dio
        .get('/tickets/pool', queryParameters: {'page': page, 'size': size});
    return PagedResult.fromJson(response.data, Ticket.fromJson);
  }

  Future<PagedResult<Ticket>> getMyAssignedTickets({int page = 0, int size = 20}) async {
    final response = await api.dio
        .get('/tickets/my-assigned', queryParameters: {'page': page, 'size': size});
    return PagedResult.fromJson(response.data, Ticket.fromJson);
  }

  Future<Ticket> getTicketById(int id) async {
    final response = await api.dio.get('/tickets/$id');
    return Ticket.fromJson(response.data);
  }

  Future<Ticket> claimTicket(int id) async {
    final response = await api.dio.post('/tickets/$id/claim');
    return Ticket.fromJson(response.data);
  }

  Future<Ticket> updateStatus(int id, String status, {String? note}) async {
    final response = await api.dio.patch('/tickets/$id/status', data: {
      'status': status,
      if (note != null) 'note': note,
    });
    return Ticket.fromJson(response.data);
  }

  Future<Ticket> addNote(int id, String note) async {
    final response = await api.dio.post('/tickets/$id/notes', data: {'note': note});
    return Ticket.fromJson(response.data);
  }
}
