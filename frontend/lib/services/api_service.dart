// services/api_service.dart
import 'dart:convert';
import 'package:http/http.dart' as http;
import 'package:frontend/models/user.dart';
import 'package:frontend/models/rule.dart';

class ApiService {
  // バックエンドのベースURL (環境に合わせて変更)
  final String _baseUrl = 'http://localhost:8080/api/v1';

  // ★★★ 認証トークン ★★★
  // 'user-token' -> 一般ユーザー
  // 'admin-token' -> 管理者
  // テストする役割に応じてこの値を変更してください。
  final String _token = 'user-token';

  // ヘッダーを生成
  Map<String, String> get _headers => {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $_token',
      };

  // 自分のユーザー情報を取得
  Future<User> fetchUser() async {
    final response = await http.get(
      Uri.parse('$_baseUrl/users/me'),
      headers: _headers,
    );

    if (response.statusCode == 200) {
      return User.fromJson(jsonDecode(utf8.decode(response.bodyBytes)));
    } else {
      throw Exception('Failed to load user');
    }
  }

  // プロフィールを更新
  Future<User> updateUser(String displayName, String email) async {
    final response = await http.patch(
      Uri.parse('$_baseUrl/users/me'),
      headers: _headers,
      body: jsonEncode(<String, String>{
        'displayName': displayName,
        'email': email,
      }),
    );

    if (response.statusCode == 200) {
      return User.fromJson(jsonDecode(utf8.decode(response.bodyBytes)));
    } else {
      throw Exception('Failed to update user');
    }
  }

  // 退会
  Future<void> deleteUser() async {
    final response = await http.delete(
      Uri.parse('$_baseUrl/users/me'),
      headers: _headers,
    );

    if (response.statusCode != 204) {
      throw Exception('Failed to delete user');
    }
  }

  // 【管理者用】全ユーザー一覧を取得
  Future<List<User>> fetchAllUsers(int page) async {
     final response = await http.get(
      Uri.parse('$_baseUrl/users?page=$page&size=20'),
      headers: _headers,
    );

    if (response.statusCode == 200) {
      final data = jsonDecode(utf8.decode(response.bodyBytes));
      final List<dynamic> userList = data['content'];
      return userList.map((json) => User.fromJson(json)).toList();
    } else {
       // 権限がない場合などは403が返る
      throw Exception('Failed to load all users');
    }
  }

  // ルール一覧を取得
  Future<List<Rule>> fetchRules() async {
    final response = await http.get(
      Uri.parse('$_baseUrl/rules'),
      headers: _headers,
    );

    if (response.statusCode == 200) {
      final List<dynamic> ruleList = jsonDecode(utf8.decode(response.bodyBytes));
      return ruleList.map((json) => Rule.fromJson(json)).toList();
    } else {
      throw Exception('Failed to load rules');
    }
  }

  // アクションログを記録
  Future<Map<String, dynamic>> postActionLog(String ruleId, bool isAchieved) async {
    final response = await http.post(
      Uri.parse('$_baseUrl/logs'),
      headers: _headers,
      body: jsonEncode({
        'ruleId': ruleId,
        'isAchieved': isAchieved,
      }),
    );

    if (response.statusCode == 201) {
      return jsonDecode(utf8.decode(response.bodyBytes));
    } else {
      throw Exception('Failed to post action log');
    }
  }
}
