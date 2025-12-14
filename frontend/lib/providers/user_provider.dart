// providers/user_provider.dart
import 'package:flutter/material.dart';
import 'package:frontend/models/user.dart';
import 'package:frontend/services/api_service.dart';

class UserProvider with ChangeNotifier {
  final ApiService _apiService = ApiService();

  User? _user;
  User? get user => _user;

  bool _isLoading = false;
  bool get isLoading => _isLoading;

  String? _errorMessage;
  String? get errorMessage => _errorMessage;

  UserProvider() {
    // プロバイダが初期化されたら、すぐにユーザー情報を取得
    fetchUser();
  }

  Future<void> fetchUser() async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _user = await _apiService.fetchUser();
    } catch (e) {
      _errorMessage = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<bool> updateUser(String displayName, String email) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _user = await _apiService.updateUser(displayName, email);
      return true; // 成功
    } catch (e) {
      _errorMessage = e.toString();
      return false; // 失敗
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<bool> deleteUser() async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      await _apiService.deleteUser();
      _user = null; // ユーザー情報をクリア
      return true; // 成功
    } catch (e) {
      _errorMessage = e.toString();
      return false; // 失敗
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  // アクション記録後などに、ポイント表示のみを効率的に更新する
  void updatePoints(int newPoints) {
    if (_user != null) {
      _user = User(
        userId: _user!.userId,
        displayName: _user!.displayName,
        email: _user!.email,
        currentPoints: newPoints,
      );
      notifyListeners();
    }
  }
}
