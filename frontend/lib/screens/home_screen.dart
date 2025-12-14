// screens/home_screen.dart
import 'package:flutter/material.dart';
import 'package:frontend/models/rule.dart';
import 'package:frontend/providers/rule_provider.dart';
import 'package:frontend/providers/user_provider.dart';
import 'package:provider/provider.dart';

class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('ホーム'),
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          await Provider.of<UserProvider>(context, listen: false).fetchUser();
          await Provider.of<RuleProvider>(context, listen: false).fetchRules();
        },
        child: const SingleChildScrollView(
          physics: AlwaysScrollableScrollPhysics(),
          padding: EdgeInsets.all(16.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _UserInfoHeader(),
              SizedBox(height: 24),
              _RuleList(),
            ],
          ),
        ),
      ),
    );
  }
}

class _UserInfoHeader extends StatelessWidget {
  const _UserInfoHeader();

  @override
  Widget build(BuildContext context) {
    return Consumer<UserProvider>(
      builder: (context, userProvider, child) {
        if (userProvider.isLoading && userProvider.user == null) {
          return const Center(child: CircularProgressIndicator());
        }
        if (userProvider.user == null) {
          return const Center(child: Text('ユーザー情報の取得に失敗しました。'));
        }
        final user = userProvider.user!;
        return Card(
          clipBehavior: Clip.antiAlias,
          child: Padding(
            padding: const EdgeInsets.all(16.0),
            child: Row(
              children: [
                const Icon(Icons.account_circle, size: 48, color: Colors.blueAccent),
                const SizedBox(width: 16),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(user.displayName, style: Theme.of(context).textTheme.titleLarge),
                    Text(user.email, style: Theme.of(context).textTheme.bodySmall),
                  ],
                ),
                const Spacer(),
                Column(
                  children: [
                    const Text('Points'),
                    Text(
                      user.currentPoints.toString(),
                      style: Theme.of(context).textTheme.headlineMedium?.copyWith(fontWeight: FontWeight.bold),
                    ),
                  ],
                )
              ],
            ),
          ),
        );
      },
    );
  }
}

class _RuleList extends StatelessWidget {
  const _RuleList();

  @override
  Widget build(BuildContext context) {
    return Consumer<RuleProvider>(
      builder: (context, ruleProvider, child) {
        if (ruleProvider.isLoading) {
          return const Center(child: CircularProgressIndicator());
        }
        if (ruleProvider.errorMessage != null) {
          return Center(child: Text('エラー: ${ruleProvider.errorMessage}'));
        }
        if (ruleProvider.activeRules.isEmpty) {
          return const Center(child: Text('実行できるルールがありません。'));
        }

        return Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('今日の習慣ルール', style: Theme.of(context).textTheme.headlineSmall),
            const SizedBox(height: 8),
            ListView.builder(
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              itemCount: ruleProvider.activeRules.length,
              itemBuilder: (context, index) {
                final rule = ruleProvider.activeRules[index];
                return _RuleListItem(rule: rule);
              },
            ),
          ],
        );
      },
    );
  }
}

class _RuleListItem extends StatelessWidget {
  const _RuleListItem({required this.rule});

  final Rule rule;

  Future<void> _onActionPressed(BuildContext context, bool isAchieved) async {
    final ruleProvider = Provider.of<RuleProvider>(context, listen: false);
    final userProvider = Provider.of<UserProvider>(context, listen: false);

    final result = await ruleProvider.postActionLog(rule.ruleId, isAchieved);
    if (result != null && context.mounted) {
      final newPoints = result['newCurrentPoints'];
      final pointsChanged = result['pointsEarned'];
      userProvider.updatePoints(newPoints);

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('記録しました！ (${pointsChanged > 0 ? '+' : ''}$pointsChanged pt)'),
          duration: const Duration(seconds: 2),
        ),
      );
    } else if (context.mounted) {
       ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('エラー: ${ruleProvider.errorMessage}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.symmetric(vertical: 8.0),
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(rule.title, style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 4),
            Text(
              '${rule.pointsReward} ポイント',
              style: TextStyle(color: Colors.amber[600], fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 16),
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                OutlinedButton(
                  onPressed: () => _onActionPressed(context, false),
                  style: OutlinedButton.styleFrom(side: BorderSide(color: Colors.red.shade700)),
                  child: const Text('失敗'),
                ),
                const SizedBox(width: 8),
                ElevatedButton(
                  onPressed: () => _onActionPressed(context, true),
                  child: const Text('達成'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}
