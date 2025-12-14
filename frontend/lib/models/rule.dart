// lib/models/rule.dart

class Rule {
  final String ruleId;
  final String title;
  final int pointsReward;
  final bool isActive;
  final String triggerCondition;
  final String actionTask;

  Rule({
    required this.ruleId,
    required this.title,
    required this.pointsReward,
    required this.isActive,
    required this.triggerCondition,
    required this.actionTask,
  });

  factory Rule.fromJson(Map<String, dynamic> json) {
    return Rule(
      ruleId: json['ruleId'] ?? '',
      title: json['title'] ?? 'N/A',
      pointsReward: json['pointsReward'] ?? 0,
      isActive: json['isActive'] ?? false,
      triggerCondition: json['triggerCondition'] ?? '',
      actionTask: json['actionTask'] ?? '',
    );
  }
}
