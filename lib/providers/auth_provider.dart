import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../models/user.dart';
import '../services/api_service.dart';

class AuthProvider with ChangeNotifier {
  bool _isAuthenticated = false;
  bool _isInitialized = false;
  String? _token;
  User? _currentUser;
  final ApiService _apiService = ApiService();

  bool get isAuthenticated => _isAuthenticated;
  bool get isInitialized => _isInitialized;
  String? get token => _token;
  User? get currentUser => _currentUser;

  AuthProvider() {
    _checkAuthStatus();
  }

  Future<void> _checkAuthStatus() async {
    final prefs = await SharedPreferences.getInstance();
    _token = prefs.getString('auth_token');
    _isAuthenticated = _token != null;
    if (_isAuthenticated) {
      try {
        _currentUser = await _apiService.getUserProfile();
      } catch (_) {
        _token = null;
        _isAuthenticated = false;
        _currentUser = null;
        await prefs.remove('auth_token');
      }
    } else {
      _currentUser = null;
    }
    _isInitialized = true;
    notifyListeners();
  }

  Future<void> login(String email, String password) async {
    final data = await _apiService.login(email, password);
    _token = data['token'] as String?;
    _isAuthenticated = true;
    _currentUser = User.fromJson(data['user'] as Map<String, dynamic>);
    notifyListeners();
  }

  Future<void> logout() async {
    _token = null;
    _isAuthenticated = false;
    _currentUser = null;
    await _apiService.logout();
    notifyListeners();
  }

  Future<void> register(String username, String email, String password, String firstName, String lastName) async {
    final data = await _apiService.register(
      User(
        id: 0,
        username: username,
        email: email,
        firstName: firstName.isEmpty ? null : firstName,
        lastName: lastName.isEmpty ? null : lastName,
        currency: 'USD',
        createdAt: DateTime.now(),
        updatedAt: DateTime.now(),
        password: password,
      ),
    );

    _token = data['token'] as String?;
    _isAuthenticated = true;
    _currentUser = User.fromJson(data['user'] as Map<String, dynamic>);
    notifyListeners();
  }
}
