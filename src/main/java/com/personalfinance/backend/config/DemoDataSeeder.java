package com.personalfinance.backend.config;

import com.personalfinance.backend.entities.Budget;
import com.personalfinance.backend.entities.Category;
import com.personalfinance.backend.entities.Expense;
import com.personalfinance.backend.entities.Income;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.repositories.BudgetRepository;
import com.personalfinance.backend.repositories.CategoryRepository;
import com.personalfinance.backend.repositories.ExpenseRepository;
import com.personalfinance.backend.repositories.IncomeRepository;
import com.personalfinance.backend.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
@ConditionalOnProperty(prefix = "app.demo-data", name = "seed", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DemoDataSeeder.class);

    private static final LocalDate START_DATE = LocalDate.of(2025, 11, 1);
    private static final LocalDate END_DATE = LocalDate.of(2026, 3, 23);

    private static final DemoUserDefinition PRIMARY_DEMO_USER = new DemoUserDefinition(
            "demofinance",
            "demo.finance@example.com",
            "Demo@12345",
            "Avery",
            "Shaw"
    );

    private static final List<String> OPTIONAL_EXISTING_USERNAMES = List.of(
            "codextest",
            "flowuser0322"
    );

    private static final List<CategorySeed> DEFAULT_EXPENSE_CATEGORIES = List.of(
            new CategorySeed("Bills & Utilities", Category.CategoryType.EXPENSE, "#2ecc71", "receipt", true),
            new CategorySeed("Education", Category.CategoryType.EXPENSE, "#16a085", "school", true),
            new CategorySeed("Entertainment", Category.CategoryType.EXPENSE, "#f1c40f", "movie", true),
            new CategorySeed("Food & Dining", Category.CategoryType.EXPENSE, "#e74c3c", "restaurant", true),
            new CategorySeed("Groceries", Category.CategoryType.EXPENSE, "#27ae60", "shopping_basket", true),
            new CategorySeed("Healthcare", Category.CategoryType.EXPENSE, "#e67e22", "local_hospital", true),
            new CategorySeed("Other", Category.CategoryType.EXPENSE, "#95a5a6", "more_horiz", true),
            new CategorySeed("Shopping", Category.CategoryType.EXPENSE, "#9b59b6", "shopping_cart", true),
            new CategorySeed("Transportation", Category.CategoryType.EXPENSE, "#3498db", "directions_car", true),
            new CategorySeed("Travel", Category.CategoryType.EXPENSE, "#34495e", "flight", true)
    );

    private static final List<CategorySeed> DEFAULT_INCOME_CATEGORIES = List.of(
            new CategorySeed("Freelance", Category.CategoryType.INCOME, "#f39c12", "computer", true),
            new CategorySeed("Gifts", Category.CategoryType.INCOME, "#e74c3c", "card_giftcard", true),
            new CategorySeed("Investments", Category.CategoryType.INCOME, "#9b59b6", "trending_up", true),
            new CategorySeed("Other Income", Category.CategoryType.INCOME, "#95a5a6", "attach_money", true),
            new CategorySeed("Salary", Category.CategoryType.INCOME, "#27ae60", "work", true)
    );

    private static final List<CategorySeed> CUSTOM_EXPENSE_CATEGORIES = List.of(
            new CategorySeed("Fitness", Category.CategoryType.EXPENSE, "#10b981", "fitness_center", false),
            new CategorySeed("Housing", Category.CategoryType.EXPENSE, "#0f766e", "home", false),
            new CategorySeed("Subscriptions", Category.CategoryType.EXPENSE, "#8b5cf6", "subscriptions", false)
    );

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final BudgetRepository budgetRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ExpenseRepository expenseRepository,
            IncomeRepository incomeRepository,
            BudgetRepository budgetRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
        this.budgetRepository = budgetRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureGlobalDefaultCategories();

        Set<Long> seededUserIds = new LinkedHashSet<>();
        User demoUser = createOrUpdatePrimaryDemoUser();
        rebuildDemoData(demoUser);
        seededUserIds.add(demoUser.getId());

        for (String username : OPTIONAL_EXISTING_USERNAMES) {
            Optional<User> existingUser = userRepository.findByUsername(username);
            if (existingUser.isEmpty()) {
                continue;
            }

            User user = existingUser.get();
            if (seededUserIds.contains(user.getId())) {
                continue;
            }

            long existingExpenses = expenseRepository.countByUserId(user.getId());
            boolean hasBudgets = !budgetRepository.findByUserIdOrderByYearDescMonthDesc(user.getId()).isEmpty();
            if (existingExpenses > 0 || hasBudgets) {
                logger.info("Skipping demo seed for existing user '{}' because it already has data.", username);
                continue;
            }

            rebuildDemoData(user);
            seededUserIds.add(user.getId());
        }

        logger.info(
                "Demo data ready from {} to {}. Login with '{}' / '{}'.",
                START_DATE,
                END_DATE,
                PRIMARY_DEMO_USER.username(),
                PRIMARY_DEMO_USER.password()
        );
    }

    private User createOrUpdatePrimaryDemoUser() {
        User user = userRepository.findByUsername(PRIMARY_DEMO_USER.username()).orElseGet(User::new);
        user.setUsername(PRIMARY_DEMO_USER.username());
        user.setEmail(PRIMARY_DEMO_USER.email());
        user.setPasswordHash(passwordEncoder.encode(PRIMARY_DEMO_USER.password()));
        user.setFirstName(PRIMARY_DEMO_USER.firstName());
        user.setLastName(PRIMARY_DEMO_USER.lastName());
        user.setCurrency("USD");
        return userRepository.save(user);
    }

    private void rebuildDemoData(User user) {
        budgetRepository.deleteByUser(user);
        expenseRepository.deleteByUser(user);
        incomeRepository.deleteByUser(user);
        categoryRepository.deleteByUser(user);

        Map<String, Category> expenseCategories = ensureUserExpenseCategories(user);
        Map<String, Category> incomeCategories = ensureUserIncomeCategories(user);

        budgetRepository.saveAll(buildBudgets(user, expenseCategories));
        incomeRepository.saveAll(buildIncome(user, incomeCategories));
        expenseRepository.saveAll(buildExpenses(user, expenseCategories));

        logger.info("Seeded demo activity for user '{}'.", user.getUsername());
    }

    private void ensureGlobalDefaultCategories() {
        for (CategorySeed seed : DEFAULT_EXPENSE_CATEGORIES) {
            ensureGlobalCategory(seed);
        }
        for (CategorySeed seed : DEFAULT_INCOME_CATEGORIES) {
            ensureGlobalCategory(seed);
        }
    }

    private void ensureGlobalCategory(CategorySeed seed) {
        if (categoryRepository.existsByNameAndUserIsNullAndType(seed.name(), seed.type())) {
            return;
        }

        Category category = new Category();
        category.setName(seed.name());
        category.setType(seed.type());
        category.setColor(seed.color());
        category.setIcon(seed.icon());
        category.setDefault(seed.isDefault());
        category.setUser(null);
        categoryRepository.save(category);
    }

    private Map<String, Category> ensureUserExpenseCategories(User user) {
        Map<String, Category> categories = new LinkedHashMap<>();

        for (CategorySeed seed : DEFAULT_EXPENSE_CATEGORIES) {
            categories.put(seed.name(), findRequiredGlobalCategory(seed.name(), seed.type()));
        }

        for (CategorySeed seed : CUSTOM_EXPENSE_CATEGORIES) {
            Category category = categoryRepository.findByNameAndUserAndType(seed.name(), user, seed.type())
                    .orElseGet(() -> createUserCategory(user, seed));
            categories.put(seed.name(), category);
        }

        return categories;
    }

    private Map<String, Category> ensureUserIncomeCategories(User user) {
        Map<String, Category> categories = new LinkedHashMap<>();
        for (CategorySeed seed : DEFAULT_INCOME_CATEGORIES) {
            categories.put(seed.name(), findRequiredGlobalCategory(seed.name(), seed.type()));
        }
        return categories;
    }

    private Category findRequiredGlobalCategory(String name, Category.CategoryType type) {
        return categoryRepository.findByNameAndUserIsNullAndType(name, type)
                .orElseThrow(() -> new IllegalStateException("Missing required default category: " + name));
    }

    private Category createUserCategory(User user, CategorySeed seed) {
        Category category = new Category();
        category.setName(seed.name());
        category.setType(seed.type());
        category.setColor(seed.color());
        category.setIcon(seed.icon());
        category.setDefault(seed.isDefault());
        category.setUser(user);
        return categoryRepository.save(category);
    }

    private List<Budget> buildBudgets(User user, Map<String, Category> categories) {
        Map<String, double[]> planByCategory = Map.of(
                "Housing", new double[]{1025, 1025, 1025, 1025, 1025},
                "Groceries", new double[]{520, 560, 535, 515, 580},
                "Food & Dining", new double[]{230, 300, 250, 235, 285},
                "Transportation", new double[]{185, 205, 190, 180, 210},
                "Bills & Utilities", new double[]{220, 230, 225, 215, 235},
                "Shopping", new double[]{180, 280, 190, 175, 225},
                "Entertainment", new double[]{140, 220, 160, 150, 190},
                "Subscriptions", new double[]{58, 58, 58, 58, 58},
                "Fitness", new double[]{72, 72, 72, 72, 72},
                "Travel", new double[]{0, 980, 0, 0, 520}
        );

        List<Budget> budgets = new ArrayList<>();
        List<YearMonth> months = demoMonths();

        for (int index = 0; index < months.size(); index++) {
            YearMonth month = months.get(index);
            LocalDate startDate = month.atDay(1);
            LocalDate endDate = month.atEndOfMonth();

            for (Map.Entry<String, double[]> entry : planByCategory.entrySet()) {
                double amount = entry.getValue()[index];
                if (amount <= 0) {
                    continue;
                }

                Budget budget = new Budget();
                budget.setUser(user);
                budget.setCategory(categories.get(entry.getKey()));
                budget.setAmount(toAmount(amount));
                budget.setPeriod(Budget.BudgetPeriod.MONTHLY);
                budget.setStartDate(startDate);
                budget.setEndDate(endDate);
                budgets.add(budget);
            }
        }

        return budgets;
    }

    private List<Income> buildIncome(User user, Map<String, Category> categories) {
        List<Income> income = new ArrayList<>();

        addIncome(income, user, categories.get("Salary"), LocalDate.of(2025, 11, 1), 4680, "Monthly salary");
        addIncome(income, user, categories.get("Freelance"), LocalDate.of(2025, 11, 19), 780, "Brand copywriting project");

        addIncome(income, user, categories.get("Salary"), LocalDate.of(2025, 12, 1), 4680, "Monthly salary");
        addIncome(income, user, categories.get("Freelance"), LocalDate.of(2025, 12, 18), 1120, "Holiday campaign sprint");
        addIncome(income, user, categories.get("Gifts"), LocalDate.of(2025, 12, 25), 250, "Family holiday gift");

        addIncome(income, user, categories.get("Salary"), LocalDate.of(2026, 1, 1), 4820, "Monthly salary");
        addIncome(income, user, categories.get("Freelance"), LocalDate.of(2026, 1, 16), 690, "Landing page refresh");
        addIncome(income, user, categories.get("Investments"), LocalDate.of(2026, 1, 15), 145, "Quarterly ETF dividend");

        addIncome(income, user, categories.get("Salary"), LocalDate.of(2026, 2, 1), 4820, "Monthly salary");
        addIncome(income, user, categories.get("Freelance"), LocalDate.of(2026, 2, 20), 940, "Product launch support");

        addIncome(income, user, categories.get("Salary"), LocalDate.of(2026, 3, 1), 4950, "Monthly salary");
        addIncome(income, user, categories.get("Freelance"), LocalDate.of(2026, 3, 20), 1180, "Content strategy workshop");
        addIncome(income, user, categories.get("Investments"), LocalDate.of(2026, 3, 15), 160, "Dividend payout");

        return income;
    }

    private List<Expense> buildExpenses(User user, Map<String, Category> categories) {
        List<Expense> expenses = new ArrayList<>();
        List<YearMonth> months = demoMonths();

        double[] rent = {975, 975, 985, 985, 990};
        double[] utilities = {118, 126, 122, 119, 128};
        double[] subscriptions = {46, 46, 49, 49, 52};
        double[] fitness = {39, 39, 42, 42, 42};

        double[][] groceryWeeks = {
                {96, 112, 89, 104},
                {132, 118, 94, 107},
                {109, 91, 120, 103},
                {98, 116, 87, 101},
                {121, 109, 95, 84}
        };

        double[][] diningDays = {
                {24, 38, 21, 47},
                {26, 44, 28, 53},
                {22, 36, 18, 41},
                {19, 35, 24, 46},
                {28, 39, 22, 58}
        };

        double[][] transportDays = {
                {16, 14, 19, 18, 13, 21},
                {18, 15, 24, 19, 16, 22},
                {14, 17, 20, 16, 15, 19},
                {15, 13, 18, 17, 12, 20},
                {17, 16, 22, 19, 15, 24}
        };

        double[][] entertainmentDays = {
                {18, 34},
                {44, 96},
                {24, 58},
                {22, 49},
                {31, 82}
        };

        double[] shopping = {68, 182, 149, 94, 138};

        for (int index = 0; index < months.size(); index++) {
            YearMonth month = months.get(index);

            addExpense(expenses, user, categories.get("Housing"), day(month, 2), rent[index], "Apartment rent");
            addExpense(expenses, user, categories.get("Bills & Utilities"), day(month, 6), utilities[index], "Electricity, water, and internet");
            addExpense(expenses, user, categories.get("Subscriptions"), day(month, 4), subscriptions[index], "Streaming, storage, and music apps");
            addExpense(expenses, user, categories.get("Fitness"), day(month, 9), fitness[index], "Gym membership");

            addWeeklySeries(expenses, user, categories.get("Groceries"), month, DayOfWeek.SATURDAY, groceryWeeks[index], "Weekly groceries");
            addSeriesOnDays(expenses, user, categories.get("Food & Dining"), month, new int[]{7, 13, 20, 27}, diningDays[index], "Dining out");
            addSeriesOnDays(expenses, user, categories.get("Transportation"), month, new int[]{3, 8, 12, 17, 22, 26}, transportDays[index], "Commute and ride shares");
            addSeriesOnDays(expenses, user, categories.get("Entertainment"), month, new int[]{11, 24}, entertainmentDays[index], "Movies and events");
            addExpense(expenses, user, categories.get("Shopping"), day(month, 21), shopping[index], monthlyShoppingDescription(month));
        }

        addExpense(expenses, user, categories.get("Healthcare"), LocalDate.of(2025, 11, 14), 82, "Pharmacy and supplements");
        addExpense(expenses, user, categories.get("Travel"), LocalDate.of(2025, 12, 19), 420, "Flight to Goa");
        addExpense(expenses, user, categories.get("Travel"), LocalDate.of(2025, 12, 21), 360, "Hotel stay");
        addExpense(expenses, user, categories.get("Travel"), LocalDate.of(2025, 12, 23), 96, "Airport transfers and local transport");
        addExpense(expenses, user, categories.get("Food & Dining"), LocalDate.of(2025, 12, 24), 76, "Beachside dinner");
        addExpense(expenses, user, categories.get("Education"), LocalDate.of(2026, 1, 11), 89, "UX research course");
        addExpense(expenses, user, categories.get("Healthcare"), LocalDate.of(2026, 1, 17), 36, "Seasonal medicines");
        addExpense(expenses, user, categories.get("Food & Dining"), LocalDate.of(2026, 2, 14), 72, "Valentine dinner");
        addExpense(expenses, user, categories.get("Healthcare"), LocalDate.of(2026, 2, 18), 128, "Dental cleaning");
        addExpense(expenses, user, categories.get("Travel"), LocalDate.of(2026, 3, 6), 95, "Weekend train tickets");
        addExpense(expenses, user, categories.get("Travel"), LocalDate.of(2026, 3, 7), 210, "Boutique hotel");
        addExpense(expenses, user, categories.get("Travel"), LocalDate.of(2026, 3, 8), 58, "Cafes and local travel");
        addExpense(expenses, user, categories.get("Entertainment"), LocalDate.of(2026, 3, 16), 48, "Live comedy night");
        addExpense(expenses, user, categories.get("Groceries"), LocalDate.of(2026, 3, 22), 83, "Fresh produce top-up");
        addExpense(expenses, user, categories.get("Food & Dining"), LocalDate.of(2026, 3, 23), 26, "Coffee and lunch meeting");

        return expenses;
    }

    private void addWeeklySeries(
            List<Expense> expenses,
            User user,
            Category category,
            YearMonth month,
            DayOfWeek dayOfWeek,
            double[] amounts,
            String description
    ) {
        LocalDate cursor = month.atDay(1);
        while (cursor.getDayOfWeek() != dayOfWeek) {
            cursor = cursor.plusDays(1);
        }

        for (double amount : amounts) {
            addExpense(expenses, user, category, cursor, amount, description);
            cursor = cursor.plusWeeks(1);
        }
    }

    private void addSeriesOnDays(
            List<Expense> expenses,
            User user,
            Category category,
            YearMonth month,
            int[] days,
            double[] amounts,
            String description
    ) {
        for (int index = 0; index < days.length && index < amounts.length; index++) {
            addExpense(expenses, user, category, day(month, days[index]), amounts[index], description);
        }
    }

    private void addExpense(
            List<Expense> expenses,
            User user,
            Category category,
            LocalDate date,
            double amount,
            String description
    ) {
        if (date.isBefore(START_DATE) || date.isAfter(END_DATE)) {
            return;
        }

        Expense expense = new Expense();
        expense.setUser(user);
        expense.setCategory(category);
        expense.setDate(date);
        expense.setAmount(toAmount(amount));
        expense.setDescription(description);
        expenses.add(expense);
    }

    private void addIncome(
            List<Income> income,
            User user,
            Category category,
            LocalDate date,
            double amount,
            String description
    ) {
        if (date.isBefore(START_DATE) || date.isAfter(END_DATE)) {
            return;
        }

        Income entry = new Income();
        entry.setUser(user);
        entry.setCategory(category);
        entry.setDate(date);
        entry.setAmount(toAmount(amount));
        entry.setDescription(description);
        income.add(entry);
    }

    private List<YearMonth> demoMonths() {
        List<YearMonth> months = new ArrayList<>();
        YearMonth month = YearMonth.from(START_DATE);
        YearMonth lastMonth = YearMonth.from(END_DATE);

        while (!month.isAfter(lastMonth)) {
            months.add(month);
            month = month.plusMonths(1);
        }

        return months;
    }

    private LocalDate day(YearMonth month, int requestedDay) {
        return month.atDay(Math.min(requestedDay, month.lengthOfMonth()));
    }

    private BigDecimal toAmount(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    private String monthlyShoppingDescription(YearMonth month) {
        return switch (month.getMonthValue()) {
            case 11 -> "Home office accessories";
            case 12 -> "Holiday gifts and decor";
            case 1 -> "Desk chair upgrade";
            case 2 -> "Bedroom refresh";
            default -> "Spring wardrobe update";
        };
    }

    private record CategorySeed(
            String name,
            Category.CategoryType type,
            String color,
            String icon,
            boolean isDefault
    ) {
    }

    private record DemoUserDefinition(
            String username,
            String email,
            String password,
            String firstName,
            String lastName
    ) {
    }
}
