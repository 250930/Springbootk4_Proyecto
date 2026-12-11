/*
 * Panel principal: revisa la sesion, arma el menu segun el rol y cambia de seccion con el #hash.
 */
if (!Sesion.vigente()) {
    Sesion.cerrar();
    window.location.replace("index.html");
}

const usuario = Sesion.usuario() || {};
const esAdmin = Sesion.esAdmin();
const main = document.getElementById("contenido");

// Mensaje de exito que se muestra despues de volver a pintar una seccion
let aviso = null;
function tomarAviso() {
    const html = aviso ? alertaHtml(aviso, "exito") : "";
    aviso = null;
    return html;
}

document.getElementById("usuario-nombre").textContent = usuario.username || "";
document.getElementById("usuario-rol").innerHTML = etiqueta(usuario.rol || "");
document.querySelectorAll(".solo-admin").forEach(el => el.hidden = !esAdmin);
document.getElementById("btn-salir").addEventListener("click", () => {
    Sesion.cerrar();
    window.location.href = "index.html";
});

const secciones = {
    inicio: seccionInicio,
    bodegas: seccionBodegas,
    productos: seccionProductos,
    inventario: seccionInventario,
    movimientos: seccionMovimientos,
    auditorias: seccionAuditorias,
    reportes: seccionReportes
};
const soloAdmin = ["auditorias", "reportes"];

async function navegar() {
    let nombre = location.hash.slice(1) || "inicio";
    if (!secciones[nombre] || (soloAdmin.includes(nombre) && !esAdmin)) nombre = "inicio";

    document.querySelectorAll(".menu a").forEach(a =>
        a.classList.toggle("activo", a.dataset.seccion === nombre));
    main.onclick = null;
    main.innerHTML = '<p class="vacio">Cargando...</p>';
    try {
        await secciones[nombre]();
    } catch (error) {
        main.innerHTML = alertaHtml(error);
    }
}

// Vuelve a pintar la seccion actual (despues de crear, editar o eliminar)
function recargar(mensajeExito) {
    aviso = mensajeExito || null;
    return navegar();
}

window.addEventListener("hashchange", navegar);
navegar();
