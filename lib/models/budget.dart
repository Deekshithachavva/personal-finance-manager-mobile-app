class Budget {
  final int id;
  final double amount;
  final int? categoryId;
  final String? categoryName;
  final String? categoryColor;
  final String? categoryIcon;
  final int userId;
  final DateTime startDate;
  final DateTime endDate;
  final String period;
  final DateTime createdAt;
  final DateTime updatedAt;

  Budget({
    required this.id,
    required this.amount,
    this.categoryId,
    this.categoryName,
    this.categoryColor,
    this.categoryIcon,
    required this.userId,
    required this.startDate,
    required this.endDate,
    required this.period,
    required this.createdAt,
    required this.updatedAt,
  });

  factory Budget.fromJson(Map<String, dynamic> json) {
    return Budget(
      id: json['id'],
      amount: json['amount'].toDouble(),
      categoryId: json['categoryId'],
      categoryName: json['categoryName'],
      categoryColor: json['categoryColor'],
      categoryIcon: json['categoryIcon'],
      userId: json['userId'],
      startDate: DateTime.parse(json['startDate']),
      endDate: DateTime.parse(json['endDate']),
      period: json['period'],
      createdAt: DateTime.parse(json['createdAt']),
      updatedAt: DateTime.parse(json['updatedAt']),
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'amount': amount,
      'categoryId': categoryId,
      'startDate': startDate.toIso8601String(),
      'endDate': endDate.toIso8601String(),
      'period': period,
    };
  }
}