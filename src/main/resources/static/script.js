
function showRegister() {
    const fullName = prompt("Enter your full name:");
    if (fullName === null) return;

    const email = prompt("Enter your email:");
    if (email === null) return;

    const password = prompt("Create a password (minimum 8 characters):");
    if (password === null) return;

    if (!fullName.trim() || !email.trim() || !password.trim()) {
        alert("Please fill in all fields.");
        return;
    }

    if (password.length < 8) {
        alert("Password must contain at least 8 characters.");
        return;
    }

    fetch("/api/users/register", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            fullName: fullName,
            email: email,
            password: password
        })
    })
    .then(async response => {
        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Registration failed.");
        }

        alert(data.message);
    })
    .catch(error => {
        alert(error.message || "Something went wrong.");
    });
}

function showLogin() {
    const email = prompt("Enter your registered email:");
    if (email === null) return;

    const password = prompt("Enter your password:");
    if (password === null) return;

    if (!email.trim() || !password.trim()) {
        alert("Please enter both email and password.");
        return;
    }

    const formData = new URLSearchParams();
    formData.append("email", email);
    formData.append("password", password);

    fetch("/api/users/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: formData.toString(),
        credentials: "same-origin"
    })
    .then(async response => {
        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Login failed.");
        }

        alert(data.message);
        window.location.href = "/dashboard.html";
    })
    .catch(error => {
        alert(error.message || "Login failed.");
    });
}
