
const API = "/api/users";

function createAuthStyles() {
    if (document.getElementById("authStyles")) return;

    const style = document.createElement("style");
    style.id = "authStyles";

    style.textContent = `
        .auth-overlay {
            position: fixed;
            inset: 0;
            background: rgba(0,0,0,0.7);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 9999;
            padding: 20px;
        }

        .auth-card {
            background: white;
            color: #222;
            width: 100%;
            max-width: 420px;
            padding: 30px;
            border-radius: 14px;
            position: relative;
            box-shadow: 0 10px 40px rgba(0,0,0,0.25);
        }

        .auth-card h2 {
            margin-bottom: 20px;
            text-align: center;
        }

        .auth-card input {
            width: 100%;
            padding: 12px;
            margin: 9px 0;
            border: 1px solid #ccc;
            border-radius: 7px;
            box-sizing: border-box;
        }

        .auth-card button {
            width: 100%;
            padding: 12px;
            margin-top: 12px;
            border: none;
            border-radius: 7px;
            background: #2563eb;
            color: white;
            cursor: pointer;
            font-weight: bold;
        }

        .auth-card button:disabled {
            opacity: 0.6;
            cursor: wait;
        }

        .auth-close {
            position: absolute;
            right: 15px;
            top: 10px;
            background: transparent !important;
            color: #333 !important;
            width: auto !important;
            font-size: 22px;
            padding: 5px !important;
        }

        .auth-switch {
            text-align: center;
            margin-top: 18px;
            font-size: 14px;
        }

        .auth-switch a {
            color: #2563eb;
            cursor: pointer;
        }

        .auth-message {
            margin-top: 12px;
            text-align: center;
            font-size: 14px;
        }
    `;

    document.head.appendChild(style);
}

function closeAuth() {
    document.getElementById("authOverlay")?.remove();
}

function showAuthForm(type) {
    createAuthStyles();
    closeAuth();

    const isLogin = type === "login";

    const overlay = document.createElement("div");
    overlay.id = "authOverlay";
    overlay.className = "auth-overlay";

    overlay.innerHTML = `
        <div class="auth-card">
            <button type="button" class="auth-close"
                onclick="closeAuth()">×</button>

            <h2>${isLogin ? "Welcome Back" : "Create Your Account"}</h2>

            <form id="authForm">
                ${isLogin ? "" : `
                    <input type="text" id="fullName"
                        placeholder="Full Name"
                        autocomplete="name" required>
                `}

                <input type="email" id="email"
                    placeholder="Email Address"
                    autocomplete="email" required>

                <input type="password" id="password"
                    placeholder="Password"
                    autocomplete="${isLogin ? "current-password" : "new-password"}"
                    required minlength="${isLogin ? 1 : 8}">

                <button type="submit" id="authSubmit">
                    ${isLogin ? "Login" : "Register"}
                </button>

                <p id="authMessage" class="auth-message"></p>
            </form>

            <div class="auth-switch">
                ${isLogin
                    ? `Don't have an account?
                       <a onclick="showRegister()">Register</a>`
                    : `Already registered?
                       <a onclick="showLogin()">Login</a>`
                }
            </div>
        </div>
    `;

    overlay.addEventListener("click", function(event) {
        if (event.target === overlay) closeAuth();
    });

    document.body.appendChild(overlay);

    document.getElementById("authForm")
        .addEventListener("submit", function(event) {
            event.preventDefault();

            if (isLogin) {
                loginUser();
            } else {
                registerUser();
            }
        });
}

function showLogin() {
    showAuthForm("login");
}

function showRegister() {
    showAuthForm("register");
}

async function getCsrfToken() {
    const response = await fetch(`${API}/csrf`, {
        method: "GET",
        credentials: "same-origin"
    });

    if (!response.ok) {
        throw new Error("Unable to obtain security token.");
    }

    const data = await response.json();
    return data.token;
}

async function registerUser() {
    const button = document.getElementById("authSubmit");
    const message = document.getElementById("authMessage");

    button.disabled = true;
    message.textContent = "Creating your account...";

    try {
        const response = await fetch(`${API}/register`, {
            method: "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                fullName: document.getElementById("fullName").value.trim(),
                email: document.getElementById("email").value.trim(),
                password: document.getElementById("password").value
            })
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Registration failed.");
        }

        alert("Registration successful! Please log in.");
        showLogin();

    } catch (error) {
        message.textContent = error.message;
        message.style.color = "red";
    } finally {
        if (document.getElementById("authSubmit")) {
            document.getElementById("authSubmit").disabled = false;
        }
    }
}

async function loginUser() {
    const button = document.getElementById("authSubmit");
    const message = document.getElementById("authMessage");

    button.disabled = true;
    message.textContent = "Logging in...";

    try {
        const token = await getCsrfToken();

        const response = await fetch(`${API}/login`, {
            method: "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json",
                "X-CSRF-TOKEN": token
            },
            body: JSON.stringify({
                email: document.getElementById("email").value.trim(),
                password: document.getElementById("password").value
            })
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || "Login failed.");
        }

        sessionStorage.setItem("loggedInEmail", data.email);

        message.style.color = "green";
        message.textContent = "Login successful!";

        window.location.href = "dashboard.html";

    } catch (error) {
        message.textContent = error.message;
        message.style.color = "red";
        button.disabled = false;
    }
}

async function logoutUser() {
    try {
        const token = await getCsrfToken();

        const response = await fetch(`${API}/logout`, {
            method: "POST",
            credentials: "same-origin",
            headers: {
                "X-CSRF-TOKEN": token
            }
        });

        if (!response.ok) {
            throw new Error("Logout failed.");
        }

        sessionStorage.removeItem("loggedInEmail");
        window.location.href = "index.html";

    } catch (error) {
        alert(error.message);
    }
}
