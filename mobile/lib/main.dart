import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'providers/auth_provider.dart';
import 'providers/ticket_provider.dart';
import 'services/api_service.dart';
import 'screens/login_screen.dart';
import 'screens/ticket_pool_screen.dart';

/// EN: Application entry point - wires up the shared ApiService and registers
///     AuthProvider / TicketProvider via Provider for app-wide state access.
/// TR: Uygulama giriş noktası - paylaşılan ApiService'i kurar ve AuthProvider /
///     TicketProvider'ı Provider aracılığıyla uygulama geneli durum erişimi için kaydeder.
void main() {
  final apiService = ApiService();

  runApp(
    MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => AuthProvider(apiService)),
        ChangeNotifierProvider(create: (_) => TicketProvider(apiService)),
      ],
      child: const SupportTicketApp(),
    ),
  );
}

class SupportTicketApp extends StatelessWidget {
  const SupportTicketApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Support Ticket System',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        colorSchemeSeed: Colors.indigo,
        scaffoldBackgroundColor: Colors.grey.shade50,
        appBarTheme: const AppBarTheme(centerTitle: false, elevation: 0),
        elevatedButtonTheme: ElevatedButtonThemeData(
          style: ElevatedButton.styleFrom(
            padding: const EdgeInsets.symmetric(vertical: 14),
            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
          ),
        ),
      ),
      home: const _AuthGate(),
    );
  }
}

/// EN: Decides which screen to show first based on whether a session was restored
///     from secure storage - avoids flashing the login screen for already-logged-in users.
/// TR: Güvenli depodan bir oturum geri yüklenip yüklenmediğine göre ilk hangi ekranın
///     gösterileceğine karar verir - zaten giriş yapmış kullanıcılar için login ekranının anlık görünmesini önler.
class _AuthGate extends StatelessWidget {
  const _AuthGate();

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthProvider>();

    if (auth.initializing) {
      return const Scaffold(body: Center(child: CircularProgressIndicator()));
    }

    return auth.isAuthenticated ? const TicketPoolScreen() : const LoginScreen();
  }
}
