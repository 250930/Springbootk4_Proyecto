/*
 * Sesion (token JWT en localStorage) y funcion api() para llamar al backend.
 */
const Sesion = {
    guardar(auth) {
        localStorage.setItem("lt_token", auth.token);
        localStorage.setItem("lt_usuario", JSON.stringify({ username: auth.username, rol: auth.rol }));
    },
    token() {
        return localStorage.getItem("lt_token");
    },
    usuario() {
        try {
            return JSON.parse(localStorage.getItem("lt_usuario"));
        } catch {
            return null;
        }
    },
    esAdmin() {
        return this.usuario()?.rol === "ADMIN";
    },
    cerrar() {
        localStorage.removeItem("lt_token");
        localStorage.removeItem("lt_usuario");
    },
    // true si hay token y todavia no vence (lee el campo "exp" del JWT)
    vigente() {
        const token = this.token();
        if (!token || !this.usuario()) return false;
        try {
            const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
            const datos = JSON.parse(atob(base64));
            return !datos.exp || datos.exp * 1000 > Date.now();
        } catch {
            return false;
        }
    }
};

// Error con el formato ErrorResponse del backend (status, message, errors)
class ApiError extends Error {
    constructor(status, message, errores) {
        super(message);
        this.status = status;
        this.errores = errores || null;
    }
}

/*
 * Llama al backend y devuelve el JSON de la respuesta.
 *   api("/bodegas")
 *   api("/bodegas", { method: "POST", body: { nombre: "..." } })
 */
async function api(ruta, { method = "GET", body } = {}) {
    const headers = {};
    if (body !== undefined) headers["Content-Type"] = "application/json";
    const token = Sesion.token();
    if (token) headers["Authorization"] = "Bearer " + token;

    let respuesta;
    try {
        respuesta = await fetch(API_URL + ruta, {
            method,
            headers,
            body: body !== undefined ? JSON.stringify(body) : undefined
        });
    } catch {
        throw new ApiError(0, "No se pudo conectar con el servidor. Revisa que el backend este encendido en " + API_URL);
    }

    if (respuesta.status === 204) return null;

    const texto = await respuesta.text();
    let datos = null;
    if (texto) {
        try {
            datos = JSON.parse(texto);
        } catch {
            datos = texto;
        }
    }

    if (!respuesta.ok) {
        // Token vencido o invalido: se cierra la sesion y se vuelve al login
        if (respuesta.status === 401 && token && !ruta.startsWith("/auth/")) {
            Sesion.cerrar();
            window.location.href = "index.html?sesion=expirada";
        }
        const mensaje = (datos && datos.message) || "Error " + respuesta.status;
        throw new ApiError(respuesta.status, mensaje, datos && datos.errors);
    }
    return datos;
}
