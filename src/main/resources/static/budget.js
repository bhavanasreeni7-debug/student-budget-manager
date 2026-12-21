
const BUDGET_API = "/api/budgets";

let editingBudgetId = null;

function getSelectedBudgetPeriod() {
    const now = new Date();

    return {
        month: Number(document.getElementById("budgetMonth").value),
        year: Number(document.getElementById("budgetYear").value)
    };
}

async function loadBudgets() {
    const period = getSelectedBudgetPeriod();
    const container = document.getElementById("budgetList");

    container.innerHTML = "<p>Loading budgets...</p>";

    try {
        const response = await fetch(
            `${BUDGET_API}?month=${period.month}&year=${period.year}`,
            { credentials: "same-origin" }
        );

        if (!response.ok) {
            throw new Error("Unable to load budgets.");
        }

        const budgets = await response.json();

        displayBudgets(budgets);

    } catch (error) {
        container.innerHTML = `<p>${error.message}</p>`;
    }
}

function displayBudgets(budgets) {
    const container = document.getElementById("budgetList");

    if (budgets.length === 0) {
        container.innerHTML = "<p>No budgets created for this month.</p>";
        return;
    }

    container.innerHTML = budgets.map(budget => {
        const percentage = Number(budget.percentageSpent);
        const safePercentage = Math.max(0, Math.min(percentage, 100));

        return `
            <div class="budget-card">
                <h3>${escapeBudgetText(budget.category)}</h3>

                <p>Monthly Limit: ${formatBudgetMoney(budget.monthlyLimit)}</p>
                <p>Spent: ${formatBudgetMoney(budget.spent)}</p>
                <p>Remaining: ${formatBudgetMoney(budget.remaining)}</p>
                <p>${percentage.toFixed(2)}% used</p>

                <div class="budget-progress">
                    <div class="budget-progress-fill"
                         style="width: ${safePercentage}%">
                    </div>
                </div>

                <p class="${budget.overBudget ? "budget-warning" : "budget-ok"}">
                    ${budget.overBudget
                        ? "Budget exceeded!"
                        : "Within budget"}
                </p>

                <button type="button"
                    onclick="editBudget(${budget.id},
                    '${encodeURIComponent(budget.category)}',
                    ${budget.monthlyLimit})">
                    Edit
                </button>

                <button type="button"
                    onclick="deleteBudget(${budget.id})">
                    Delete
                </button>
            </div>
        `;
    }).join("");
}

function escapeBudgetText(value) {
    const element = document.createElement("div");
    element.textContent = value ?? "";
    return element.innerHTML;
}

function formatBudgetMoney(value) {
    return "₹" + Number(value).toFixed(2);
}

async function saveBudget(event) {
    event.preventDefault();

    const period = getSelectedBudgetPeriod();

    const budget = {
        category: document.getElementById("budgetCategory").value.trim(),
        monthlyLimit: Number(document.getElementById("budgetLimit").value),
        month: period.month,
        year: period.year
    };

    if (!budget.category || !Number.isFinite(budget.monthlyLimit) ||
        budget.monthlyLimit <= 0) {
        alert("Enter a valid category and monthly limit.");
        return;
    }

    const url = editingBudgetId
        ? `${BUDGET_API}/${editingBudgetId}`
        : BUDGET_API;

    try {
        const response = await fetch(url, {
            method: editingBudgetId ? "PUT" : "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(budget)
        });

        if (!response.ok) {
            const message = await response.text();
            throw new Error(message || "Unable to save budget.");
        }

        alert(editingBudgetId
            ? "Budget updated successfully!"
            : "Budget created successfully!");

        resetBudgetForm();
        loadBudgets();

    } catch (error) {
        alert(error.message);
    }
}

function editBudget(id, category, limit) {
    editingBudgetId = id;

    document.getElementById("budgetCategory").value =
        decodeURIComponent(category);

    document.getElementById("budgetLimit").value = limit;

    document.getElementById("budgetSaveButton").textContent =
        "Update Budget";

    document.getElementById("budgetCancelButton").style.display =
        "inline-block";
}

function resetBudgetForm() {
    editingBudgetId = null;

    document.getElementById("budgetForm").reset();

    document.getElementById("budgetSaveButton").textContent =
        "Add Budget";

    document.getElementById("budgetCancelButton").style.display =
        "none";
}

async function deleteBudget(id) {
    if (!confirm("Are you sure you want to delete this budget?")) {
        return;
    }

    try {
        const response = await fetch(`${BUDGET_API}/${id}`, {
            method: "DELETE",
            credentials: "same-origin"
        });

        if (!response.ok) {
            throw new Error("Unable to delete budget.");
        }

        alert("Budget deleted successfully!");
        loadBudgets();

    } catch (error) {
        alert(error.message);
    }
}

document.addEventListener("DOMContentLoaded", function() {
    const now = new Date();

    const month = document.getElementById("budgetMonth");
    const year = document.getElementById("budgetYear");

    if (!month || !year) return;

    month.value = now.getMonth() + 1;
    year.value = now.getFullYear();

    document.getElementById("budgetForm")
        .addEventListener("submit", saveBudget);

    document.getElementById("budgetCancelButton")
        .addEventListener("click", resetBudgetForm);

    month.addEventListener("change", loadBudgets);
    year.addEventListener("change", loadBudgets);

    loadBudgets();
});
