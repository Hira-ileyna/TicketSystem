/// EN: A single activity/history entry in a ticket's timeline.
/// TR: Bir ticket'ın zaman çizelgesindeki tekil aktivite/geçmiş kaydı.
class TicketLog {
  final int id;
  final int userId;
  final String userName;
  final String action;
  final String? note;
  final DateTime createdAt;

  TicketLog({
    required this.id,
    required this.userId,
    required this.userName,
    required this.action,
    this.note,
    required this.createdAt,
  });

  factory TicketLog.fromJson(Map<String, dynamic> json) {
    return TicketLog(
      id: json['id'],
      userId: json['userId'],
      userName: json['userName'],
      action: json['action'],
      note: json['note'],
      createdAt: DateTime.parse(json['createdAt']),
    );
  }
}

/// EN: Core Ticket domain model shared across the pool, my-tickets, and detail screens.
/// TR: Havuz, üzerimdeki işler ve detay ekranları arasında paylaşılan ana Ticket domain modeli.
class Ticket {
  final int id;
  final String title;
  final String description;
  final String status;   // OPEN, IN_PROGRESS, RESOLVED, CLOSED
  final String priority; // LOW, MEDIUM, HIGH, CRITICAL
  final int companyId;
  final int createdById;
  final String createdByName;
  final int? assignedToId;
  final String? assignedToName;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? resolvedAt;
  final int? resolutionTimeMinutes;
  final List<TicketLog> logs;

  Ticket({
    required this.id,
    required this.title,
    required this.description,
    required this.status,
    required this.priority,
    required this.companyId,
    required this.createdById,
    required this.createdByName,
    this.assignedToId,
    this.assignedToName,
    required this.createdAt,
    required this.updatedAt,
    this.resolvedAt,
    this.resolutionTimeMinutes,
    this.logs = const [],
  });

  factory Ticket.fromJson(Map<String, dynamic> json) {
    return Ticket(
      id: json['id'],
      title: json['title'],
      description: json['description'],
      status: json['status'],
      priority: json['priority'],
      companyId: json['companyId'],
      createdById: json['createdById'],
      createdByName: json['createdByName'],
      assignedToId: json['assignedToId'],
      assignedToName: json['assignedToName'],
      createdAt: DateTime.parse(json['createdAt']),
      updatedAt: DateTime.parse(json['updatedAt']),
      resolvedAt: json['resolvedAt'] != null ? DateTime.parse(json['resolvedAt']) : null,
      resolutionTimeMinutes: json['resolutionTimeMinutes'],
      logs: (json['logs'] as List<dynamic>? ?? [])
          .map((e) => TicketLog.fromJson(e))
          .toList(),
    );
  }
}

/// EN: Generic paged wrapper matching the backend's PageResponseDTO shape.
/// TR: Backend'in PageResponseDTO yapısıyla eşleşen genel sayfalama sarmalayıcısı.
class PagedResult<T> {
  final List<T> content;
  final int pageNumber;
  final int totalPages;
  final bool last;

  PagedResult({
    required this.content,
    required this.pageNumber,
    required this.totalPages,
    required this.last,
  });

  factory PagedResult.fromJson(
      Map<String, dynamic> json, T Function(Map<String, dynamic>) fromJsonT) {
    return PagedResult(
      content: (json['content'] as List<dynamic>)
          .map((e) => fromJsonT(e as Map<String, dynamic>))
          .toList(),
      pageNumber: json['pageNumber'],
      totalPages: json['totalPages'],
      last: json['last'],
    );
  }
}
