// screens/admin/user_list_screen.dart
import 'package:flutter/material.dart';
import 'package:frontend/models/user.dart';
import 'package:frontend/services/api_service.dart';

class UserListScreen extends StatefulWidget {
  const UserListScreen({super.key});

  @override
  State<UserListScreen> createState() => _UserListScreenState();
}

class _UserListScreenState extends State<UserListScreen> {
  final ApiService _apiService = ApiService();
  final List<User> _users = [];
  int _page = 0;
  bool _isLoading = false;
  bool _hasMore = true;
  String? _errorMessage;

  final ScrollController _scrollController = ScrollController();

  @override
  void initState() {
    super.initState();
    _fetchUsers();
    _scrollController.addListener(() {
      if (_scrollController.position.pixels == _scrollController.position.maxScrollExtent && !_isLoading) {
        _fetchUsers();
      }
    });
  }

  @override
  void dispose() {
    _scrollController.dispose();
    super.dispose();
  }

  Future<void> _fetchUsers() async {
    if (!_hasMore) return;

    setState(() {
      _isLoading = true;
      _errorMessage = null;
    });

    try {
      final newUsers = await _apiService.fetchAllUsers(_page);
      setState(() {
        if (newUsers.isEmpty) {
          _hasMore = false;
        } else {
          _users.addAll(newUsers);
          _page++;
        }
      });
    } catch (e) {
      setState(() {
        _errorMessage = e.toString();
      });
    } finally {
      setState(() {
        _isLoading = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('ユーザー一覧（管理者）'),
      ),
      body: _buildUserList(),
    );
  }

  Widget _buildUserList() {
    if (_users.isEmpty && _isLoading) {
      return const Center(child: CircularProgressIndicator());
    }
    if (_errorMessage != null) {
      return Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text('エラー: $_errorMessage'),
            const SizedBox(height: 8),
            ElevatedButton(
              onPressed: () {
                _page = 0;
                _users.clear();
                _hasMore = true;
                _fetchUsers();
              },
              child: const Text('再試行'),
            )
          ],
        ),
      );
    }
    if (_users.isEmpty) {
      return const Center(child: Text('ユーザーがいません。'));
    }

    return ListView.builder(
      controller: _scrollController,
      itemCount: _users.length + (_hasMore ? 1 : 0),
      itemBuilder: (context, index) {
        if (index == _users.length) {
          return const Center(child: CircularProgressIndicator());
        }
        final user = _users[index];
        return ListTile(
          leading: CircleAvatar(child: Text(user.displayName.substring(0, 1))),
          title: Text(user.displayName),
          subtitle: Text(user.email),
          trailing: Text('${user.currentPoints} P'),
        );
      },
    );
  }
}
