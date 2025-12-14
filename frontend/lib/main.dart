import 'package:flutter/material.dart';
import 'package:frontend/providers/rule_provider.dart';
import 'package:provider/provider.dart';

import 'package:frontend/providers/user_provider.dart';
import 'package:frontend/screens/main_navigation_screen.dart';
import 'package:frontend/screens/profile_screen.dart';
import 'package:frontend/screens/admin/user_list_screen.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    // 複数のProviderをアプリのトップレベルで提供
    return MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (context) => UserProvider()),
        ChangeNotifierProvider(create: (context) => RuleProvider()),
      ],
      child: MaterialApp(
        title: 'SoreYaru',
        debugShowCheckedModeBanner: false,
        theme: ThemeData(
          primarySwatch: Colors.blue,
          useMaterial3: true,
          brightness: Brightness.dark,
          cardTheme: CardThemeData(
            elevation: 2,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(12),
            ),
          ),
          inputDecorationTheme: InputDecorationTheme(
            border: OutlineInputBorder(
              borderRadius: BorderRadius.circular(8),
            ),
          ),
        ),
        // MainNavigationScreenをホームに設定
        home: const MainNavigationScreen(),
        // 直接ルートも定義しておく
        routes: {
          '/profile':(context) => const ProfileScreen(),
          '/admin/users': (context) => const UserListScreen(),
        },
      ),
    );
  }
}