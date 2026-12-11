/*
 * Inicio: productos con stock bajo (< 10) y ultimos movimientos.
 */
async function seccionInicio() {
    const [stockBajo, movimientos] = await Promise.all([
        api("/productos/stock-bajo?umbral=10"),
        api("/movimientos")
    ]);

    main.innerHTML = `
        <h1>Bienvenido, ${esc(usuario.username)}</h1>
        <p class="subtitulo">Resumen rápido de la operación.</p>
        <div class="tarjetas">
            <div class="tarjeta"><span>Productos con stock bajo (&lt; 10)</span><strong>${stockBajo.length}</strong></div>
            <div class="tarjeta"><span>Movimientos registrados</span><strong>${movimientos.length}</strong></div>
        </div>
        <section class="panel">
            <h2>Productos con stock bajo</h2>
            ${tablaHtml(columnasProducto, stockBajo)}
        </section>
        <section class="panel">
            <h2>Últimos movimientos</h2>
            ${tablaHtml(columnasMovimiento, movimientos.slice(0, 5))}
        </section>`;
}
