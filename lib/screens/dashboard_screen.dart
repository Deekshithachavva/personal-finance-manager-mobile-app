import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../models/analytics.dart';
import '../models/budget.dart';
import '../models/expense.dart';
import '../providers/auth_provider.dart';
import '../providers/theme_provider.dart';
import '../services/api_service.dart';
import '../utils/theme.dart';
import '../widgets/app_page_scaffold.dart';
import 'add_expense_screen.dart';
import 'analytics_screen.dart';
import 'budgets_screen.dart';

class DashboardScreen extends StatefulWidget {
  static const routeName = '/dashboard';

  const DashboardScreen({super.key});

  @override
  State<DashboardScreen> createState() => _DashboardScreenState();
}

class _DashboardScreenState extends State<DashboardScreen> {
  final ApiService _apiService = ApiService();
  final NumberFormat _currencyFormat = NumberFormat.currency(symbol: '\$');

  bool _isLoading = true;
  ExpenseSummary? _summary;
  List<Budget> _budgets = const [];
  List<Expense> _recentExpenses = const [];

  @override
  void initState() {
    super.initState();
    _loadDashboard();
  }

  Future<void> _loadDashboard() async {
    final now = DateTime.now();
    final startOfMonth = DateTime(now.year, now.month, 1);
    final endOfMonth = DateTime(now.year, now.month + 1, 0);

    setState(() {
      _isLoading = true;
    });

    try {
      final results = await Future.wait([
        _apiService.getExpenseSummary(startOfMonth, endOfMonth),
        _apiService.getAllBudgets(pageSize: 200),
        _apiService.getExpenses(page: 0, size: 5),
      ]);

      if (!mounted) {
        return;
      }

      setState(() {
        _summary = results[0] as ExpenseSummary;
        _budgets = results[1] as List<Budget>;
        _recentExpenses = results[2] as List<Expense>;
      });
    } finally {
      if (mounted) {
        setState(() {
          _isLoading = false;
        });
      }
    }
  }

  Future<void> _openRoute(String routeName) async {
    await Navigator.pushNamed(context, routeName);
    if (mounted) {
      await _loadDashboard();
    }
  }

  @override
  Widget build(BuildContext context) {
    final authProvider = context.watch<AuthProvider>();
    final themeProvider = context.watch<ThemeProvider>();
    final isDarkMode = themeProvider.isDarkMode;
    final monthlyBudget = _currentMonthBudget();
    final monthlySpend = _summary?.totalExpenses ?? 0;
    final remaining = monthlyBudget - monthlySpend;
    final budgetProgress = monthlyBudget <= 0
        ? (monthlySpend > 0 ? 1.0 : 0.0)
        : (monthlySpend / monthlyBudget).clamp(0.0, 1.0);
    final displayName =
        authProvider.currentUser?.firstName?.trim().isNotEmpty == true
            ? authProvider.currentUser!.firstName!.trim()
            : authProvider.currentUser?.username ?? 'User';

    return Scaffold(
      appBar: AppBar(
        title: const Text('Dashboard'),
        actions: [
          IconButton(
            onPressed: () => themeProvider.toggleTheme(),
            icon: Icon(
              isDarkMode ? Icons.light_mode_rounded : Icons.dark_mode_rounded,
            ),
          ),
        ],
      ),
      drawer: Drawer(
        child: Column(
          children: [
            Container(
              width: double.infinity,
              padding: const EdgeInsets.fromLTRB(24, 56, 24, 24),
              decoration: const BoxDecoration(
                gradient: LinearGradient(
                  colors: [
                    Color(0xFF0F766E),
                    Color(0xFF0EA5E9),
                    Color(0xFF1D4ED8),
                  ],
                  begin: Alignment.topLeft,
                  end: Alignment.bottomRight,
                ),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Container(
                    width: 58,
                    height: 58,
                    decoration: BoxDecoration(
                      color: Colors.white.withValues(alpha: 0.16),
                      borderRadius: BorderRadius.circular(18),
                    ),
                    child: const Icon(
                      Icons.account_balance_wallet_rounded,
                      color: Colors.white,
                      size: 28,
                    ),
                  ),
                  const SizedBox(height: 16),
                  const Text(
                    'Personal Finance Manager',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 20,
                      fontWeight: FontWeight.w700,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Text(
                    displayName,
                    style: const TextStyle(color: Color(0xFFE0F2FE)),
                  ),
                ],
              ),
            ),
            Expanded(
              child: ListView(
                padding: const EdgeInsets.symmetric(vertical: 8),
                children: [
                  _DrawerItem(
                    icon: Icons.add_circle_outline_rounded,
                    label: 'Add Expense',
                    onTap: () {
                      Navigator.pop(context);
                      _openRoute(AddExpenseScreen.routeName);
                    },
                  ),
                  _DrawerItem(
                    icon: Icons.analytics_outlined,
                    label: 'Analytics',
                    onTap: () {
                      Navigator.pop(context);
                      _openRoute(AnalyticsScreen.routeName);
                    },
                  ),
                  _DrawerItem(
                    icon: Icons.account_balance_wallet_outlined,
                    label: 'Budgets',
                    onTap: () {
                      Navigator.pop(context);
                      _openRoute(BudgetsScreen.routeName);
                    },
                  ),
                  _DrawerItem(
                    icon: isDarkMode
                        ? Icons.light_mode_rounded
                        : Icons.dark_mode_rounded,
                    label: isDarkMode ? 'Light theme' : 'Dark theme',
                    onTap: () async {
                      Navigator.pop(context);
                      await themeProvider.toggleTheme();
                    },
                  ),
                ],
              ),
            ),
            const Divider(height: 1),
            Padding(
              padding: const EdgeInsets.all(16),
              child: SizedBox(
                width: double.infinity,
                child: OutlinedButton.icon(
                  onPressed: () async {
                    await authProvider.logout();
                    if (!context.mounted) {
                      return;
                    }
                    Navigator.of(context)
                        .pushNamedAndRemoveUntil('/login', (route) => false);
                  },
                  icon: const Icon(Icons.logout_rounded),
                  label: const Text('Logout'),
                ),
              ),
            ),
          ],
        ),
      ),
      body: Container(
        decoration: BoxDecoration(
          gradient: LinearGradient(
            colors: isDarkMode
                ? const [
                    Color(0xFF09111F),
                    Color(0xFF0F172A),
                    Color(0xFF162033),
                  ]
                : const [
                    Color(0xFFF4F7FB),
                    Color(0xFFE8F4FB),
                    Color(0xFFFFFFFF),
                  ],
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
          ),
        ),
        child: RefreshIndicator(
          onRefresh: _loadDashboard,
          child: ListView(
            padding: const EdgeInsets.fromLTRB(20, 16, 20, 28),
            children: [
              _buildHeroCard(
                userName: displayName,
                monthlyBudget: monthlyBudget,
                monthlySpend: monthlySpend,
                remaining: remaining,
                budgetProgress: budgetProgress,
              ),
              const SizedBox(height: 20),
              _buildQuickActions(),
              const SizedBox(height: 20),
              if (_isLoading)
                const Padding(
                  padding: EdgeInsets.all(32),
                  child: Center(child: CircularProgressIndicator()),
                )
              else ...[
                LayoutBuilder(
                  builder: (context, constraints) {
                    final compact = constraints.maxWidth < 720;
                    final width = compact
                        ? constraints.maxWidth
                        : (constraints.maxWidth - 12) / 2;

                    return Wrap(
                      spacing: 12,
                      runSpacing: 12,
                      children: [
                        SizedBox(
                          width: width,
                          child: _MetricCard(
                            title: 'Monthly spend',
                            value: _currencyFormat.format(monthlySpend),
                            subtitle:
                                '${_summary?.expenseCount ?? 0} transactions this month',
                            icon: Icons.payments_rounded,
                            color: AppTheme.danger,
                          ),
                        ),
                        SizedBox(
                          width: width,
                          child: _MetricCard(
                            title: 'Average per day',
                            value: _currencyFormat
                                .format(_summary?.averageDaily ?? 0),
                            subtitle: 'Daily pace across current month',
                            icon: Icons.timeline_rounded,
                            color: AppTheme.secondary,
                          ),
                        ),
                        SizedBox(
                          width: width,
                          child: _MetricCard(
                            title: 'Budget planned',
                            value: _currencyFormat.format(monthlyBudget),
                            subtitle: monthlyBudget > 0
                                ? 'Combined active monthly budgets'
                                : 'Add a budget to compare progress',
                            icon: Icons.savings_rounded,
                            color: AppTheme.success,
                          ),
                        ),
                        SizedBox(
                          width: width,
                          child: _MetricCard(
                            title: remaining >= 0
                                ? 'Left to spend'
                                : 'Over budget',
                            value: _currencyFormat.format(remaining.abs()),
                            subtitle: remaining >= 0
                                ? 'You are still within plan'
                                : 'Current spending is above target',
                            icon: remaining >= 0
                                ? Icons.check_circle_outline_rounded
                                : Icons.warning_amber_rounded,
                            color: remaining >= 0
                                ? AppTheme.success
                                : AppTheme.accent,
                          ),
                        ),
                      ],
                    );
                  },
                ),
                const SizedBox(height: 22),
                Text(
                  'Recent expenses',
                  style: Theme.of(context).textTheme.titleLarge,
                ),
                const SizedBox(height: 12),
                if (_recentExpenses.isEmpty)
                  const AppSurface(
                    child: Text('No expenses recorded yet.'),
                  ),
                ..._recentExpenses.map(
                  (expense) => Padding(
                    padding: const EdgeInsets.only(bottom: 12),
                    child: AppSurface(
                      child: ListTile(
                        contentPadding: EdgeInsets.zero,
                        leading: CircleAvatar(
                          backgroundColor: _parseColor(expense.categoryColor),
                          child: const Icon(
                            Icons.receipt_long_rounded,
                            color: Colors.white,
                          ),
                        ),
                        title: Text(
                          expense.description.isEmpty
                              ? expense.categoryName
                              : expense.description,
                          style:
                              Theme.of(context).textTheme.titleMedium?.copyWith(
                                    fontWeight: FontWeight.w600,
                                  ),
                        ),
                        subtitle: Text(
                          '${expense.categoryName} - ${DateFormat('d MMM yyyy').format(expense.date)}',
                        ),
                        trailing: Text(
                          _currencyFormat.format(expense.amount),
                          style:
                              Theme.of(context).textTheme.titleMedium?.copyWith(
                                    fontWeight: FontWeight.w700,
                                  ),
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: () => _openRoute(AddExpenseScreen.routeName),
        child: const Icon(Icons.add_rounded),
      ),
    );
  }

  Widget _buildHeroCard({
    required String userName,
    required double monthlyBudget,
    required double monthlySpend,
    required double remaining,
    required double budgetProgress,
  }) {
    return Container(
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(28),
        gradient: const LinearGradient(
          colors: [
            Color(0xFF0F766E),
            Color(0xFF0EA5E9),
            Color(0xFF1D4ED8),
          ],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        boxShadow: const [
          BoxShadow(
            color: Color(0x220F172A),
            blurRadius: 22,
            offset: Offset(0, 16),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            'Good to see you, $userName',
            style: const TextStyle(
              color: Colors.white,
              fontSize: 28,
              fontWeight: FontWeight.w700,
            ),
          ),
          const SizedBox(height: 8),
          const Text(
            'Your budget progress, recent activity, and shortcuts are all organized here for quick decisions.',
            style: TextStyle(
              color: Color(0xFFE0F2FE),
              height: 1.45,
            ),
          ),
          const SizedBox(height: 22),
          Row(
            children: [
              Expanded(
                child: _HeroStat(
                  label: 'Spent',
                  value: _currencyFormat.format(monthlySpend),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: _HeroStat(
                  label: 'Budget',
                  value: _currencyFormat.format(monthlyBudget),
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          ClipRRect(
            borderRadius: BorderRadius.circular(999),
            child: LinearProgressIndicator(
              value: budgetProgress,
              minHeight: 10,
              backgroundColor: Colors.white.withValues(alpha: 0.18),
              valueColor: AlwaysStoppedAnimation<Color>(
                remaining >= 0 ? const Color(0xFF34D399) : AppTheme.accent,
              ),
            ),
          ),
          const SizedBox(height: 10),
          Text(
            monthlyBudget > 0
                ? remaining >= 0
                    ? '${_currencyFormat.format(remaining)} remains for this month'
                    : '${_currencyFormat.format(remaining.abs())} above your current budget'
                : 'Create a monthly budget to unlock sharper comparisons',
            style: const TextStyle(
              color: Colors.white,
              fontWeight: FontWeight.w600,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildQuickActions() {
    return const AppSurface(
      child: _QuickActionsGrid(),
    );
  }

  double _currentMonthBudget() {
    final now = DateTime.now();
    final monthStart = DateTime(now.year, now.month, 1);
    final monthEnd = DateTime(now.year, now.month + 1, 0);

    return _budgets.fold<double>(0, (sum, budget) {
      return sum + _allocatedBudgetAmount(budget, monthStart, monthEnd);
    });
  }

  double _allocatedBudgetAmount(
    Budget budget,
    DateTime start,
    DateTime end,
  ) {
    final budgetStart = DateTime(
      budget.startDate.year,
      budget.startDate.month,
      budget.startDate.day,
    );
    final budgetEnd = DateTime(
      budget.endDate.year,
      budget.endDate.month,
      budget.endDate.day,
    );

    final overlapStart = budgetStart.isAfter(start) ? budgetStart : start;
    final overlapEnd = budgetEnd.isBefore(end) ? budgetEnd : end;

    if (overlapStart.isAfter(overlapEnd)) {
      return 0;
    }

    final totalDays = budgetEnd.difference(budgetStart).inDays + 1;
    final overlapDays = overlapEnd.difference(overlapStart).inDays + 1;
    return totalDays <= 0 ? 0 : budget.amount * (overlapDays / totalDays);
  }

  Color _parseColor(String value) {
    final normalized = value.replaceFirst('#', '');
    return Color(int.parse('FF$normalized', radix: 16));
  }
}

class _QuickActionsGrid extends StatelessWidget {
  const _QuickActionsGrid();

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Quick actions', style: Theme.of(context).textTheme.titleLarge),
        const SizedBox(height: 14),
        LayoutBuilder(
          builder: (context, constraints) {
            final compact = constraints.maxWidth < 720;
            final width = compact
                ? constraints.maxWidth
                : (constraints.maxWidth - 24) / 3;

            return Wrap(
              spacing: 12,
              runSpacing: 12,
              children: [
                SizedBox(
                  width: width,
                  child: _ActionTile(
                    icon: Icons.add_circle_rounded,
                    label: 'Add expense',
                    caption: 'Capture a transaction quickly',
                    color: AppTheme.success,
                    onTap: () {
                      Navigator.pushNamed(context, AddExpenseScreen.routeName);
                    },
                  ),
                ),
                SizedBox(
                  width: width,
                  child: _ActionTile(
                    icon: Icons.analytics_rounded,
                    label: 'Analytics',
                    caption: 'Compare budgets and spending',
                    color: AppTheme.secondary,
                    onTap: () {
                      Navigator.pushNamed(context, AnalyticsScreen.routeName);
                    },
                  ),
                ),
                SizedBox(
                  width: width,
                  child: _ActionTile(
                    icon: Icons.account_balance_wallet_rounded,
                    label: 'Budgets',
                    caption: 'Review and create spending plans',
                    color: AppTheme.accent,
                    onTap: () {
                      Navigator.pushNamed(context, BudgetsScreen.routeName);
                    },
                  ),
                ),
              ],
            );
          },
        ),
      ],
    );
  }
}

class _ActionTile extends StatelessWidget {
  const _ActionTile({
    required this.icon,
    required this.label,
    required this.caption,
    required this.color,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final String caption;
  final Color color;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(20),
      child: Container(
        padding: const EdgeInsets.all(18),
        decoration: BoxDecoration(
          color: color.withValues(alpha: 0.10),
          borderRadius: BorderRadius.circular(20),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, size: 28, color: color),
            const SizedBox(height: 12),
            Text(
              label,
              style: Theme.of(context).textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
            ),
            const SizedBox(height: 6),
            Text(
              caption,
              style: Theme.of(context).textTheme.bodyMedium,
            ),
          ],
        ),
      ),
    );
  }
}

class _MetricCard extends StatelessWidget {
  const _MetricCard({
    required this.title,
    required this.value,
    required this.subtitle,
    required this.icon,
    required this.color,
  });

  final String title;
  final String value;
  final String subtitle;
  final IconData icon;
  final Color color;

  @override
  Widget build(BuildContext context) {
    return AppSurface(
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 48,
            height: 48,
            decoration: BoxDecoration(
              color: color.withValues(alpha: 0.14),
              borderRadius: BorderRadius.circular(16),
            ),
            child: Icon(icon, color: color),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(title, style: Theme.of(context).textTheme.titleMedium),
                const SizedBox(height: 8),
                Text(
                  value,
                  style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                ),
                const SizedBox(height: 8),
                Text(subtitle, style: Theme.of(context).textTheme.bodyMedium),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _HeroStat extends StatelessWidget {
  const _HeroStat({
    required this.label,
    required this.value,
  });

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.14),
        borderRadius: BorderRadius.circular(20),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: const TextStyle(color: Color(0xFFE0F2FE)),
          ),
          const SizedBox(height: 6),
          Text(
            value,
            style: const TextStyle(
              color: Colors.white,
              fontSize: 18,
              fontWeight: FontWeight.w700,
            ),
          ),
        ],
      ),
    );
  }
}

class _DrawerItem extends StatelessWidget {
  const _DrawerItem({
    required this.icon,
    required this.label,
    required this.onTap,
  });

  final IconData icon;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return ListTile(
      leading: Icon(icon),
      title: Text(label),
      onTap: onTap,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      contentPadding: const EdgeInsets.symmetric(horizontal: 20),
    );
  }
}
