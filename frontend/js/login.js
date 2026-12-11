/*
 * Pantalla de login y registro.
 */
const formLogin = document.getElementById("form-login");
const formRegistro = document.getElementById("form-registro");
const tabLogin = document.getElementById("tab-login");
const tabRegistro = document.getElementById("tab-registro");
const mensaje = document.getElementById("mensaje");

// Si ya hay una sesion vigente se entra directo al panel
if (Sesion.vigente()) {
    window.location.replace("panel.html");
}

if (new URLSearchParams(location.search).get("sesion") === "expirada") {
    mostrarAlerta(mensaje, "Tu sesión expiró. Vuelve a iniciar sesión.");
}

function mostrarPestana(login) {
    formLogin.hidden = !login;
    formRegistro.hidden = login;
    tabLogin.classList.toggle("activa", login);
    tabRegistro.classList.toggle("activa", !login);
    mensaje.innerHTML = "";
}

tabLogin.addEventListener("click", () => mostrarPestana(true));
tabRegistro.addEventListener("click", () => mostrarPestana(false));

formLogin.addEventListener("submit", async (e) => {
    e.preventDefault();
    const datos = Object.fromEntries(new FormData(formLogin));
    try {
        const auth = await conBoton(formLogin.querySelector("button"),
            () => api("/auth/login", { method: "POST", body: datos }));
        Sesion.guardar(auth);
        window.location.href = "panel.html";
    } catch (error) {
        mostrarAlerta(mensaje, error);
    }
});

formRegistro.addEventListener("submit", async (e) => {
    e.preventDefault();
    const datos = Object.fromEntries(new FormData(formRegistro));
    try {
        const usuario = await conBoton(formRegistro.querySelector("button"),
            () => api("/auth/register", { method: "POST", body: datos }));
        formRegistro.reset();
        mostrarPestana(true);
        formLogin.username.value = usuario.username;
        mostrarAlerta(mensaje, `Cuenta "${usuario.username}" creada. Ahora inicia sesión.`, "exito");
    } catch (error) {
        mostrarAlerta(mensaje, error);
    }
});
