const HOST = window.location.hostname || "localhost";
const AUTH_URL = `http://${HOST}:8081`;
const FINANCE_URL = `http://${HOST}:8082`;
const REPORT_URL = `http://${HOST}:8083`;

const tokenState = document.querySelector("#tokenState");
const currentUserState = document.querySelector("#currentUserState");
const toast = document.querySelector("#toast");
const reportOutput = document.querySelector("#reportOutput");
const groupsOutput = document.querySelector("#groupsOutput");
const categoriesOutput = document.querySelector("#categoriesOutput");
const categoryGroupSelect = document.querySelector("#categoryGroupSelect");
const transactionGroupSelect = document.querySelector("#transactionGroupSelect");
const transactionGroupInput = document.querySelector("#transactionGroupInput");
const transactionCategorySelect = document.querySelector("#transactionCategorySelect");
const reportGroupSelect = document.querySelector("#reportGroupSelect");
const reportScopeHint = document.querySelector("#reportScopeHint");

let currentReportFilter = new URLSearchParams();
let lastReport = null;
let cachedGroups = [];
let cachedCategories = [];

document.querySelector("#authDocs").href = `${AUTH_URL}/swagger-ui.html`;
document.querySelector("#financeDocs").href = `${FINANCE_URL}/swagger-ui.html`;
document.querySelector("#reportDocs").href = `${REPORT_URL}/swagger-ui.html`;

function token() {
    return localStorage.getItem("financeToken") || "";
}

function setToken(value) {
    localStorage.setItem("financeToken", value);
    renderTokenState();
}

function setCurrentUser(user) {
    if (user) {
        localStorage.setItem("financeUser", JSON.stringify(user));
    } else {
        localStorage.removeItem("financeUser");
    }
    renderCurrentUser();
}

function renderTokenState() {
    const hasToken = Boolean(token());
    tokenState.textContent = hasToken ? "токен сохранен" : "токена нет";
    tokenState.classList.toggle("ok", hasToken);
}

function renderCurrentUser() {
    const user = currentUser();
    currentUserState.textContent = user ? `ваш ID: ${user.id}` : "пользователь не выбран";
    currentUserState.classList.toggle("ok", Boolean(user));
}

function currentUser() {
    try {
        return JSON.parse(localStorage.getItem("financeUser") || "null");
    } catch (error) {
        localStorage.removeItem("financeUser");
        return null;
    }
}

function notify(message) {
    toast.textContent = localizeMessage(message);
    toast.hidden = false;
    window.setTimeout(() => {
        toast.hidden = true;
    }, 3200);
}

function localizeMessage(message) {
    const messages = {
        "Finance service is unavailable or returned an error": "Не удалось собрать отчет. Проверьте, что сервис финансов запущен и что есть доступ к выбранной группе",
        "Invalid input data": "Проверьте данные в форме",
        "Personal report can include only current user": "Личный отчет можно собрать только по текущему пользователю",
        "Group category can be used only inside its group": "Групповую категорию можно использовать только в ее группе",
        "Personal category can be used only for personal transaction": "Личную категорию можно использовать только в личной операции",
        "Transaction type must match category type": "Тип операции должен совпадать с типом категории",
        "User is not a member of this group": "Пользователь не состоит в выбранной группе",
        "No access to group": "Нет доступа к выбранной группе",
        "Access is denied": "Нет доступа",
        "Forbidden": "Нет доступа",
        "Unauthorized": "Сначала войдите в систему"
    };
    return messages[message] || message;
}

function formJson(form) {
    const data = new FormData(form);
    const payload = {};
    for (const [key, value] of data.entries()) {
        if (value === "") {
            continue;
        }
        payload[key] = numericField(key) ? Number(value) : value;
    }
    return payload;
}

function numericField(name) {
    return ["amount", "groupId", "categoryId"].includes(name);
}

function authHeaders() {
    return {
        "Content-Type": "application/json",
        "Authorization": `Bearer ${token()}`
    };
}

function bearerHeaders() {
    return {
        "Authorization": `Bearer ${token()}`
    };
}

async function request(url, options = {}) {
    const response = await fetch(url, options);
    const contentType = response.headers.get("content-type") || "";
    const body = contentType.includes("application/json") ? await response.json() : await response.text();

    if (!response.ok) {
        const message = body && body.message ? body.message : `Ошибка запроса: ${response.status}`;
        throw new Error(message);
    }
    return body;
}

function bindJsonForm(selector, handler) {
    document.querySelector(selector).addEventListener("submit", async event => {
        event.preventDefault();
        try {
            await handler(event.currentTarget);
        } catch (error) {
            notify(error.message);
        }
    });
}

bindJsonForm("#registerForm", async form => {
    const response = await request(`${AUTH_URL}/api/auth/register`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(formJson(form))
    });
    setToken(response.token);
    setCurrentUser(response.user);
    notify("Пользователь создан, токен сохранен");
    await refreshLists();
});

bindJsonForm("#loginForm", async form => {
    const response = await request(`${AUTH_URL}/api/auth/login`, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(formJson(form))
    });
    setToken(response.token);
    setCurrentUser(response.user);
    notify("Вход выполнен, токен сохранен");
    await refreshLists();
});

bindJsonForm("#groupForm", async form => {
    await request(`${FINANCE_URL}/api/groups`, {
        method: "POST",
        headers: authHeaders(),
        body: JSON.stringify(formJson(form))
    });
    notify("Группа создана");
    await refreshLists();
});

bindJsonForm("#categoryForm", async form => {
    await request(`${FINANCE_URL}/api/categories`, {
        method: "POST",
        headers: authHeaders(),
        body: JSON.stringify(formJson(form))
    });
    notify("Категория создана");
    await refreshLists();
});

bindJsonForm("#transactionForm", async form => {
    syncTransactionFieldsWithCategory();
    const transaction = await request(`${FINANCE_URL}/api/transactions`, {
        method: "POST",
        headers: authHeaders(),
        body: JSON.stringify(formJson(form))
    });
    rememberTransaction(transaction);
    notify("Операция сохранена");
    focusReportOnTransaction(form);
    await buildCurrentReport();
});

bindJsonForm("#reportForm", async form => {
    validateReportForm(form);
    await buildCurrentReport();
});

document.querySelector("#clearToken").addEventListener("click", () => {
    localStorage.removeItem("financeToken");
    setCurrentUser(null);
    renderTokenState();
    notify("Токен очищен");
});

document.querySelector("#refreshLists").addEventListener("click", async () => {
    try {
        await refreshLists();
    } catch (error) {
        notify(error.message);
    }
});

document.querySelector("#exportCsv").addEventListener("click", async () => {
    try {
        if (!lastReport) {
            await buildCurrentReport();
        }
        let blob = null;
        try {
            const response = await fetch(`${REPORT_URL}/api/reports/export?${currentReportFilter}`, {
                headers: bearerHeaders()
            });
            if (response.ok) {
                blob = await response.blob();
            }
        } catch (error) {
            // If the report service is busy, download the report already shown on the page.
        }
        downloadBlob(blob || new Blob([reportCsv(lastReport)], {type: "text/csv;charset=utf-8"}), "finance-report.csv");
    } catch (error) {
        notify(error.message);
    }
});

function downloadBlob(blob, fileName) {
    const link = document.createElement("a");
    link.href = URL.createObjectURL(blob);
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(link.href);
}

async function refreshLists() {
    const [groups, categories] = await Promise.all([
        request(`${FINANCE_URL}/api/groups`, {headers: bearerHeaders()}),
        request(`${FINANCE_URL}/api/categories`, {headers: bearerHeaders()})
    ]);
    localStorage.setItem("financeGroups", JSON.stringify(groups));
    localStorage.setItem("financeCategories", JSON.stringify(categories));
    renderLists(groups, categories);
    await refreshTransactions();
}

function renderLists(groups, categories) {
    cachedGroups = groups;
    cachedCategories = categories;
    groupsOutput.textContent = JSON.stringify(localizeValue(groups), null, 2);
    categoriesOutput.textContent = JSON.stringify(localizeValue(categories), null, 2);
    renderFormOptions();
}

function showCachedLists() {
    const groups = JSON.parse(localStorage.getItem("financeGroups") || "[]");
    const categories = JSON.parse(localStorage.getItem("financeCategories") || "[]");
    renderLists(groups, categories);
}

async function refreshTransactions() {
    try {
        const transactions = await request(`${FINANCE_URL}/api/transactions/visible-report`, {headers: bearerHeaders()});
        storeTransactions(transactions);
    } catch (error) {
        // Keep the last cached operations if the finance service is temporarily unavailable.
    }
}

function reportParams(form) {
    const params = new URLSearchParams();
    const fromDate = form.elements.fromDate.value;
    const toDate = form.elements.toDate.value;
    const groupId = reportGroupSelect.value;
    if (fromDate) {
        params.set("fromDate", fromDate);
    }
    if (toDate) {
        params.set("toDate", toDate);
    }
    if (groupId) {
        params.set("groupId", groupId);
    }
    return params;
}

function validateReportForm(form) {
    const groupId = form.elements.groupId.value.trim();
    if (groupId && !cachedGroups.some(group => String(group.id) === groupId)) {
        throw new Error("Выбранная группа не найдена в вашем списке групп");
    }
}

async function buildCurrentReport() {
    const form = document.querySelector("#reportForm");
    validateReportForm(form);
    currentReportFilter = reportParams(form);
    try {
        lastReport = await request(`${REPORT_URL}/api/reports/summary?${currentReportFilter}`, {
            headers: bearerHeaders()
        });
        storeTransactions(lastReport.transactions || []);
    } catch (error) {
        await refreshTransactions();
        lastReport = buildReportFromTransactions(reportTransactions(form), form);
    }
    renderReport(lastReport);
}

function rememberTransaction(transaction) {
    const items = savedTransactions().filter(item => item.id !== transaction.id);
    items.push(transaction);
    storeTransactions(items);
}

function storeTransactions(transactions) {
    const unique = new Map();
    transactions.forEach(item => unique.set(item.id, item));
    localStorage.setItem("financeTransactions", JSON.stringify([...unique.values()]));
}

function savedTransactions() {
    try {
        return JSON.parse(localStorage.getItem("financeTransactions") || "[]");
    } catch (error) {
        localStorage.removeItem("financeTransactions");
        return [];
    }
}

function reportTransactions(form) {
    const fromDate = form.elements.fromDate.value;
    const toDate = form.elements.toDate.value;
    const groupId = reportGroupSelect.value;
    return savedTransactions().filter(item => {
        if (fromDate && item.date < fromDate) {
            return false;
        }
        if (toDate && item.date > toDate) {
            return false;
        }
        if (groupId) {
            return String(item.groupId || "") === groupId;
        }
        return !item.groupId;
    });
}

function renderFormOptions() {
    fillGroupSelect(categoryGroupSelect, "Личная категория");
    fillGroupSelect(transactionGroupSelect, "Личная операция");
    fillGroupSelect(reportGroupSelect, "Личный отчет");
    fillCategorySelect();
    renderReportScopeHint();
    syncTransactionFieldsWithCategory();
}

function fillGroupSelect(select, emptyText) {
    const selected = select.value;
    select.innerHTML = "";
    select.append(new Option(emptyText, ""));
    cachedGroups.forEach(group => {
        select.append(new Option(`${group.name} (id ${group.id})`, group.id));
    });
    keepSelectedValue(select, selected);
}

function fillCategorySelect() {
    const selected = transactionCategorySelect.value;
    transactionCategorySelect.innerHTML = "";
    if (cachedCategories.length === 0) {
        transactionCategorySelect.append(new Option("Сначала создайте категорию", ""));
        return;
    }
    transactionCategorySelect.append(new Option("Выберите категорию", ""));
    cachedCategories.forEach(category => {
        const type = category.type === "INCOME" ? "Доход" : "Расход";
        const scope = category.groupId ? `группа ${category.groupId}` : "личная";
        const option = new Option(`${category.name} - ${type}, ${scope}`, category.id);
        option.dataset.type = category.type;
        option.dataset.groupId = category.groupId || "";
        transactionCategorySelect.append(option);
    });
    keepSelectedValue(transactionCategorySelect, selected);
}

function renderReportScopeHint() {
    reportScopeHint.value = reportGroupSelect.value
            ? "Отчет по всей выбранной группе"
            : "Личный отчет текущего пользователя";
}

function keepSelectedValue(select, value) {
    if ([...select.options].some(option => option.value === value)) {
        select.value = value;
    }
}

transactionCategorySelect.addEventListener("change", () => {
    syncTransactionFieldsWithCategory();
});

reportGroupSelect.addEventListener("change", () => {
    renderReportScopeHint();
});

function syncTransactionFieldsWithCategory() {
    const option = transactionCategorySelect.selectedOptions[0];
    if (!option || !option.value) {
        transactionGroupInput.value = "";
        transactionGroupSelect.value = "";
        return;
    }
    const type = option.dataset.type;
    const groupId = option.dataset.groupId;
    if (type) {
        document.querySelector("#transactionForm [name='type']").value = type;
    }
    transactionGroupInput.value = groupId || "";
    transactionGroupSelect.value = groupId || "";
}

function focusReportOnTransaction(form) {
    const reportForm = document.querySelector("#reportForm");
    reportGroupSelect.value = transactionGroupInput.value || "";
    renderReportScopeHint();

    const transactionDate = form.elements.date.value;
    if (transactionDate) {
        reportForm.elements.fromDate.value = transactionDate;
        reportForm.elements.toDate.value = transactionDate;
    }
}

async function loadCurrentUser() {
    const user = await request(`${AUTH_URL}/api/auth/me`, {
        headers: {"Authorization": `Bearer ${token()}`}
    });
    setCurrentUser(user);
}

function renderReport(report) {
    document.querySelector("#income").textContent = report.income;
    document.querySelector("#expense").textContent = report.expense;
    document.querySelector("#balance").textContent = report.balance;
    reportOutput.textContent = JSON.stringify(localizeValue(report), null, 2);
}

function buildReportFromTransactions(transactions, form) {
    const income = moneySum(transactions, "INCOME");
    const expense = moneySum(transactions, "EXPENSE");
    return {
        fromDate: form.elements.fromDate.value || null,
        toDate: form.elements.toDate.value || null,
        income,
        expense,
        balance: roundMoney(income - expense),
        byCategory: groupReport(transactions, item => item.categoryName || "Без категории"),
        byMember: groupReport(transactions, item => `Пользователь ${item.userId}`),
        transactions
    };
}

function moneySum(transactions, type) {
    return roundMoney(transactions
            .filter(item => item.type === type)
            .reduce((sum, item) => sum + Number(item.amount || 0), 0));
}

function groupReport(transactions, nameOf) {
    const groups = new Map();
    transactions.forEach(item => {
        const name = nameOf(item);
        const current = groups.get(name) || {name, income: 0, expense: 0, balance: 0};
        if (item.type === "INCOME") {
            current.income = roundMoney(current.income + Number(item.amount || 0));
        }
        if (item.type === "EXPENSE") {
            current.expense = roundMoney(current.expense + Number(item.amount || 0));
        }
        current.balance = roundMoney(current.income - current.expense);
        groups.set(name, current);
    });
    return [...groups.values()].sort((left, right) => left.name.localeCompare(right.name));
}

function roundMoney(value) {
    return Math.round((value + Number.EPSILON) * 100) / 100;
}

function reportCsv(report) {
    const rows = ["id,date,type,amount,category,userId,groupId,description"];
    report.transactions.forEach(item => {
        rows.push([
            item.id,
            item.date,
            item.type,
            item.amount,
            csvCell(item.categoryName),
            item.userId,
            item.groupId || "",
            csvCell(item.description || "")
        ].join(","));
    });
    return rows.join("\n");
}

function csvCell(value) {
    return `"${String(value).replaceAll('"', '""')}"`;
}

function localizeValue(value) {
    if (Array.isArray(value)) {
        return value.map(localizeValue);
    }
    if (!value || typeof value !== "object") {
        return localizePrimitive(value);
    }

    const result = {};
    for (const [key, item] of Object.entries(value)) {
        result[localizeKey(key)] = localizeValue(item);
    }
    return result;
}

function localizePrimitive(value) {
    if (value === "EXPENSE") {
        return "Расход";
    }
    if (value === "INCOME") {
        return "Доход";
    }
    if (value === "OWNER") {
        return "Владелец";
    }
    if (value === "MEMBER") {
        return "Участник";
    }
    return value;
}

function localizeKey(key) {
    const names = {
        id: "id",
        name: "название",
        amount: "сумма",
        type: "тип",
        date: "дата",
        description: "описание",
        categoryId: "id категории",
        categoryName: "категория",
        groupId: "id группы",
        userId: "id пользователя",
        userIds: "id пользователей",
        ownerId: "id владельца",
        role: "роль",
        createdAt: "создано",
        updatedAt: "обновлено",
        fromDate: "дата с",
        toDate: "дата по",
        income: "доходы",
        expense: "расходы",
        balance: "баланс",
        byCategory: "по категориям",
        byMember: "по участникам",
        transactions: "операции"
    };
    return names[key] || key;
}

document.querySelector("[name='date']").valueAsDate = new Date();
renderTokenState();
renderCurrentUser();
showCachedLists();

if (token()) {
    loadCurrentUser().catch(() => setCurrentUser(null));
    refreshLists().catch(error => notify(error.message));
}
