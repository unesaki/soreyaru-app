// providers/rule_provider.dart
import 'package:flutter/material.dart';
import 'package:frontend/models/rule.dart';
import 'package:frontend/services/api_service.dart';

class RuleProvider with ChangeNotifier {
  final ApiService _apiService = ApiService();

  List<Rule> _rules = [];
  List<Rule> get activeRules => _rules.where((rule) => rule.isActive).toList();

  bool _isLoading = false;
  bool get isLoading => _isLoading;

  String? _errorMessage;
  String? get errorMessage => _errorMessage;

  RuleProvider() {
    fetchRules();
  }

  Future<void> fetchRules() async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _rules = await _apiService.fetchRules();
    } catch (e) {
      _errorMessage = e.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  // アクションを記録し、成功したらUserProviderのポイントを更新する
  Future<Map<String, dynamic>?> postActionLog(String ruleId, bool isAchieved) async {
    try {
      final result = await _apiService.postActionLog(ruleId, isAchieved);
      return result;
    } catch (e) {
      _errorMessage = e.toString();
      notifyListeners();
      return null;
    }
  }
}
