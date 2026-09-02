import 'package:dio/dio.dart';
import '../utils/api_constants.dart';
import 'secure_storage_service.dart';

/// EN: Central Dio-based HTTP client. An interceptor automatically attaches the
///     JWT Bearer token to every outgoing request, and a global 401 handler is
///     exposed via [onUnauthorized] so the UI layer can react (e.g. force logout).
/// TR: Dio tabanlı merkezi HTTP istemcisi. Bir interceptor her giden isteğe otomatik
///     olarak JWT Bearer token ekler; [onUnauthorized] üzerinden global bir 401
///     yakalayıcı sunulur, böylece UI katmanı tepki verebilir (örn. zorla çıkış).
class ApiService {
  final Dio dio;
  final SecureStorageService _storage = SecureStorageService();

  /// EN: Called whenever the server responds 401 (expired/invalid token).
  /// TR: Sunucu 401 döndürdüğünde (süresi dolmuş/geçersiz token) çağrılır.
  void Function()? onUnauthorized;

  ApiService()
      : dio = Dio(BaseOptions(
          baseUrl: ApiConstants.baseUrl,
          connectTimeout: const Duration(seconds: 15),
          receiveTimeout: const Duration(seconds: 15),
          headers: {'Content-Type': 'application/json'},
        )) {
    dio.interceptors.add(InterceptorsWrapper(
      onRequest: (options, handler) async {
        final token = await _storage.getToken();
        if (token != null) {
          options.headers['Authorization'] = 'Bearer $token';
        }
        handler.next(options);
      },
      onError: (DioException error, handler) {
        if (error.response?.statusCode == 401 || error.response?.statusCode == 403) {
          onUnauthorized?.call();
        }
        handler.next(error);
      },
    ));
  }

  /// EN: Extracts a human-readable error message from a DioException, falling back
  ///     to a generic message when the backend didn't provide a structured error body.
  /// TR: Bir DioException'dan okunabilir hata mesajı çıkarır; backend yapılandırılmış
  ///     bir hata gövdesi vermediyse genel bir mesaja geri döner.
  static String extractErrorMessage(Object error) {
    if (error is DioException) {
      final data = error.response?.data;
      if (data is Map && data['message'] != null) {
        return data['message'].toString();
      }
      return error.message ?? 'Network error';
    }
    return error.toString();
  }
}
