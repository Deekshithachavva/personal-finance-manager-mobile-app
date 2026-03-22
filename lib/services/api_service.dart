import 'dart:io' show Platform;
import 'dart:convert';
import 'package:flutter/foundation.dart' show kIsWeb;
import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';
import '../models/user.dart';
import '../models/category.dart';
import '../models/expense.dart';
import '../models/budget.dart';
import '../models/analytics.dart';

class ApiService {
  static String get baseUrl {
    if (kIsWeb) {
      return 'http://localhost:8080/api';
    }

    if (Platform.isAndroid) {
      return 'http://10.0.2.2:8080/api';
    }

    return 'http://localhost:8080/api';
  }

  final http.Client _client = http.Client();

  String _formatDate(DateTime dateTime) =>
      dateTime.toIso8601String().split('T').first;

  // Authentication endpoints
  Future<Map<String, dynamic>> register(User user) async {
    final response = await _client.post(
      Uri.parse('$baseUrl/auth/register'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({
        'username': user.username,
        'email': user.email,
        'password': user.password,
        'firstName': user.firstName,
        'lastName': user.lastName,
        'currency': user.currency,
      }),
    );

    if (response.statusCode == 200 || response.statusCode == 201) {
      final data = jsonDecode(response.body);
      await _saveToken(data['token']);
      return data;
    } else {
      throw Exception(_extractErrorMessage(response));
    }
  }

  Future<Map<String, dynamic>> login(
      String usernameOrEmail, String password) async {
    final response = await _client.post(
      Uri.parse('$baseUrl/auth/login'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({
        'usernameOrEmail': usernameOrEmail,
        'password': password,
      }),
    );

    if (response.statusCode == 200) {
      final data = jsonDecode(response.body);
      await _saveToken(data['token']);
      return data;
    } else {
      throw Exception(_extractErrorMessage(response));
    }
  }

  Future<void> logout() async {
    await _clearToken();
  }

  // User endpoints
  Future<User> getUserProfile() async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse('$baseUrl/users/profile'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      return User.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Failed to get user profile: ${response.statusCode}');
    }
  }

  Future<User> updateUserProfile(User user) async {
    final token = await _getToken();
    final response = await _client.put(
      Uri.parse('$baseUrl/users/profile'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode({
        'username': user.username,
        'email': user.email,
        'firstName': user.firstName,
        'lastName': user.lastName,
        'currency': user.currency,
      }),
    );

    if (response.statusCode == 200) {
      return User.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Failed to update user profile: ${response.statusCode}');
    }
  }

  // Category endpoints
  Future<List<Category>> getCategories() async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse('$baseUrl/categories'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((item) => Category.fromJson(item)).toList();
    } else {
      throw Exception('Failed to get categories: ${response.statusCode}');
    }
  }

  Future<Category> createCategory(Category category) async {
    final token = await _getToken();
    final response = await _client.post(
      Uri.parse('$baseUrl/categories'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode({
        'name': category.name,
        'type': category.type,
        'color': category.color,
        'icon': category.icon,
        'description': category.description,
      }),
    );

    if (response.statusCode == 200 || response.statusCode == 201) {
      return Category.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Failed to create category: ${response.statusCode}');
    }
  }

  // Expense endpoints
  Future<List<Expense>> getExpenses({
    int page = 0,
    int size = 10,
    String sortBy = 'date',
    String sortOrder = 'desc',
  }) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse(
          '$baseUrl/expenses?page=$page&size=$size&sort=$sortBy,$sortOrder'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = jsonDecode(response.body);
      final List<dynamic> expensesData = data['content'];
      return expensesData.map((item) => Expense.fromJson(item)).toList();
    } else {
      throw Exception('Failed to get expenses: ${response.statusCode}');
    }
  }

  Future<List<Expense>> getExpensesByCategory(
    int categoryId, {
    int page = 0,
    int size = 10,
  }) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse('$baseUrl/expenses/category/$categoryId?page=$page&size=$size'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = jsonDecode(response.body);
      final List<dynamic> expensesData = data['content'];
      return expensesData.map((item) => Expense.fromJson(item)).toList();
    } else {
      throw Exception(
          'Failed to get expenses by category: ${response.statusCode}');
    }
  }

  Future<List<Expense>> getExpensesByDateRange(
    DateTime startDate,
    DateTime endDate, {
    int page = 0,
    int size = 10,
  }) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse(
          '$baseUrl/expenses/date-range?startDate=${_formatDate(startDate)}&endDate=${_formatDate(endDate)}&page=$page&size=$size'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = jsonDecode(response.body);
      final List<dynamic> expensesData = data['content'];
      return expensesData.map((item) => Expense.fromJson(item)).toList();
    } else {
      throw Exception(
          'Failed to get expenses by date range: ${response.statusCode}');
    }
  }

  Future<List<Expense>> getAllExpensesByDateRange(
    DateTime startDate,
    DateTime endDate, {
    int pageSize = 200,
  }) async {
    final expenses = <Expense>[];
    var page = 0;

    while (true) {
      final currentPage = await getExpensesByDateRange(
        startDate,
        endDate,
        page: page,
        size: pageSize,
      );
      expenses.addAll(currentPage);

      if (currentPage.length < pageSize) {
        break;
      }

      page += 1;
    }

    return expenses;
  }

  Future<Expense> createExpense(Expense expense) async {
    final token = await _getToken();
    final response = await _client.post(
      Uri.parse('$baseUrl/expenses'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode({
        'amount': expense.amount,
        'description': expense.description,
        'categoryId': expense.categoryId,
        'date': _formatDate(expense.date),
        'recurring': expense.recurring,
        'recurrenceType': expense.recurrenceType,
        'recurrenceEndDate': expense.recurrenceEndDate != null
            ? _formatDate(expense.recurrenceEndDate!)
            : null,
      }),
    );

    if (response.statusCode == 200 || response.statusCode == 201) {
      return Expense.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Failed to create expense: ${response.statusCode}');
    }
  }

  Future<Expense> updateExpense(int expenseId, Expense expense) async {
    final token = await _getToken();
    final response = await _client.put(
      Uri.parse('$baseUrl/expenses/$expenseId'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode({
        'amount': expense.amount,
        'description': expense.description,
        'categoryId': expense.categoryId,
        'date': _formatDate(expense.date),
        'recurring': expense.recurring,
        'recurrenceType': expense.recurrenceType,
        'recurrenceEndDate': expense.recurrenceEndDate != null
            ? _formatDate(expense.recurrenceEndDate!)
            : null,
      }),
    );

    if (response.statusCode == 200) {
      return Expense.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Failed to update expense: ${response.statusCode}');
    }
  }

  Future<void> deleteExpense(int expenseId) async {
    final token = await _getToken();
    final response = await _client.delete(
      Uri.parse('$baseUrl/expenses/$expenseId'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode != 200 && response.statusCode != 204) {
      throw Exception('Failed to delete expense: ${response.statusCode}');
    }
  }

  // Budget endpoints
  Future<List<Budget>> getBudgets({
    int page = 0,
    int size = 10,
  }) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse('$baseUrl/budgets?page=$page&size=$size'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final Map<String, dynamic> data = jsonDecode(response.body);
      final List<dynamic> budgetsData = data['content'];
      return budgetsData.map((item) => Budget.fromJson(item)).toList();
    } else {
      throw Exception('Failed to get budgets: ${response.statusCode}');
    }
  }

  Future<List<Budget>> getAllBudgets({
    int pageSize = 200,
  }) async {
    final budgets = <Budget>[];
    var page = 0;

    while (true) {
      final currentPage = await getBudgets(page: page, size: pageSize);
      budgets.addAll(currentPage);

      if (currentPage.length < pageSize) {
        break;
      }

      page += 1;
    }

    return budgets;
  }

  Future<Budget> createBudget(Budget budget) async {
    final token = await _getToken();
    final response = await _client.post(
      Uri.parse('$baseUrl/budgets'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
      body: jsonEncode({
        'amount': budget.amount,
        'categoryId': budget.categoryId,
        'startDate': _formatDate(budget.startDate),
        'endDate': _formatDate(budget.endDate),
        'period': budget.period,
      }),
    );

    if (response.statusCode == 200 || response.statusCode == 201) {
      return Budget.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Failed to create budget: ${response.statusCode}');
    }
  }

  // Analytics endpoints
  Future<ExpenseSummary> getExpenseSummary(
      DateTime startDate, DateTime endDate) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse(
          '$baseUrl/analytics/expense-summary?startDate=${_formatDate(startDate)}&endDate=${_formatDate(endDate)}'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      return ExpenseSummary.fromJson(jsonDecode(response.body));
    } else {
      throw Exception('Failed to get expense summary: ${response.statusCode}');
    }
  }

  Future<List<CategoryBreakdown>> getCategoryBreakdown(
      DateTime startDate, DateTime endDate) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse(
          '$baseUrl/analytics/category-breakdown?startDate=${_formatDate(startDate)}&endDate=${_formatDate(endDate)}'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((item) => CategoryBreakdown.fromJson(item)).toList();
    } else {
      throw Exception(
          'Failed to get category breakdown: ${response.statusCode}');
    }
  }

  Future<List<MonthlyTrend>> getMonthlyTrends(int months) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse('$baseUrl/analytics/monthly-trends?months=$months'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      final List<dynamic> data = jsonDecode(response.body);
      return data.map((item) => MonthlyTrend.fromJson(item)).toList();
    } else {
      throw Exception('Failed to get monthly trends: ${response.statusCode}');
    }
  }

  Future<SpendingInsights> getSpendingInsights(
      DateTime startDate, DateTime endDate) async {
    final token = await _getToken();
    final response = await _client.get(
      Uri.parse(
          '$baseUrl/analytics/spending-insights?startDate=${_formatDate(startDate)}&endDate=${_formatDate(endDate)}'),
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 200) {
      return SpendingInsights.fromJson(jsonDecode(response.body));
    } else {
      throw Exception(
          'Failed to get spending insights: ${response.statusCode}');
    }
  }

  // Helper methods for token management
  Future<void> _saveToken(String token) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString('auth_token', token);
  }

  Future<String?> _getToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString('auth_token');
  }

  Future<void> _clearToken() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove('auth_token');
  }

  // Check if user is authenticated
  Future<bool> isAuthenticated() async {
    final token = await _getToken();
    return token != null;
  }

  String _extractErrorMessage(http.Response response) {
    try {
      final Map<String, dynamic> data = jsonDecode(response.body);
      if (data['message'] != null) {
        return data['message'].toString();
      }
      if (data['error'] != null) {
        return data['error'].toString();
      }
      if (data['fieldErrors'] is Map &&
          (data['fieldErrors'] as Map).isNotEmpty) {
        return (data['fieldErrors'] as Map).values.first.toString();
      }
    } catch (_) {
      // Fall back to the status code when the server response is not JSON.
    }

    return 'Request failed: ${response.statusCode}';
  }
}
