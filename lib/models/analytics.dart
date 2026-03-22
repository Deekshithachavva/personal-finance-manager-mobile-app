class ExpenseSummary {
  final double totalExpenses;
  final double averageDaily;
  final int expenseCount;
  final double minExpense;
  final double maxExpense;
  final double medianExpense;

  ExpenseSummary({
    required this.totalExpenses,
    required this.averageDaily,
    required this.expenseCount,
    required this.minExpense,
    required this.maxExpense,
    required this.medianExpense,
  });

  factory ExpenseSummary.fromJson(Map<String, dynamic> json) {
    return ExpenseSummary(
      totalExpenses: json['totalExpenses'].toDouble(),
      averageDaily: json['averageDaily'].toDouble(),
      expenseCount: json['expenseCount'],
      minExpense: json['minExpense'].toDouble(),
      maxExpense: json['maxExpense'].toDouble(),
      medianExpense: json['medianExpense'].toDouble(),
    );
  }
}

class CategoryBreakdown {
  final int categoryId;
  final String categoryName;
  final String categoryColor;
  final String categoryIcon;
  final double amount;
  final double percentage;

  CategoryBreakdown({
    required this.categoryId,
    required this.categoryName,
    required this.categoryColor,
    required this.categoryIcon,
    required this.amount,
    required this.percentage,
  });

  factory CategoryBreakdown.fromJson(Map<String, dynamic> json) {
    return CategoryBreakdown(
      categoryId: json['categoryId'],
      categoryName: json['categoryName'],
      categoryColor: json['categoryColor'],
      categoryIcon: json['categoryIcon'],
      amount: json['amount'].toDouble(),
      percentage: json['percentage'].toDouble(),
    );
  }
}

class MonthlyTrend {
  final int month;
  final int year;
  final double totalAmount;
  final int expenseCount;

  MonthlyTrend({
    required this.month,
    required this.year,
    required this.totalAmount,
    required this.expenseCount,
  });

  factory MonthlyTrend.fromJson(Map<String, dynamic> json) {
    return MonthlyTrend(
      month: json['month'],
      year: json['year'],
      totalAmount: json['totalAmount'].toDouble(),
      expenseCount: json['expenseCount'],
    );
  }
}

class SpendingInsights {
  final ExpenseSummary expenseSummary;
  final CategoryBreakdown? topCategory;
  final String insight;
  final String recommendation;
  final int categoryCount;

  SpendingInsights({
    required this.expenseSummary,
    this.topCategory,
    required this.insight,
    required this.recommendation,
    required this.categoryCount,
  });

  factory SpendingInsights.fromJson(Map<String, dynamic> json) {
    return SpendingInsights(
      expenseSummary: ExpenseSummary.fromJson(json['expenseSummary']),
      topCategory: json['topCategory'] != null 
          ? CategoryBreakdown.fromJson(json['topCategory']) 
          : null,
      insight: json['insight'],
      recommendation: json['recommendation'],
      categoryCount: json['categoryCount'],
    );
  }
}

class TopCategory {
  final int categoryId;
  final String categoryName;
  final double amount;
  final double percentage;

  TopCategory({
    required this.categoryId,
    required this.categoryName,
    required this.amount,
    required this.percentage,
  });

  factory TopCategory.fromJson(Map<String, dynamic> json) {
    return TopCategory(
      categoryId: json['categoryId'],
      categoryName: json['categoryName'],
      amount: json['amount'].toDouble(),
      percentage: json['percentage'].toDouble(),
    );
  }
}

class FrequencyAnalysis {
  final Map<int, int> dayOfWeekFrequency;
  final Map<int, int> hourOfDayFrequency;
  final int mostFrequentDay;
  final int mostFrequentHour;

  FrequencyAnalysis({
    required this.dayOfWeekFrequency,
    required this.hourOfDayFrequency,
    required this.mostFrequentDay,
    required this.mostFrequentHour,
  });

  factory FrequencyAnalysis.fromJson(Map<String, dynamic> json) {
    return FrequencyAnalysis(
      dayOfWeekFrequency: Map<int, int>.from(json['dayOfWeekFrequency']),
      hourOfDayFrequency: Map<int, int>.from(json['hourOfDayFrequency']),
      mostFrequentDay: json['mostFrequentDay'],
      mostFrequentHour: json['mostFrequentHour'],
    );
  }
}

class BudgetVsActual {
  final double budgetedAmount;
  final double actualAmount;
  final double variance;

  BudgetVsActual({
    required this.budgetedAmount,
    required this.actualAmount,
    required this.variance,
  });

  factory BudgetVsActual.fromJson(Map<String, dynamic> json) {
    return BudgetVsActual(
      budgetedAmount: json['budgetedAmount'].toDouble(),
      actualAmount: json['actualAmount'].toDouble(),
      variance: json['variance'].toDouble(),
    );
  }
}

class SavingsRate {
  final double totalIncome;
  final double totalExpenses;
  final double savings;
  final double savingsRate;

  SavingsRate({
    required this.totalIncome,
    required this.totalExpenses,
    required this.savings,
    required this.savingsRate,
  });

  factory SavingsRate.fromJson(Map<String, dynamic> json) {
    return SavingsRate(
      totalIncome: json['totalIncome'].toDouble(),
      totalExpenses: json['totalExpenses'].toDouble(),
      savings: json['savings'].toDouble(),
      savingsRate: json['savingsRate'].toDouble(),
    );
  }
}

class RecurringExpenseAnalysis {
  final int recurringExpenseCount;
  final double totalRecurringAmount;
  final double percentageOfTotal;

  RecurringExpenseAnalysis({
    required this.recurringExpenseCount,
    required this.totalRecurringAmount,
    required this.percentageOfTotal,
  });

  factory RecurringExpenseAnalysis.fromJson(Map<String, dynamic> json) {
    return RecurringExpenseAnalysis(
      recurringExpenseCount: json['recurringExpenseCount'],
      totalRecurringAmount: json['totalRecurringAmount'].toDouble(),
      percentageOfTotal: json['percentageOfTotal'].toDouble(),
    );
  }
}

class YearOverYearComparison {
  final int year;
  final double currentYearTotal;
  final double previousYearTotal;
  final double change;
  final double changePercentage;

  YearOverYearComparison({
    required this.year,
    required this.currentYearTotal,
    required this.previousYearTotal,
    required this.change,
    required this.changePercentage,
  });

  factory YearOverYearComparison.fromJson(Map<String, dynamic> json) {
    return YearOverYearComparison(
      year: json['year'],
      currentYearTotal: json['currentYearTotal'].toDouble(),
      previousYearTotal: json['previousYearTotal'].toDouble(),
      change: json['change'].toDouble(),
      changePercentage: json['changePercentage'].toDouble(),
    );
  }
}

class CategoryTrendAnalysis {
  final String categoryName;
  final String trendDirection;
  final List<MonthlyTrend> monthlyTrends;

  CategoryTrendAnalysis({
    required this.categoryName,
    required this.trendDirection,
    required this.monthlyTrends,
  });

  factory CategoryTrendAnalysis.fromJson(Map<String, dynamic> json) {
    return CategoryTrendAnalysis(
      categoryName: json['categoryName'],
      trendDirection: json['trendDirection'],
      monthlyTrends: List<MonthlyTrend>.from(
        json['monthlyTrends'].map((x) => MonthlyTrend.fromJson(x))
      ),
    );
  }
}

class GoalProgress {
  final String goalType;
  final double targetAmount;
  final double currentAmount;
  final double remainingAmount;
  final double progressPercentage;

  GoalProgress({
    required this.goalType,
    required this.targetAmount,
    required this.currentAmount,
    required this.remainingAmount,
    required this.progressPercentage,
  });

  factory GoalProgress.fromJson(Map<String, dynamic> json) {
    return GoalProgress(
      goalType: json['goalType'],
      targetAmount: json['targetAmount'].toDouble(),
      currentAmount: json['currentAmount'].toDouble(),
      remainingAmount: json['remainingAmount'].toDouble(),
      progressPercentage: json['progressPercentage'].toDouble(),
    );
  }
}