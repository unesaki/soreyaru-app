// models/user.dart

class User {
  final String userId;
  final String displayName;
  final String email;
  final int currentPoints;

  User({
    required this.userId,
    required this.displayName,
    required this.email,
    required this.currentPoints,
  });

  // JSONからUserオブジェクトを生成するファクトリコンストラクタ
  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      userId: json['userId'] ?? '',
      displayName: json['displayName'] ?? 'N/A',
      email: json['email'] ?? 'N/A',
      currentPoints: json['currentPoints'] ?? 0,
    );
  }
}
