/*
 * Auditoria (solo ADMIN): cambios registrados automaticamente por el backend.
 * Filtros por usuario, tipo de operacion o entidad.
 */
async function seccionAuditorias() {
    const auditorias = await api("/auditorias");

    main.innerHTML = `
        <h1>Auditoría</h1>
        <p class="subtitulo">Cada INSERT, UPDATE y DELETE queda registrado con su usuario, fecha y valores.</p>
        <div id="msg"></div>
        <section class="panel">
            <form id="form-filtro" class="form-grid">
                <label>Filtrar por
                    <select name="criterio">
                        <option value="">Sin filtro</option>
                        <option value="usuario">Usuario</option>
                        <option value="operacion">Tipo de operación</option>
                        <option value="entidad">Entidad</option>
                    </select>
                </label>
                <label data-criterio="usuario" hidden>Usuario <input name="usuario" placeholder="admin"></label>
                <label data-criterio="operacion" hidden>Operación
                    <select name="operacion"><option>INSERT</option><option>UPDATE</option><option>DELETE</option></select>
                </label>
                <label data-criterio="entidad" hidden>Entidad
                    <select name="entidad">
                        <option>Bodega</option><option>Producto</option><option>Movimiento</option>
                        <option>Inventario</option><option>Usuario</option>
                    </select>
                </label>
                <label data-criterio="entidad" hidden>Id (opcional) <input name="entidadId" type="number" min="1"></label>
                <div class="acciones"><button type="submit" class="btn">Buscar</button></div>
            </form>
        </section>
        <section class="panel"><div id="tabla"></div></section>`;

    const filtro = document.getElementById("form-filtro");
    const tabla = document.getElementById("tabla");
    const msg = document.getElementById("msg");

    const pintar = lista => tabla.innerHTML = tablaHtml([
        { titulo: "Id", valor: a => a.id },
        { titulo: "Fecha y hora", valor: a => formatoFecha(a.fechaHora) },
        { titulo: "Operación", valor: a => etiqueta(a.tipoOperacion) },
        { titulo: "Usuario", valor: a => esc(a.usuario) },
        { titulo: "Entidad", valor: a => `${esc(a.entidad)} #${esc(a.entidadId)}` },
        { titulo: "Valores", valor: cambiosHtml }
    ], lista);
    pintar(auditorias);

    filtro.criterio.addEventListener("change", () => {
        filtro.querySelectorAll("[data-criterio]").forEach(el =>
            el.hidden = el.dataset.criterio !== filtro.criterio.value);
    });

    filtro.addEventListener("submit", async (e) => {
        e.preventDefault();
        const d = Object.fromEntries(new FormData(filtro));
        let ruta = "/auditorias";
        if (d.criterio === "usuario") {
            if (!d.usuario.trim()) return mostrarAlerta(msg, "Escribe el usuario a buscar.");
            ruta = `/auditorias/usuario/${encodeURIComponent(d.usuario.trim())}`;
        } else if (d.criterio === "operacion") {
            ruta = `/auditorias/operacion/${d.operacion}`;
        } else if (d.criterio === "entidad") {
            ruta = `/auditorias/entidad/${d.entidad}` + (d.entidadId ? `?entidadId=${d.entidadId}` : "");
        }
        try {
            pintar(await api(ruta));
            msg.innerHTML = "";
        } catch (error) {
            mostrarAlerta(msg, error);
        }
    });
}

// Tabla pequeña campo | anterior | nuevo, resaltando lo que cambio
function cambiosHtml(a) {
    const antes = a.valoresAnteriores || {};
    const despues = a.valoresNuevos || {};
    const campos = [...new Set([...Object.keys(antes), ...Object.keys(despues)])];
    if (!campos.length) return "—";
    const texto = v => v === undefined ? "" : esc(typeof v === "object" ? JSON.stringify(v) : v);
    const filas = campos.map(c => {
        const cambio = JSON.stringify(antes[c]) !== JSON.stringify(despues[c]);
        return `<tr class="${cambio && a.tipoOperacion === "UPDATE" ? "cambiado" : ""}">
            <td>${esc(c)}</td><td>${texto(antes[c])}</td><td>${texto(despues[c])}</td></tr>`;
    }).join("");
    return `<details><summary>Ver</summary>
        <table class="cambios"><thead><tr><th>Campo</th><th>Anterior</th><th>Nuevo</th></tr></thead>
        <tbody>${filas}</tbody></table></details>`;
}
