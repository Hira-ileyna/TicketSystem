import 'package:flutter_secure_storage/flutter_secure_storage.dart';

/// EN: Wraps flutter_secure_storage to persist the JWT token and cached user JSON
///     using the platform Keychain (iOS) / Keystore (Android) instead of plain
///     SharedPreferences, protecting the token from being read by other apps.
/// TR: JWT token'ı ve önbelleğe alınmış kullanıcı JSON'ını, düz SharedPreferences
///     yerine platform Keychain (iOS) / Keystore (Android) kullanarak saklamak için
///     flutter_secure_storage'ı sarmalar; bu sayede token diğer uygulamalarca okunamaz.
class SecureStorageService {
  static const _storage = FlutterSecureStorage();

  static const _tokenKey = 'auth_token';
  static const _userKey = 'auth_user';

  Future<void> saveToken(String token) => _storage.write(key: _tokenKey, value: token);

  Future<String?> getToken() => _storage.read(key: _tokenKey);

  Future<void> saveUserJson(String userJson) => _storage.write(key: _userKey, value: userJson);

  Future<String?> getUserJson() => _storage.read(key: _userKey);

  Future<void> clear() async {
    await _storage.delete(key: _tokenKey);
    await _storage.delete(key: _userKey);
  }
}
