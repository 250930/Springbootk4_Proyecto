/*
 * Bodegas: listar (todos) y crear / editar / eliminar (solo ADMIN).
 */
async function seccionBodegas() {
    const bodegas = await api("/bodegas");

    main.innerHTML = `
        <h1>Bodegas</h1>
        <div id="msg">${tomarAviso()}</div>
        ${esAdmin ? `
        <section class="panel">
            <h2 id="form-titulo">Nueva bodega</h2>
            <form id="form-bodega" class="form-grid" novalidate>
                <label>Nombre <input name="nombre" maxlength="100" required></label>
                <label>Ubicación <input name="ubicacion" maxlength="150" required></label>
                <label>Capacidad (unidades) <input name="capacidad" type="number" min="1" required></label>
                <label>Encargado <input name="encargado" maxlength="100" required></label>
                <div class="acciones">
                    <button type="submit" class="btn btn-primario">Guardar</button>
                    <button type="button" id="btn-cancelar" class="btn" hidden>Cancelar</button>
                </div>
            </form>
        </section>` : ""}
        <section class="panel">
            ${tablaHtml([
                { titulo: "Id", valor: b => b.id },
                { titulo: "Nombre", valor: b => esc(b.nombre) },
                { titulo: "Ubicación", valor: b => esc(b.ubicacion) },
                { titulo: "Capacidad", valor: b => formatoNumero(b.capacidad), clase: "numero" },
                { titulo: "Encargado", valor: b => esc(b.encargado) }
            ], bodegas, esAdmin ? b => `
                <button class="btn btn-chico" data-editar="${b.id}">Editar</button>
                <button class="btn btn-chico btn-peligro" data-eliminar="${b.id}">Eliminar</button>` : null)}
        </section>`;

    if (esAdmin) activarCrud({
        form: document.getElementById("form-bodega"),
        items: bodegas,
        ruta: "/bodegas",
        nombre: "Bodega",
        femenino: true,
        aCuerpo: d => ({ nombre: d.nombre, ubicacion: d.ubicacion, capacidad: d.capacidad === "" ? null : Number(d.capacidad), encargado: d.encargado })
    });
}

/*
 * Conecta el formulario y los botones Editar / Eliminar de una tabla CRUD (se usa en bodegas y productos).
 */
function activarCrud({ form, items, ruta, nombre, femenino, aCuerpo }) {
    const nuevo = femenino ? "Nueva" : "Nuevo";
    const fin = femenino ? "a" : "o";
    const msg = document.getElementById("msg");
    const titulo = document.getElementById("form-titulo");
    const cancelar = document.getElementById("btn-cancelar");
    let editandoId = null;

    function limpiar() {
        editandoId = null;
        form.reset();
        titulo.textContent = `${nuevo} ${nombre.toLowerCase()}`;
        cancelar.hidden = true;
    }
    cancelar.addEventListener("click", limpiar);

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        const cuerpo = aCuerpo(Object.fromEntries(new FormData(form)));
        try {
            await conBoton(form.querySelector("button[type=submit]"), () => editandoId
                ? api(`${ruta}/${editandoId}`, { method: "PUT", body: cuerpo })
                : api(ruta, { method: "POST", body: cuerpo }));
            await recargar(`${nombre} ${editandoId ? "actualizad" : "cread"}${fin}.`);
        } catch (error) {
            mostrarAlerta(msg, error);
        }
    });

    // main.onclick (y no addEventListener) para no acumular manejadores al volver a pintar
    main.onclick = async (e) => {
        const editarId = e.target.dataset.editar;
        const eliminarId = e.target.dataset.eliminar;

        if (editarId) {
            const item = items.find(i => String(i.id) === editarId);
            Object.keys(item).forEach(campo => {
                if (form.elements[campo]) form.elements[campo].value = item[campo];
            });
            editandoId = item.id;
            titulo.textContent = `Editar ${nombre.toLowerCase()} #${item.id}`;
            cancelar.hidden = false;
            form.scrollIntoView({ behavior: "smooth" });
        }

        if (eliminarId) {
            const item = items.find(i => String(i.id) === eliminarId);
            if (!confirm(`¿Eliminar "${item.nombre}"? Esta acción no se puede deshacer.`)) return;
            try {
                await api(`${ruta}/${eliminarId}`, { method: "DELETE" });
                await recargar(`${nombre} eliminad${fin}.`);
            } catch (error) {
                mostrarAlerta(msg, error);
            }
        }
    };
}
