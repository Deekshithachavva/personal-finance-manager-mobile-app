import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

import '../models/budget.dart';
import '../models/category.dart';
import '../services/api_service.dart';
import '../utils/theme.dart';
import '../widgets/app_page_scaffold.dart';

class BudgetsScreen extends StatefulWidget {
  static const routeName = '/budgets';

  const BudgetsScreen({super.key});

  @override
  State<BudgetsScreen> createState() => _BudgetsScreenState();
}

class _BudgetsScreenState extends State<BudgetsScreen> {
  static const String _customCategoryColor = '#14b8a6';
  static const String _customCategoryIcon = 'category';

  final ApiService _apiService = ApiService();
  final NumberFormat _currencyFormat = NumberFormat.currency(symbol: '\$');

  bool _isLoading = true;
  List<Budget> _budgets = const [];
  List<Category> _categories = const [];

  @override
  void initState() {
    super.initState();
    _loadData();
  }

  Future<void> _loadData() async {
    setState(() {
      _isLoading = true;
    });

    try {
      final results = await Future.wait([
        _apiService.getBudgets(page: 0, size: 50),
        _apiService.getCategories(),
      ]);

      if (!mounted) {
        return;
      }

      setState(() {
        _budgets = results[0] as List<Budget>;
        _categories = results[1] as List<Category>;
      });
    } catch (error) {
      if (!mounted) {
        return;
      }
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Failed to load budgets: $error'),
          backgroundColor: AppTheme.danger,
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

  Future<void> _showCreateBudgetDialog() async {
    final navigator = Navigator.of(context);
    final messenger = ScaffoldMessenger.of(context);
    final amountController = TextEditingController();
    final dialogCategories = List<Category>.of(_categories);
    int? selectedCategoryId =
        dialogCategories.isNotEmpty ? dialogCategories.first.id : null;
    DateTime selectedMonth =
        DateTime(DateTime.now().year, DateTime.now().month, 1);

    await showDialog<void>(
      context: context,
      builder: (context) {
        return StatefulBuilder(
          builder: (context, setDialogState) {
            return AlertDialog(
              title: const Text('Create budget'),
              content: SingleChildScrollView(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    TextField(
                      controller: amountController,
                      keyboardType:
                          const TextInputType.numberWithOptions(decimal: true),
                      decoration: const InputDecoration(
                        labelText: 'Amount',
                        prefixIcon: Icon(Icons.attach_money_rounded),
                      ),
                    ),
                    const SizedBox(height: 16),
                    if (dialogCategories.isEmpty)
                      Container(
                        width: double.infinity,
                        padding: const EdgeInsets.all(16),
                        decoration: BoxDecoration(
                          color: Theme.of(
                            context,
                          ).colorScheme.surface.withValues(alpha: 0.7),
                          borderRadius: BorderRadius.circular(18),
                        ),
                        child: Text(
                          'No expense categories yet. Add one below to create the first monthly budget.',
                          style: Theme.of(context).textTheme.bodyMedium,
                        ),
                      )
                    else
                      DropdownButtonFormField<int>(
                        key: ValueKey(selectedCategoryId),
                        initialValue: selectedCategoryId,
                        items: dialogCategories
                            .map(
                              (category) => DropdownMenuItem<int>(
                                value: category.id,
                                child: Text(category.name),
                              ),
                            )
                            .toList(),
                        onChanged: (value) {
                          if (value != null) {
                            setDialogState(() {
                              selectedCategoryId = value;
                            });
                          }
                        },
                        decoration: const InputDecoration(
                          labelText: 'Category',
                          prefixIcon: Icon(Icons.category_outlined),
                        ),
                      ),
                    const SizedBox(height: 8),
                    Align(
                      alignment: Alignment.centerLeft,
                      child: TextButton.icon(
                        onPressed: () async {
                          final createdCategory =
                              await _showCreateCategoryDialog();
                          if (createdCategory == null || !mounted) {
                            return;
                          }

                          setDialogState(() {
                            dialogCategories.add(createdCategory);
                            dialogCategories.sort(
                              (left, right) =>
                                  left.name.toLowerCase().compareTo(
                                        right.name.toLowerCase(),
                                      ),
                            );
                            selectedCategoryId = createdCategory.id;
                          });

                          setState(() {
                            _categories = List<Category>.of(dialogCategories);
                          });
                        },
                        icon: const Icon(Icons.add_circle_outline_rounded),
                        label: Text(
                          dialogCategories.isEmpty
                              ? 'Add your first category'
                              : 'Add a custom category',
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      leading: const Icon(Icons.calendar_month_rounded),
                      title: const Text('Budget month'),
                      subtitle:
                          Text(DateFormat('MMMM yyyy').format(selectedMonth)),
                      onTap: () async {
                        final picked = await showDatePicker(
                          context: context,
                          initialDate: selectedMonth,
                          firstDate: DateTime(2020),
                          lastDate: DateTime(2035),
                          initialDatePickerMode: DatePickerMode.year,
                        );
                        if (picked != null) {
                          setDialogState(() {
                            selectedMonth =
                                DateTime(picked.year, picked.month, 1);
                          });
                        }
                      },
                    ),
                  ],
                ),
              ),
              actions: [
                TextButton(
                  onPressed: () => Navigator.of(context).pop(),
                  child: const Text('Cancel'),
                ),
                ElevatedButton(
                  onPressed: () async {
                    final amount =
                        double.tryParse(amountController.text.trim());
                    if (amount == null || amount <= 0) {
                      messenger.showSnackBar(
                        const SnackBar(
                          content: Text('Enter a valid budget amount.'),
                        ),
                      );
                      return;
                    }
                    if (selectedCategoryId == null) {
                      messenger.showSnackBar(
                        const SnackBar(
                          content: Text('Add or select a category first.'),
                        ),
                      );
                      return;
                    }

                    final budget = Budget(
                      id: 0,
                      amount: amount,
                      categoryId: selectedCategoryId!,
                      categoryName: '',
                      categoryColor: '',
                      categoryIcon: '',
                      userId: 0,
                      startDate: selectedMonth,
                      endDate: DateTime(
                        selectedMonth.year,
                        selectedMonth.month + 1,
                        0,
                      ),
                      period: 'MONTHLY',
                      createdAt: DateTime.now(),
                      updatedAt: DateTime.now(),
                    );

                    try {
                      await _apiService.createBudget(budget);
                      if (!mounted) {
                        return;
                      }
                      navigator.pop();
                      await _loadData();
                      if (!mounted) {
                        return;
                      }
                      messenger.showSnackBar(
                        const SnackBar(
                          content: Text('Budget created successfully.'),
                          backgroundColor: AppTheme.success,
                        ),
                      );
                    } catch (error) {
                      if (!mounted) {
                        return;
                      }
                      messenger.showSnackBar(
                        SnackBar(
                          content: Text('Failed to create budget: $error'),
                          backgroundColor: AppTheme.danger,
                        ),
                      );
                    }
                  },
                  child: const Text('Save'),
                ),
              ],
            );
          },
        );
      },
    );

    amountController.dispose();
  }

  Future<Category?> _showCreateCategoryDialog() async {
    final messenger = ScaffoldMessenger.of(context);
    final nameController = TextEditingController();

    final category = await showDialog<Category>(
      context: context,
      builder: (dialogContext) {
        var isSaving = false;

        return StatefulBuilder(
          builder: (context, setDialogState) {
            return AlertDialog(
              title: const Text('Add custom category'),
              content: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Create a category you can use for monthly budgets and expenses.',
                    style: Theme.of(context).textTheme.bodyMedium,
                  ),
                  const SizedBox(height: 16),
                  TextField(
                    controller: nameController,
                    textCapitalization: TextCapitalization.words,
                    autofocus: true,
                    decoration: const InputDecoration(
                      labelText: 'Category name',
                      hintText: 'Examples: Pets, Subscriptions, Gym',
                      prefixIcon: Icon(Icons.sell_outlined),
                    ),
                  ),
                ],
              ),
              actions: [
                TextButton(
                  onPressed:
                      isSaving ? null : () => Navigator.of(dialogContext).pop(),
                  child: const Text('Cancel'),
                ),
                ElevatedButton(
                  onPressed: isSaving
                      ? null
                      : () async {
                          final dialogNavigator = Navigator.of(dialogContext);
                          final name = nameController.text.trim();
                          if (name.isEmpty) {
                            messenger.showSnackBar(
                              const SnackBar(
                                content: Text('Enter a category name.'),
                              ),
                            );
                            return;
                          }

                          setDialogState(() {
                            isSaving = true;
                          });

                          try {
                            final createdCategory =
                                await _apiService.createCategory(
                              Category(
                                id: 0,
                                name: name,
                                type: 'EXPENSE',
                                color: _customCategoryColor,
                                icon: _customCategoryIcon,
                              ),
                            );

                            if (!mounted) {
                              return;
                            }

                            dialogNavigator.pop(createdCategory);
                          } catch (error) {
                            if (!mounted) {
                              return;
                            }

                            messenger.showSnackBar(
                              SnackBar(
                                content: Text('Failed to add category: $error'),
                                backgroundColor: AppTheme.danger,
                              ),
                            );

                            setDialogState(() {
                              isSaving = false;
                            });
                          }
                        },
                  child: isSaving
                      ? const SizedBox(
                          width: 20,
                          height: 20,
                          child: CircularProgressIndicator(strokeWidth: 2.2),
                        )
                      : const Text('Add'),
                ),
              ],
            );
          },
        );
      },
    );

    nameController.dispose();

    if (category != null && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Category "${category.name}" added.'),
          backgroundColor: AppTheme.success,
        ),
      );
    }

    return category;
  }

  @override
  Widget build(BuildContext context) {
    return AppPageScaffold(
      title: 'Budgets',
      subtitle:
          'Plan category budgets by month and keep your spending targets visible throughout the app.',
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _showCreateBudgetDialog,
        icon: const Icon(Icons.add_rounded),
        label: const Text('Add budget'),
      ),
      child: _isLoading
          ? const Padding(
              padding: EdgeInsets.all(40),
              child: Center(child: CircularProgressIndicator()),
            )
          : _budgets.isEmpty
              ? AppSurface(
                  child: Column(
                    children: [
                      const Icon(Icons.account_balance_wallet_outlined,
                          size: 46),
                      const SizedBox(height: 12),
                      Text(
                        'No budgets created yet.',
                        style: Theme.of(context).textTheme.titleMedium,
                      ),
                      const SizedBox(height: 8),
                      Text(
                        'Create a monthly budget to compare planned and actual spending.',
                        style: Theme.of(context).textTheme.bodyMedium,
                        textAlign: TextAlign.center,
                      ),
                      const SizedBox(height: 18),
                      ElevatedButton(
                        onPressed: _showCreateBudgetDialog,
                        child: const Text('Create budget'),
                      ),
                    ],
                  ),
                )
              : ListView.separated(
                  shrinkWrap: true,
                  physics: const NeverScrollableScrollPhysics(),
                  itemCount: _budgets.length,
                  separatorBuilder: (_, __) => const SizedBox(height: 12),
                  itemBuilder: (context, index) {
                    final budget = _budgets[index];
                    return AppSurface(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            children: [
                              Container(
                                width: 46,
                                height: 46,
                                decoration: BoxDecoration(
                                  color: AppTheme.secondary
                                      .withValues(alpha: 0.12),
                                  borderRadius: BorderRadius.circular(16),
                                ),
                                child: const Icon(
                                  Icons.account_balance_wallet_rounded,
                                  color: AppTheme.secondary,
                                ),
                              ),
                              const SizedBox(width: 14),
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                      budget.categoryName ?? 'Uncategorized',
                                      style: Theme.of(context)
                                          .textTheme
                                          .titleMedium
                                          ?.copyWith(
                                              fontWeight: FontWeight.w700),
                                    ),
                                    const SizedBox(height: 4),
                                    Text(
                                      budget.period,
                                      style: Theme.of(context)
                                          .textTheme
                                          .bodyMedium,
                                    ),
                                  ],
                                ),
                              ),
                              Text(
                                _currencyFormat.format(budget.amount),
                                style: Theme.of(context)
                                    .textTheme
                                    .titleMedium
                                    ?.copyWith(fontWeight: FontWeight.w700),
                              ),
                            ],
                          ),
                          const SizedBox(height: 16),
                          Text(
                            'Range',
                            style: Theme.of(context)
                                .textTheme
                                .titleSmall
                                ?.copyWith(
                                  fontWeight: FontWeight.w600,
                                ),
                          ),
                          const SizedBox(height: 6),
                          Text(
                            '${DateFormat('d MMM yyyy').format(budget.startDate)} - ${DateFormat('d MMM yyyy').format(budget.endDate)}',
                            style: Theme.of(context).textTheme.bodyMedium,
                          ),
                        ],
                      ),
                    );
                  },
                ),
    );
  }
}
