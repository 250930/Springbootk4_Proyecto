/*
 * Reportes (solo ADMIN): GET /reportes/resumen?top=N
 * Stock total por bodega y productos mas movidos.
 */
async function seccionReportes(top = 5) {
    const r = await api(`/reportes/resumen?top=${top}`);
    const maxMovido = Math.max(1, ...r.productosMasMovidos.map(p => p.totalMovido));

    main.innerHTML = `
        <h1>Reportes</h1>
        <p class="subtitulo">Generado el ${formatoFecha(r.fechaGeneracion)}</p>
        <div id="msg"></div>
        <div class="tarjetas">
            <div class="tarjeta"><span>Bodegas</span><strong>${formatoNumero(r.totalBodegas)}</strong></div>
            <div class="tarjeta"><span>Productos</span><strong>${formatoNumero(r.totalProductos)}</strong></div>
            <div class="tarjeta"><span>Unidades en bodegas</span><strong>${formatoNumero(r.totalUnidades)}</strong></div>
            <div class="tarjeta"><span>Movimientos</span><strong>${formatoNumero(r.totalMovimientos)}</strong></div>
        </div>

        <section class="panel">
            <h2>Stock total por bodega</h2>
            ${tablaHtml([
                { titulo: "Bodega", valor: b => esc(b.bodega) },
                { titulo: "Capacidad", valor: b => formatoNumero(b.capacidad), clase: "numero" },
                { titulo: "Stock total", valor: b => formatoNumero(b.stockTotal), clase: "numero" },
                { titulo: "Ocupación", valor: b => `${b.porcentajeOcupacion}% ${barraHtml(b.porcentajeOcupacion)}` }
            ], r.stockPorBodega)}
        </section>

        <section class="panel">
            <h2>Productos más movidos</h2>
            <form id="form-top" class="form-grid" style="margin-bottom:1rem">
                <label>Mostrar top <input name="top" type="number" min="1" max="50" value="${top}"></label>
                <div class="acciones"><button type="submit" class="btn">Actualizar</button></div>
            </form>
            ${tablaHtml([
                { titulo: "#", valor: p => r.productosMasMovidos.indexOf(p) + 1 },
                { titulo: "Producto", valor: p => esc(p.producto) },
                { titulo: "Unidades movidas", valor: p => formatoNumero(p.totalMovido), clase: "numero" },
                { titulo: "Movimientos", valor: p => formatoNumero(p.cantidadMovimientos), clase: "numero" },
                { titulo: "", valor: p => barraHtml(p.totalMovido * 100 / maxMovido) }
            ], r.productosMasMovidos)}
        </section>`;

    const formTop = document.getElementById("form-top");
    formTop.addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            await seccionReportes(formTop.top.value);
        } catch (error) {
            mostrarAlerta(document.getElementById("msg"), error);
        }
    });
}
