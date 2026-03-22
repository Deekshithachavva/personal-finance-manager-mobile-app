import 'dart:math' as math;

import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../models/analytics.dart';
import '../models/budget.dart';
import '../models/expense.dart';
import '../providers/theme_provider.dart';
import '../services/api_service.dart';

class AnalyticsScreen extends StatefulWidget {
  static const routeName = '/analytics';

  const AnalyticsScreen({super.key});

  @override
  State<AnalyticsScreen> createState() => _AnalyticsScreenState();
}

class _AnalyticsScreenState extends State<AnalyticsScreen> {
  final ApiService _apiService = ApiService();
  final NumberFormat _currencyFormat = NumberFormat.currency(symbol: '\$');
  final NumberFormat _compactCurrencyFormat =
      NumberFormat.compactCurrency(symbol: '\$');

  bool _isLoading = true;
  _AnalyticsPeriod _selectedPeriod = _AnalyticsPeriod.monthly;
  ExpenseSummary? _summary;
  SpendingInsights? _insights;
  List<CategoryBreakdown> _breakdown = const [];
  List<Expense> _chartExpenses = const [];
  List<Budget> _budgets = const [];

  @override
  void initState() {
    super.initState();
    _loadAnalytics();
  }

  Future<void> _loadAnalytics() async {
    final now = DateTime.now();
    final buckets = _buildTimeBuckets(_selectedPeriod, now);
    final activeBucket = buckets.last;
    final chartWindow = _DateRange(
      start: buckets.first.start,
      end: buckets.last.end,
    );

    setState(() {
      _isLoading = true;
    });

    try {
      final results = await Future.wait([
        _apiService.getExpenseSummary(activeBucket.start, activeBucket.end),
        _apiService.getCategoryBreakdown(activeBucket.start, activeBucket.end),
        _apiService.getSpendingInsights(activeBucket.start, activeBucket.end),
        _apiService.getAllExpensesByDateRange(
          chartWindow.start,
          chartWindow.end,
          pageSize: 250,
        ),
        _apiService.getAllBudgets(pageSize: 200),
      ]);

      if (!mounted) {
        return;
      }

      setState(() {
        _summary = results[0] as ExpenseSummary;
        _breakdown = results[1] as List<CategoryBreakdown>;
        _insights = results[2] as SpendingInsights;
        _chartExpenses = results[3] as List<Expense>;
        _budgets = results[4] as List<Budget>;
      });
    } catch (error) {
      if (!mounted) {
        return;
      }
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Failed to load analytics: $error'),
          backgroundColor: Colors.red,
        ),
      );
    } finally {
      if (mounted) {
        setState(() {
          _isLoading = false;
        });
      }
    }
  }

  Future<void> _changePeriod(_AnalyticsPeriod period) async {
    if (_selectedPeriod == period || _isLoading) {
      return;
    }

    setState(() {
      _selectedPeriod = period;
    });

    await _loadAnalytics();
  }

  @override
  Widget build(BuildContext context) {
    final themeProvider = Provider.of<ThemeProvider>(context);
    final isDarkMode = themeProvider.isDarkMode;
    final comparisonPoints = _buildComparisonPoints(
      period: _selectedPeriod,
      expenses: _chartExpenses,
      budgets: _budgets,
      now: DateTime.now(),
    );
    final currentPoint =
        comparisonPoints.isEmpty ? null : comparisonPoints.last;
    final chartMax = _computeChartMax(comparisonPoints);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Analytics'),
        elevation: 0,
        backgroundColor: isDarkMode ? const Color(0xFF111827) : Colors.white,
        foregroundColor: isDarkMode ? Colors.white : const Color(0xFF0F172A),
        actions: [
          IconButton(
            onPressed: _isLoading ? null : _loadAnalytics,
            icon: const Icon(Icons.refresh_rounded),
            tooltip: 'Refresh analytics',
          ),
        ],
      ),
      body: Container(
        decoration: BoxDecoration(
          gradient: LinearGradient(
            colors: isDarkMode
                ? const [
                    Color(0xFF0F172A),
                    Color(0xFF111827),
                    Color(0xFF1E293B)
                  ]
                : const [
                    Color(0xFFF7FAFC),
                    Color(0xFFE8F1FF),
                    Color(0xFFFFFFFF)
                  ],
            begin: Alignment.topCenter,
            end: Alignment.bottomCenter,
          ),
        ),
        child: _isLoading
            ? const Center(child: CircularProgressIndicator())
            : RefreshIndicator(
                onRefresh: _loadAnalytics,
                child: ListView(
                  physics: const AlwaysScrollableScrollPhysics(),
                  padding: const EdgeInsets.fromLTRB(20, 20, 20, 28),
                  children: [
                    _buildHeroCard(
                      isDarkMode: isDarkMode,
                      currentPoint: currentPoint,
                    ),
                    const SizedBox(height: 20),
                    _buildPeriodSelector(isDarkMode),
                    const SizedBox(height: 20),
                    _buildOverviewGrid(
                      isDarkMode: isDarkMode,
                      currentPoint: currentPoint,
                    ),
                    const SizedBox(height: 20),
                    _buildComparisonChartCard(
                      isDarkMode: isDarkMode,
                      points: comparisonPoints,
                      maxY: chartMax,
                    ),
                    const SizedBox(height: 20),
                    _buildTrendChartCard(
                      isDarkMode: isDarkMode,
                      points: comparisonPoints,
                      maxY: chartMax,
                    ),
                    const SizedBox(height: 20),
                    _buildCategoryCard(isDarkMode),
                    const SizedBox(height: 20),
                    _buildInsightsCard(isDarkMode),
                  ],
                ),
              ),
      ),
    );
  }

  Widget _buildHeroCard({
    required bool isDarkMode,
    required _ComparisonPoint? currentPoint,
  }) {
    final spent = _summary?.totalExpenses ?? currentPoint?.spent ?? 0;
    final planned = currentPoint?.budget ?? 0;
    final balance = planned - spent;
    final budgetProgress = planned <= 0
        ? (spent > 0 ? 1.0 : 0.0)
        : (spent / planned).clamp(0.0, 1.0);
    final progressColor =
        balance >= 0 ? const Color(0xFF34D399) : const Color(0xFFF97316);

    return Container(
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(28),
        gradient: const LinearGradient(
          colors: [Color(0xFF0F766E), Color(0xFF0EA5E9), Color(0xFF312E81)],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        boxShadow: const [
          BoxShadow(
            color: Color(0x330F172A),
            blurRadius: 24,
            offset: Offset(0, 16),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
            decoration: BoxDecoration(
              color: Colors.white.withValues(alpha: 0.16),
              borderRadius: BorderRadius.circular(999),
            ),
            child: Text(
              '${_selectedPeriod.label} snapshot • ${_activeRangeLabel()}',
              style: const TextStyle(
                color: Colors.white,
                fontWeight: FontWeight.w600,
              ),
            ),
          ),
          const SizedBox(height: 18),
          Text(
            _currency(spent),
            style: const TextStyle(
              color: Colors.white,
              fontSize: 34,
              fontWeight: FontWeight.w700,
              height: 1,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            'Actual spending for the current ${_selectedPeriod.label.toLowerCase()} window.',
            style: const TextStyle(
              color: Color(0xFFDDEAFE),
              fontSize: 15,
              height: 1.4,
            ),
          ),
          const SizedBox(height: 22),
          Row(
            children: [
              Expanded(
                child: _buildHeroStat(
                  title: 'Budget',
                  value: _currency(planned),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: _buildHeroStat(
                  title: balance >= 0 ? 'Remaining' : 'Over budget',
                  value: _currency(balance.abs()),
                ),
              ),
            ],
          ),
          const SizedBox(height: 18),
          ClipRRect(
            borderRadius: BorderRadius.circular(999),
            child: LinearProgressIndicator(
              value: budgetProgress,
              minHeight: 10,
              backgroundColor: Colors.white.withValues(alpha: 0.18),
              valueColor: AlwaysStoppedAnimation<Color>(progressColor),
            ),
          ),
          const SizedBox(height: 10),
          Text(
            planned > 0
                ? '${(spent / planned * 100).clamp(0, 999).toStringAsFixed(0)}% of your planned budget used'
                : 'Add budgets to unlock more accurate comparisons',
            style: const TextStyle(
              color: Colors.white,
              fontWeight: FontWeight.w500,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildHeroStat({
    required String title,
    required String value,
  }) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.14),
        borderRadius: BorderRadius.circular(20),
        border: Border.all(color: Colors.white.withValues(alpha: 0.12)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            title,
            style: const TextStyle(
              color: Color(0xFFDDEAFE),
              fontSize: 13,
            ),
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

  Widget _buildPeriodSelector(bool isDarkMode) {
    return _buildCardShell(
      isDarkMode: isDarkMode,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            'Compare by timeframe',
            style: TextStyle(
              color: isDarkMode ? Colors.white : const Color(0xFF0F172A),
              fontSize: 18,
              fontWeight: FontWeight.w700,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            'Switch between daily, weekly, monthly, and yearly views to see how spending tracks against your budgets.',
            style: TextStyle(
              color: isDarkMode ? Colors.white70 : const Color(0xFF475569),
              height: 1.45,
            ),
          ),
          const SizedBox(height: 18),
          Wrap(
            spacing: 10,
            runSpacing: 10,
            children: _AnalyticsPeriod.values
                .map(
                  (period) => ChoiceChip(
                    label: Text(period.label),
                    selected: period == _selectedPeriod,
                    onSelected: (_) => _changePeriod(period),
                    selectedColor: const Color(0xFF0EA5E9),
                    backgroundColor: isDarkMode
                        ? const Color(0xFF1F2937)
                        : const Color(0xFFF1F5F9),
                    labelStyle: TextStyle(
                      color: period == _selectedPeriod
                          ? Colors.white
                          : (isDarkMode
                              ? Colors.white70
                              : const Color(0xFF334155)),
                      fontWeight: FontWeight.w600,
                    ),
                    side: BorderSide(
                      color: period == _selectedPeriod
                          ? Colors.transparent
                          : (isDarkMode
                              ? const Color(0xFF334155)
                              : const Color(0xFFE2E8F0)),
                    ),
                    padding: const EdgeInsets.symmetric(
                      horizontal: 10,
                      vertical: 10,
                    ),
                  ),
                )
                .toList(),
          ),
        ],
      ),
    );
  }

  Widget _buildOverviewGrid({
    required bool isDarkMode,
    required _ComparisonPoint? currentPoint,
  }) {
    final planned = currentPoint?.budget ?? 0;
    final spent = _summary?.totalExpenses ?? currentPoint?.spent ?? 0;
    final difference = planned - spent;

    return LayoutBuilder(
      builder: (context, constraints) {
        final isCompact = constraints.maxWidth < 720;
        final cardWidth =
            isCompact ? constraints.maxWidth : (constraints.maxWidth - 12) / 2;

        return Wrap(
          spacing: 12,
          runSpacing: 12,
          children: [
            SizedBox(
              width: cardWidth,
              child: _buildMetricCard(
                isDarkMode: isDarkMode,
                title: 'Planned budget',
                value: _currency(planned),
                subtitle:
                    'Allocated for ${_selectedPeriod.label.toLowerCase()} view',
                color: const Color(0xFF0EA5E9),
                icon: Icons.wallet_rounded,
              ),
            ),
            SizedBox(
              width: cardWidth,
              child: _buildMetricCard(
                isDarkMode: isDarkMode,
                title: 'Actual spending',
                value: _currency(spent),
                subtitle: '${_summary?.expenseCount ?? 0} transactions tracked',
                color: const Color(0xFFEF4444),
                icon: Icons.shopping_bag_rounded,
              ),
            ),
            SizedBox(
              width: cardWidth,
              child: _buildMetricCard(
                isDarkMode: isDarkMode,
                title: difference >= 0 ? 'Left to spend' : 'Budget gap',
                value: _currency(difference.abs()),
                subtitle: difference >= 0
                    ? 'You are still under plan'
                    : 'Expenses are above the current budget',
                color: difference >= 0
                    ? const Color(0xFF10B981)
                    : const Color(0xFFF97316),
                icon: difference >= 0
                    ? Icons.savings_rounded
                    : Icons.warning_amber_rounded,
              ),
            ),
            SizedBox(
              width: cardWidth,
              child: _buildMetricCard(
                isDarkMode: isDarkMode,
                title: 'Average per day',
                value: _currency(_summary?.averageDaily ?? 0),
                subtitle: 'Helps spot pace changes quickly',
                color: const Color(0xFF8B5CF6),
                icon: Icons.timeline_rounded,
              ),
            ),
          ],
        );
      },
    );
  }

  Widget _buildMetricCard({
    required bool isDarkMode,
    required String title,
    required String value,
    required String subtitle,
    required Color color,
    required IconData icon,
  }) {
    return _buildCardShell(
      isDarkMode: isDarkMode,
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
                Text(
                  title,
                  style: TextStyle(
                    color:
                        isDarkMode ? Colors.white70 : const Color(0xFF475569),
                    fontWeight: FontWeight.w600,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  value,
                  style: TextStyle(
                    color: isDarkMode ? Colors.white : const Color(0xFF0F172A),
                    fontSize: 22,
                    fontWeight: FontWeight.w700,
                    height: 1,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  subtitle,
                  style: TextStyle(
                    color:
                        isDarkMode ? Colors.white60 : const Color(0xFF64748B),
                    height: 1.35,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildComparisonChartCard({
    required bool isDarkMode,
    required List<_ComparisonPoint> points,
    required double maxY,
  }) {
    if (points.isEmpty) {
      return _buildEmptyCard(
        isDarkMode: isDarkMode,
        title: 'Budget vs expense',
        message: 'Add expenses to generate comparison charts.',
      );
    }

    return _buildCardShell(
      isDarkMode: isDarkMode,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _buildSectionHeader(
            title: 'Budget vs expense',
            subtitle:
                'Compare your planned amount and actual spend across recent ${_selectedPeriod.label.toLowerCase()} periods.',
            isDarkMode: isDarkMode,
          ),
          const SizedBox(height: 16),
          const Wrap(
            spacing: 16,
            runSpacing: 10,
            children: [
              _LegendDot(label: 'Budget', color: Color(0xFF38BDF8)),
              _LegendDot(label: 'Spent', color: Color(0xFFF97316)),
            ],
          ),
          const SizedBox(height: 16),
          SizedBox(
            height: 250,
            child: BarChart(
              BarChartData(
                maxY: maxY,
                alignment: BarChartAlignment.spaceAround,
                gridData: FlGridData(
                  show: true,
                  horizontalInterval: maxY / 4,
                  drawVerticalLine: false,
                  getDrawingHorizontalLine: (_) => FlLine(
                    color: isDarkMode
                        ? const Color(0xFF334155)
                        : const Color(0xFFE2E8F0),
                    strokeWidth: 1,
                  ),
                ),
                borderData: FlBorderData(show: false),
                titlesData: FlTitlesData(
                  topTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                  rightTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                  leftTitles: AxisTitles(
                    sideTitles: SideTitles(
                      showTitles: true,
                      reservedSize: 48,
                      interval: maxY / 4,
                      getTitlesWidget: (value, meta) => Padding(
                        padding: const EdgeInsets.only(right: 8),
                        child: Text(
                          _compactAmount(value),
                          style: TextStyle(
                            color: isDarkMode
                                ? Colors.white60
                                : const Color(0xFF64748B),
                            fontSize: 11,
                          ),
                        ),
                      ),
                    ),
                  ),
                  bottomTitles: AxisTitles(
                    sideTitles: SideTitles(
                      showTitles: true,
                      getTitlesWidget: (value, meta) {
                        final index = value.toInt();
                        if (index < 0 || index >= points.length) {
                          return const SizedBox.shrink();
                        }
                        return Padding(
                          padding: const EdgeInsets.only(top: 8),
                          child: Text(
                            points[index].shortLabel,
                            style: TextStyle(
                              color: isDarkMode
                                  ? Colors.white70
                                  : const Color(0xFF475569),
                              fontSize: 11,
                              fontWeight: points[index].isCurrent
                                  ? FontWeight.w700
                                  : FontWeight.w500,
                            ),
                          ),
                        );
                      },
                    ),
                  ),
                ),
                barTouchData: BarTouchData(
                  touchTooltipData: BarTouchTooltipData(
                    getTooltipColor: (_) => isDarkMode
                        ? const Color(0xFF0F172A)
                        : const Color(0xFF1E293B),
                    getTooltipItem: (group, groupIndex, rod, rodIndex) {
                      final point = points[group.x.toInt()];
                      final label = rodIndex == 0 ? 'Budget' : 'Spent';
                      final amount = rodIndex == 0 ? point.budget : point.spent;
                      return BarTooltipItem(
                        '${point.fullLabel}\n$label: ${_currency(amount)}',
                        const TextStyle(
                          color: Colors.white,
                          fontWeight: FontWeight.w600,
                        ),
                      );
                    },
                  ),
                ),
                barGroups: points
                    .asMap()
                    .entries
                    .map(
                      (entry) => BarChartGroupData(
                        x: entry.key,
                        barsSpace: 6,
                        barRods: [
                          BarChartRodData(
                            toY: entry.value.budget,
                            width: 12,
                            color: const Color(0xFF38BDF8),
                            borderRadius: BorderRadius.circular(8),
                          ),
                          BarChartRodData(
                            toY: entry.value.spent,
                            width: 12,
                            color: entry.value.isCurrent
                                ? const Color(0xFFFB7185)
                                : const Color(0xFFF97316),
                            borderRadius: BorderRadius.circular(8),
                          ),
                        ],
                      ),
                    )
                    .toList(),
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildTrendChartCard({
    required bool isDarkMode,
    required List<_ComparisonPoint> points,
    required double maxY,
  }) {
    if (points.isEmpty) {
      return _buildEmptyCard(
        isDarkMode: isDarkMode,
        title: 'Spending rhythm',
        message:
            'Your recent pace will appear here once expenses are available.',
      );
    }

    return _buildCardShell(
      isDarkMode: isDarkMode,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _buildSectionHeader(
            title: 'Spending rhythm',
            subtitle:
                'Use the line trend to catch rising or falling spending momentum at a glance.',
            isDarkMode: isDarkMode,
          ),
          const SizedBox(height: 18),
          SizedBox(
            height: 220,
            child: LineChart(
              LineChartData(
                minX: 0,
                maxX: (points.length - 1).toDouble(),
                minY: 0,
                maxY: maxY,
                gridData: FlGridData(
                  show: true,
                  horizontalInterval: maxY / 4,
                  drawVerticalLine: false,
                  getDrawingHorizontalLine: (_) => FlLine(
                    color: isDarkMode
                        ? const Color(0xFF334155)
                        : const Color(0xFFE2E8F0),
                    strokeWidth: 1,
                  ),
                ),
                borderData: FlBorderData(show: false),
                titlesData: FlTitlesData(
                  topTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                  rightTitles: const AxisTitles(
                    sideTitles: SideTitles(showTitles: false),
                  ),
                  leftTitles: AxisTitles(
                    sideTitles: SideTitles(
                      showTitles: true,
                      reservedSize: 48,
                      interval: maxY / 4,
                      getTitlesWidget: (value, meta) => Padding(
                        padding: const EdgeInsets.only(right: 8),
                        child: Text(
                          _compactAmount(value),
                          style: TextStyle(
                            color: isDarkMode
                                ? Colors.white60
                                : const Color(0xFF64748B),
                            fontSize: 11,
                          ),
                        ),
                      ),
                    ),
                  ),
                  bottomTitles: AxisTitles(
                    sideTitles: SideTitles(
                      showTitles: true,
                      getTitlesWidget: (value, meta) {
                        final index = value.toInt();
                        if (index < 0 || index >= points.length) {
                          return const SizedBox.shrink();
                        }
                        return Padding(
                          padding: const EdgeInsets.only(top: 8),
                          child: Text(
                            points[index].shortLabel,
                            style: TextStyle(
                              color: isDarkMode
                                  ? Colors.white70
                                  : const Color(0xFF475569),
                              fontSize: 11,
                            ),
                          ),
                        );
                      },
                    ),
                  ),
                ),
                lineTouchData: LineTouchData(
                  touchTooltipData: LineTouchTooltipData(
                    getTooltipColor: (_) => isDarkMode
                        ? const Color(0xFF0F172A)
                        : const Color(0xFF1E293B),
                    getTooltipItems: (touchedSpots) => touchedSpots.map((spot) {
                      final point = points[spot.x.toInt()];
                      final label = spot.barIndex == 0 ? 'Spent' : 'Budget';
                      return LineTooltipItem(
                        '${point.fullLabel}\n$label: ${_currency(spot.y)}',
                        const TextStyle(
                          color: Colors.white,
                          fontWeight: FontWeight.w600,
                        ),
                      );
                    }).toList(),
                  ),
                ),
                lineBarsData: [
                  LineChartBarData(
                    spots: points
                        .asMap()
                        .entries
                        .map(
                          (entry) => FlSpot(
                            entry.key.toDouble(),
                            entry.value.spent,
                          ),
                        )
                        .toList(),
                    isCurved: true,
                    color: const Color(0xFFF97316),
                    barWidth: 4,
                    dotData: FlDotData(
                      show: true,
                      getDotPainter: (spot, percent, bar, index) {
                        final isCurrent = points[index].isCurrent;
                        return FlDotCirclePainter(
                          radius: isCurrent ? 5 : 4,
                          color: isCurrent
                              ? const Color(0xFFFB7185)
                              : const Color(0xFFF97316),
                          strokeWidth: 2,
                          strokeColor: Colors.white,
                        );
                      },
                    ),
                    belowBarData: BarAreaData(
                      show: true,
                      color: const Color(0x29F97316),
                    ),
                  ),
                  LineChartBarData(
                    spots: points
                        .asMap()
                        .entries
                        .map(
                          (entry) => FlSpot(
                            entry.key.toDouble(),
                            entry.value.budget,
                          ),
                        )
                        .toList(),
                    isCurved: true,
                    color: const Color(0xFF38BDF8),
                    dashArray: const [8, 5],
                    barWidth: 3,
                    dotData: const FlDotData(show: false),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildCategoryCard(bool isDarkMode) {
    if (_breakdown.isEmpty) {
      return _buildEmptyCard(
        isDarkMode: isDarkMode,
        title: 'Category mix',
        message: 'No category data is available for this timeframe yet.',
      );
    }

    final sections = _buildPieSections();

    return _buildCardShell(
      isDarkMode: isDarkMode,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _buildSectionHeader(
            title: 'Category mix',
            subtitle:
                'See which categories are driving the biggest share of spending in the current view.',
            isDarkMode: isDarkMode,
          ),
          const SizedBox(height: 18),
          SizedBox(
            height: 220,
            child: PieChart(
              PieChartData(
                centerSpaceRadius: 54,
                sectionsSpace: 3,
                pieTouchData: PieTouchData(enabled: true),
                sections: sections,
              ),
            ),
          ),
          const SizedBox(height: 18),
          ..._breakdown.take(5).map(
                (item) => Padding(
                  padding: const EdgeInsets.only(bottom: 12),
                  child: Row(
                    children: [
                      Container(
                        width: 12,
                        height: 12,
                        decoration: BoxDecoration(
                          color: _parseColor(item.categoryColor),
                          borderRadius: BorderRadius.circular(999),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: Text(
                          item.categoryName,
                          style: TextStyle(
                            color: isDarkMode
                                ? Colors.white
                                : const Color(0xFF0F172A),
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                      ),
                      Text(
                        '${item.percentage.toStringAsFixed(1)}%',
                        style: TextStyle(
                          color: isDarkMode
                              ? Colors.white70
                              : const Color(0xFF475569),
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Text(
                        _currency(item.amount),
                        style: TextStyle(
                          color: isDarkMode
                              ? Colors.white
                              : const Color(0xFF0F172A),
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
        ],
      ),
    );
  }

  Widget _buildInsightsCard(bool isDarkMode) {
    return _buildCardShell(
      isDarkMode: isDarkMode,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _buildSectionHeader(
            title: 'Insights',
            subtitle:
                'A quick read on the selected timeframe so you can decide what to adjust next.',
            isDarkMode: isDarkMode,
          ),
          const SizedBox(height: 18),
          _buildInsightStrip(
            isDarkMode: isDarkMode,
            color: const Color(0xFF0EA5E9),
            icon: Icons.tips_and_updates_rounded,
            title: 'Observation',
            content: _insights?.insight ?? 'No insight available yet.',
          ),
          const SizedBox(height: 12),
          _buildInsightStrip(
            isDarkMode: isDarkMode,
            color: const Color(0xFF10B981),
            icon: Icons.track_changes_rounded,
            title: 'Recommendation',
            content: _insights?.recommendation ??
                'Keep logging budgets and expenses to unlock better recommendations.',
          ),
          if (_insights?.topCategory != null) ...[
            const SizedBox(height: 12),
            _buildInsightStrip(
              isDarkMode: isDarkMode,
              color: const Color(0xFFF97316),
              icon: Icons.star_rounded,
              title: 'Top category',
              content:
                  '${_insights!.topCategory!.categoryName} leads with ${_currency(_insights!.topCategory!.amount)} '
                  '(${_insights!.topCategory!.percentage.toStringAsFixed(1)}% of spend).',
            ),
          ],
        ],
      ),
    );
  }

  Widget _buildInsightStrip({
    required bool isDarkMode,
    required Color color,
    required IconData icon,
    required String title,
    required String content,
  }) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: isDarkMode ? const Color(0xFF111827) : const Color(0xFFF8FAFC),
        borderRadius: BorderRadius.circular(20),
        border: Border.all(
          color: isDarkMode ? const Color(0xFF1F2937) : const Color(0xFFE2E8F0),
        ),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 42,
            height: 42,
            decoration: BoxDecoration(
              color: color.withValues(alpha: 0.14),
              borderRadius: BorderRadius.circular(14),
            ),
            child: Icon(icon, color: color),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  title,
                  style: TextStyle(
                    color: isDarkMode ? Colors.white : const Color(0xFF0F172A),
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 6),
                Text(
                  content,
                  style: TextStyle(
                    color:
                        isDarkMode ? Colors.white70 : const Color(0xFF475569),
                    height: 1.5,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildSectionHeader({
    required String title,
    required String subtitle,
    required bool isDarkMode,
  }) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          title,
          style: TextStyle(
            color: isDarkMode ? Colors.white : const Color(0xFF0F172A),
            fontSize: 18,
            fontWeight: FontWeight.w700,
          ),
        ),
        const SizedBox(height: 6),
        Text(
          subtitle,
          style: TextStyle(
            color: isDarkMode ? Colors.white70 : const Color(0xFF64748B),
            height: 1.45,
          ),
        ),
      ],
    );
  }

  Widget _buildEmptyCard({
    required bool isDarkMode,
    required String title,
    required String message,
  }) {
    return _buildCardShell(
      isDarkMode: isDarkMode,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            title,
            style: TextStyle(
              color: isDarkMode ? Colors.white : const Color(0xFF0F172A),
              fontSize: 18,
              fontWeight: FontWeight.w700,
            ),
          ),
          const SizedBox(height: 12),
          Text(
            message,
            style: TextStyle(
              color: isDarkMode ? Colors.white70 : const Color(0xFF64748B),
              height: 1.5,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildCardShell({
    required bool isDarkMode,
    required Widget child,
  }) {
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: isDarkMode ? const Color(0xCC111827) : const Color(0xF7FFFFFF),
        borderRadius: BorderRadius.circular(24),
        border: Border.all(
          color: isDarkMode ? const Color(0xFF1F2937) : const Color(0xFFE2E8F0),
        ),
        boxShadow: [
          BoxShadow(
            color:
                isDarkMode ? const Color(0x22000000) : const Color(0x140F172A),
            blurRadius: 18,
            offset: const Offset(0, 12),
          ),
        ],
      ),
      child: child,
    );
  }

  List<PieChartSectionData> _buildPieSections() {
    return _breakdown.take(5).map((item) {
      return PieChartSectionData(
        value: item.amount,
        color: _parseColor(item.categoryColor),
        title: '${item.percentage.toStringAsFixed(0)}%',
        radius: 66,
        titleStyle: const TextStyle(
          color: Colors.white,
          fontWeight: FontWeight.w700,
          fontSize: 12,
        ),
      );
    }).toList();
  }

  List<_ComparisonPoint> _buildComparisonPoints({
    required _AnalyticsPeriod period,
    required List<Expense> expenses,
    required List<Budget> budgets,
    required DateTime now,
  }) {
    final buckets = _buildTimeBuckets(period, now);
    return buckets
        .map(
          (bucket) => _ComparisonPoint(
            shortLabel: bucket.shortLabel,
            fullLabel: bucket.fullLabel,
            start: bucket.start,
            end: bucket.end,
            budget: _budgetTotalForRange(budgets, bucket.start, bucket.end),
            spent: _expenseTotalForRange(expenses, bucket.start, bucket.end),
            isCurrent: bucket.isCurrent,
          ),
        )
        .toList();
  }

  List<_TimeBucket> _buildTimeBuckets(
    _AnalyticsPeriod period,
    DateTime now,
  ) {
    final today = _dateOnly(now);

    switch (period) {
      case _AnalyticsPeriod.daily:
        return List.generate(7, (index) {
          final day = today.subtract(Duration(days: 6 - index));
          return _TimeBucket(
            shortLabel: DateFormat('E').format(day),
            fullLabel: DateFormat('d MMM yyyy').format(day),
            start: day,
            end: day,
            isCurrent: index == 6,
          );
        });
      case _AnalyticsPeriod.weekly:
        final currentWeekStart = _startOfWeek(today);
        return List.generate(8, (index) {
          final start =
              currentWeekStart.subtract(Duration(days: (7 - index) * 7));
          final end = start.add(const Duration(days: 6));
          return _TimeBucket(
            shortLabel: DateFormat('d MMM').format(start),
            fullLabel:
                '${DateFormat('d MMM').format(start)} - ${DateFormat('d MMM yyyy').format(end)}',
            start: start,
            end: end,
            isCurrent: index == 7,
          );
        });
      case _AnalyticsPeriod.monthly:
        return List.generate(6, (index) {
          final monthStart = DateTime(today.year, today.month - (5 - index), 1);
          final monthEnd = DateTime(monthStart.year, monthStart.month + 1, 0);
          return _TimeBucket(
            shortLabel: DateFormat('MMM').format(monthStart),
            fullLabel: DateFormat('MMMM yyyy').format(monthStart),
            start: monthStart,
            end: monthEnd,
            isCurrent: index == 5,
          );
        });
      case _AnalyticsPeriod.yearly:
        return List.generate(5, (index) {
          final year = today.year - (4 - index);
          return _TimeBucket(
            shortLabel: year.toString(),
            fullLabel: year.toString(),
            start: DateTime(year, 1, 1),
            end: DateTime(year, 12, 31),
            isCurrent: index == 4,
          );
        });
    }
  }

  double _expenseTotalForRange(
    List<Expense> expenses,
    DateTime start,
    DateTime end,
  ) {
    return expenses.fold<double>(0, (sum, expense) {
      final expenseDate = _dateOnly(expense.date);
      if (_isWithinRange(expenseDate, start, end)) {
        return sum + expense.amount;
      }
      return sum;
    });
  }

  double _budgetTotalForRange(
    List<Budget> budgets,
    DateTime start,
    DateTime end,
  ) {
    return budgets.fold<double>(0, (sum, budget) {
      return sum + _allocatedBudgetAmount(budget, start, end);
    });
  }

  double _allocatedBudgetAmount(
    Budget budget,
    DateTime start,
    DateTime end,
  ) {
    final budgetStart = _dateOnly(budget.startDate);
    final budgetEnd = _dateOnly(budget.endDate);
    final overlapStart = _maxDate(budgetStart, start);
    final overlapEnd = _minDate(budgetEnd, end);

    if (overlapStart.isAfter(overlapEnd)) {
      return 0;
    }

    final totalDays = budgetEnd.difference(budgetStart).inDays + 1;
    final overlapDays = overlapEnd.difference(overlapStart).inDays + 1;

    if (totalDays <= 0 || overlapDays <= 0) {
      return 0;
    }

    return budget.amount * (overlapDays / totalDays);
  }

  bool _isWithinRange(DateTime value, DateTime start, DateTime end) {
    return !value.isBefore(start) && !value.isAfter(end);
  }

  DateTime _startOfWeek(DateTime value) {
    final normalized = _dateOnly(value);
    return normalized.subtract(Duration(days: normalized.weekday - 1));
  }

  DateTime _dateOnly(DateTime value) {
    return DateTime(value.year, value.month, value.day);
  }

  DateTime _minDate(DateTime left, DateTime right) {
    return left.isBefore(right) ? left : right;
  }

  DateTime _maxDate(DateTime left, DateTime right) {
    return left.isAfter(right) ? left : right;
  }

  double _computeChartMax(List<_ComparisonPoint> points) {
    final highest = points.fold<double>(
      0,
      (current, item) => math.max(current, math.max(item.spent, item.budget)),
    );

    if (highest <= 0) {
      return 100;
    }

    return ((highest * 1.2) / 25).ceil() * 25.0;
  }

  String _currency(double value) => _currencyFormat.format(value);

  String _compactAmount(double value) => _compactCurrencyFormat.format(value);

  String _activeRangeLabel() {
    final now = DateTime.now();
    final bucket = _buildTimeBuckets(_selectedPeriod, now).last;
    if (_selectedPeriod == _AnalyticsPeriod.daily) {
      return DateFormat('d MMM yyyy').format(bucket.start);
    }
    if (_selectedPeriod == _AnalyticsPeriod.monthly) {
      return DateFormat('MMMM yyyy').format(bucket.start);
    }
    if (_selectedPeriod == _AnalyticsPeriod.yearly) {
      return bucket.start.year.toString();
    }
    return '${DateFormat('d MMM').format(bucket.start)} - ${DateFormat('d MMM yyyy').format(bucket.end)}';
  }

  Color _parseColor(String? value) {
    if (value == null || value.isEmpty) {
      return const Color(0xFF64748B);
    }

    final normalized = value.replaceFirst('#', '');
    return Color(int.parse('FF$normalized', radix: 16));
  }
}

enum _AnalyticsPeriod {
  daily('Daily'),
  weekly('Weekly'),
  monthly('Monthly'),
  yearly('Yearly');

  const _AnalyticsPeriod(this.label);

  final String label;
}

class _DateRange {
  const _DateRange({
    required this.start,
    required this.end,
  });

  final DateTime start;
  final DateTime end;
}

class _TimeBucket {
  const _TimeBucket({
    required this.shortLabel,
    required this.fullLabel,
    required this.start,
    required this.end,
    required this.isCurrent,
  });

  final String shortLabel;
  final String fullLabel;
  final DateTime start;
  final DateTime end;
  final bool isCurrent;
}

class _ComparisonPoint {
  const _ComparisonPoint({
    required this.shortLabel,
    required this.fullLabel,
    required this.start,
    required this.end,
    required this.budget,
    required this.spent,
    required this.isCurrent,
  });

  final String shortLabel;
  final String fullLabel;
  final DateTime start;
  final DateTime end;
  final double budget;
  final double spent;
  final bool isCurrent;
}

class _LegendDot extends StatelessWidget {
  const _LegendDot({
    required this.label,
    required this.color,
  });

  final String label;
  final Color color;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Container(
          width: 12,
          height: 12,
          decoration: BoxDecoration(
            color: color,
            borderRadius: BorderRadius.circular(999),
          ),
        ),
        const SizedBox(width: 8),
        Text(
          label,
          style: const TextStyle(fontWeight: FontWeight.w600),
        ),
      ],
    );
  }
}
