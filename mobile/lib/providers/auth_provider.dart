import 'package:flutter/foundation.dart';
import '../models/user.dart';
import '../services/api_service.dart';
import '../services/auth_service.dart';
import '../services/secure_storage_service.dart';

/// EN: App-wide authentication state. Holds the current AppUser (or null when
///     logged out), restores the session from secure storage on startup, and
///     reacts to 401 responses raised by [ApiService.onUnauthorized] with a forced logout.
/// TR: Uygulama genelinde kimlik doğrulama durumu. Mevcut AppUser'ı (çıkış yapıldığında
///     null) tutar, açılışta oturumu güvenli depodan geri yükler ve
///     [ApiService.onUnauthorized] tarafından tetiklenen 401 yanıtlarına zorla çıkışla tepki verir.
class AuthProvider extends ChangeNotifier {
  final ApiService apiService;
  final AuthService _authService;
  final SecureStorageService _storage = SecureStorageService();

  AppUser? _user;
  bool _initializing = true;

  AuthProvider(this.apiService) : _authService = AuthService(apiService) {
    apiService.onUnauthorized = logout;
    _restoreSession();
  }

  AppUser? get user => _user;
  bool get isAuthenticated => _user != null;
  bool get initializing => _initializing;

  Future<void> _restoreSession() async {
    final token = await _storage.getToken();
    final userJson = await _storage.getUserJson();
    if (token != null && userJson != null) {
      _user = _authService.decodeUser(userJson);
    }
    _initializing = false;
    notifyListeners();
  }

  Future<void> login(String email, String password) async {
    final result = await _authService.login(email, password);
    final token = result['token'] as String;
    final user = result['user'] as AppUser;

    await _storage.saveToken(token);
    await _storage.saveUserJson(_authService.encodeUser(user));

    _user = user;
    notifyListeners();
  }

  Future<void> logout() async {
    await _storage.clear();
    _user = null;
    notifyListeners();
  }
}
