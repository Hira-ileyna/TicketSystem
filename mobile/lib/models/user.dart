/// EN: Represents the currently logged-in user, decoded from the login response.
/// TR: Login yanıtından çözümlenen, o anda giriş yapmış kullanıcıyı temsil eder.
class AppUser {
  final int userId;
  final String fullName;
  final String email;
  final String role; // e.g. "ROLE_EMPLOYEE"
  final int? companyId;
  final String? companyName;

  AppUser({
    required this.userId,
    required this.fullName,
    required this.email,
    required this.role,
    this.companyId,
    this.companyName,
  });

  factory AppUser.fromJson(Map<String, dynamic> json) {
    return AppUser(
      userId: json['userId'],
      fullName: json['fullName'],
      email: json['email'],
      role: json['role'],
      companyId: json['companyId'],
      companyName: json['companyName'],
    );
  }

  Map<String, dynamic> toJson() => {
        'userId': userId,
        'fullName': fullName,
        'email': email,
        'role': role,
        'companyId': companyId,
        'companyName': companyName,
      };
}
