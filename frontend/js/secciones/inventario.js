/*
 * Inventario: stock de cada producto en cada bodega (solo lectura).
 */
async function seccionInventario() {
    const bodegas = await api("/bodegas");

    main.innerHTML = `
        <h1>Inventario</h1>
        <p class="subtitulo">El inventario cambia solo al registrar movimientos.</p>
        <section class="panel">
            <label style="max-width:320px">Bodega
                <select id="inv-bodega">
                    <option value="">Todas las bodegas</option>
                    ${bodegas.map(b => `<option value="${b.id}">${esc(b.nombre)}</option>`).join("")}
                </select>
            </label>
        </section>
        <div id="msg"></div>
        <div id="inv-resumen"></div>
        <section class="panel"><div id="tabla"></div></section>`;

    const select = document.getElementById("inv-bodega");
    const resumen = document.getElementById("inv-resumen");
    const tabla = document.getElementById("tabla");
    const msg = document.getElementById("msg");

    const columnas = [
        { titulo: "Producto", valor: i => esc(i.producto) },
        { titulo: "Categoría", valor: i => esc(i.categoria) },
        { titulo: "Cantidad", valor: i => formatoNumero(i.cantidad), clase: "numero" }
    ];

    async function cargar() {
        msg.innerHTML = "";
        try {
            if (!select.value) {
                resumen.innerHTML = "";
                const items = await api("/inventario");
                tabla.innerHTML = tablaHtml([{ titulo: "Bodega", valor: i => esc(i.bodega?.nombre) }, ...columnas], items);
            } else {
                const r = await api(`/inventario/bodega/${select.value}`);
                const porcentaje = r.capacidad ? (r.unidadesOcupadas * 100 / r.capacidad).toFixed(2) : 0;
                resumen.innerHTML = `
                    <div class="tarjetas">
                        <div class="tarjeta"><span>Capacidad</span><strong>${formatoNumero(r.capacidad)}</strong></div>
                        <div class="tarjeta"><span>Unidades ocupadas</span><strong>${formatoNumero(r.unidadesOcupadas)}</strong></div>
                        <div class="tarjeta"><span>Unidades disponibles</span><strong>${formatoNumero(r.unidadesDisponibles)}</strong></div>
                        <div class="tarjeta"><span>Ocupación ${porcentaje}%</span>${barraHtml(porcentaje)}</div>
                    </div>`;
                tabla.innerHTML = tablaHtml(columnas, r.productos);
            }
        } catch (error) {
            mostrarAlerta(msg, error);
        }
    }

    select.addEventListener("change", cargar);
    await cargar();
}
