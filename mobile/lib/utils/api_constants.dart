/// EN: Centralized API configuration. Change [baseUrl] to point at your backend.
///     Use 10.0.2.2 instead of localhost when running on the Android emulator.
/// TR: Merkezi API yapılandırması. Backend'inize yönlendirmek için [baseUrl]'i değiştirin.
///     Android emulator'de çalışırken localhost yerine 10.0.2.2 kullanın.
class ApiConstants {
  static const String baseUrl = 'http://10.0.2.2:8081/api';

  // EN: iOS simulator / physical device on same network - uncomment as needed
  // TR: iOS simulator / aynı ağdaki gerçek cihaz - gerektiğinde yorumdan çıkarın
  // static const String baseUrl = 'http://localhost:8081/api';
  // static const String baseUrl = 'http://192.168.1.X:8081/api';
}
