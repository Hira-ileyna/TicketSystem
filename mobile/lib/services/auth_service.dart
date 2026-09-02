import 'dart:convert';
import '../models/user.dart';
import 'api_service.dart';

/// EN: Authentication network calls - login and building the AppUser from the
///     backend's LoginResponseDTO shape.
/// TR: Kimlik doğrulama ağ çağrıları - login ve backend'in LoginResponseDTO
///     yapısından AppUser oluşturma.
class AuthService {
  final ApiService api;
  AuthService(this.api);

  /// EN: Returns a map with 'token' and 'user' (AppUser) on success.
  /// TR: Başarı durumunda 'token' ve 'user' (AppUser) içeren bir map döner.
  Future<Map<String, dynamic>> login(String email, String password) async {
    final response = await api.dio.post('/auth/login', data: {
      'email': email,
      'password': password,
    });

    final data = response.data as Map<String, dynamic>;
    final token = data['token'] as String;
    final user = AppUser(
      userId: data['userId'],
      fullName: data['fullName'],
      email: data['email'],
      role: data['role'],
      companyId: data['companyId'],
      companyName: data['companyName'],
    );

    return {'token': token, 'user': user};
  }

  String encodeUser(AppUser user) => jsonEncode(user.toJson());

  AppUser decodeUser(String json) => AppUser.fromJson(jsonDecode(json));
}
