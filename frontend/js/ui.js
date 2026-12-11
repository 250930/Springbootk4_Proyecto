/*
 * Funciones de ayuda para pintar la interfaz.
 */

// Escapa texto para meterlo en HTML sin riesgo (evita inyeccion de HTML/JS)
function esc(valor) {
    return String(valor ?? "").replace(/[&<>"']/g, c => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
}

function formatoFecha(iso) {
    if (!iso) return "";
    const fecha = new Date(iso);
    return isNaN(fecha) ? esc(iso) : fecha.toLocaleString("es-CO");
}

function formatoMoneda(valor) {
    return Number(valor).toLocaleString("es-CO", {
        style: "currency", currency: "COP", minimumFractionDigits: 0, maximumFractionDigits: 2
    });
}

function formatoNumero(valor) {
    return Number(valor ?? 0).toLocaleString("es-CO");
}

// Alerta de error o exito. Si el error trae "errors" (validaciones), se listan.
function alertaHtml(mensajeOError, tipo = "error") {
    const esError = mensajeOError instanceof Error;
    const texto = esError ? mensajeOError.message : mensajeOError;
    const errores = esError ? mensajeOError.errores : null;
    const lista = errores
        ? "<ul>" + Object.entries(errores).map(([campo, msg]) =>
            `<li><b>${esc(campo)}</b>: ${esc(msg)}</li>`).join("") + "</ul>"
        : "";
    return `<div class="alerta alerta-${tipo}">${esc(texto)}${lista}</div>`;
}

function mostrarAlerta(contenedor, mensajeOError, tipo = "error") {
    contenedor.innerHTML = alertaHtml(mensajeOError, tipo);
    contenedor.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

/*
 * Tabla generica.
 * columnas: [{ titulo, valor: item => html (ya escapado), clase }]
 * acciones: item => html de botones (opcional)
 */
function tablaHtml(columnas, items, acciones) {
    if (!items || !items.length) return '<p class="vacio">No hay registros.</p>';
    const cabecera = columnas.map(c => `<th class="${c.clase || ""}">${c.titulo}</th>`).join("")
        + (acciones ? "<th></th>" : "");
    const filas = items.map(item => "<tr>"
        + columnas.map(c => `<td class="${c.clase || ""}">${c.valor(item)}</td>`).join("")
        + (acciones ? `<td class="acciones-fila">${acciones(item)}</td>` : "")
        + "</tr>").join("");
    return `<div class="tabla-scroll"><table><thead><tr>${cabecera}</tr></thead><tbody>${filas}</tbody></table></div>`;
}

function etiqueta(texto) {
    return `<span class="etiqueta etiqueta-${esc(texto)}">${esc(texto)}</span>`;
}

function barraHtml(porcentaje) {
    const ancho = Math.max(0, Math.min(100, Number(porcentaje) || 0));
    return `<div class="barra" title="${ancho}%"><div style="width:${ancho}%"></div></div>`;
}

// Deshabilita el boton mientras se espera la respuesta
async function conBoton(boton, accion) {
    boton.disabled = true;
    try {
        return await accion();
    } finally {
        boton.disabled = false;
    }
}
