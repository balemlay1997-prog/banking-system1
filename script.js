let balance = 0;

function deposit() {
    const amount = getAmount();

    if (amount > 0) {
        balance += amount;
        updateBalance();
        clearAmount();
        showMessage("Deposit successful.", "success");
    } else {
        showMessage("Please enter a valid amount.", "error");
    }
}

function withdraw() {
    const amount = getAmount();

    if (amount <= 0) {
        showMessage("Please enter a valid amount.", "error");
        return;
    }

    if (amount <= balance) {
        balance -= amount;
        updateBalance();
        clearAmount();
        showMessage("Withdrawal successful.", "success");
    } else {
        showMessage("Insufficient balance.", "error");
    }
}

function getAmount() {
    return Number(document.getElementById("amount").value);
}

function updateBalance() {
    document.getElementById("balance").innerText = balance.toFixed(2);
}

function clearAmount() {
    document.getElementById("amount").value = "";
}

function showMessage(message, type) {
    const messageElement = document.getElementById("message");
    messageElement.innerText = message;
    messageElement.className = `message ${type}`;
}
