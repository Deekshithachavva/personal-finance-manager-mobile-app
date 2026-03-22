class Expense {
  final int id;
  final double amount;
  final String description;
  final int categoryId;
  final String categoryName;
  final String categoryColor;
  final String categoryIcon;
  final int userId;
  final DateTime date;
  final DateTime createdAt;
  final DateTime updatedAt;
  final bool recurring;
  final String? recurrenceType;
  final DateTime? recurrenceEndDate;

  Expense({
    required this.id,
    required this.amount,
    required this.description,
    required this.categoryId,
    required this.categoryName,
    required this.categoryColor,
    required this.categoryIcon,
    required this.userId,
    required this.date,
    required this.createdAt,
    required this.updatedAt,
    required this.recurring,
    this.recurrenceType,
    this.recurrenceEndDate,
  });

  factory Expense.fromJson(Map<String, dynamic> json) {
    return Expense(
      id: json['id'],
      amount: json['amount'].toDouble(),
      description: json['description'],
      categoryId: json['categoryId'],
      categoryName: json['categoryName'],
      categoryColor: json['categoryColor'],
      categoryIcon: json['categoryIcon'],
      userId: json['userId'],
      date: DateTime.parse(json['date']),
      createdAt: DateTime.parse(json['createdAt']),
      updatedAt: DateTime.parse(json['updatedAt']),
      recurring: json['recurring'] ?? false,
      recurrenceType: json['recurrenceType'],
      recurrenceEndDate: json['recurrenceEndDate'] != null 
          ? DateTime.parse(json['recurrenceEndDate']) 
          : null,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'amount': amount,
      'description': description,
      'categoryId': categoryId,
      'date': date.toIso8601String(),
      'recurring': recurring,
      'recurrenceType': recurrenceType,
      'recurrenceEndDate': recurrenceEndDate?.toIso8601String(),
    };
  }
}