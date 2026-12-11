/*
 * Productos: listar, filtrar stock bajo (todos) y crear / editar / eliminar (solo ADMIN).
 * El stock no se edita aqui: cambia solo con los movimientos.
 */
const columnasProducto = [
    { titulo: "Id", valor: p => p.id },
    { titulo: "Nombre", valor: p => esc(p.nombre) },
    { titulo: "Categoría", valor: p => esc(p.categoria) },
    { titulo: "Stock", valor: p => `<span class="${p.stock < 10 ? "stock-bajo" : ""}">${formatoNumero(p.stock)}</span>`, clase: "numero" },
    { titulo: "Precio", valor: p => formatoMoneda(p.precio), clase: "numero" }
];

async function seccionProductos() {
    const productos = await api("/productos");

    main.innerHTML = `
        <h1>Productos</h1>
        <div id="msg">${tomarAviso()}</div>
        ${esAdmin ? `
        <section class="panel">
            <h2 id="form-titulo">Nuevo producto</h2>
            <form id="form-producto" class="form-grid" novalidate>
                <label>Nombre <input name="nombre" maxlength="100" required></label>
                <label>Categoría <input name="categoria" maxlength="50" required></label>
                <label>Precio <input name="precio" type="number" min="0.01" step="0.01" required></label>
                <div class="acciones">
                    <button type="submit" class="btn btn-primario">Guardar</button>
                    <button type="button" id="btn-cancelar" class="btn" hidden>Cancelar</button>
                </div>
            </form>
            <p class="nota">El stock empieza en 0 y cambia con los movimientos de entrada y salida.</p>
        </section>` : ""}
        <section class="panel">
            <form id="form-filtro" class="form-grid">
                <label>Stock menor a <input name="umbral" type="number" min="1" value="10"></label>
                <div class="acciones">
                    <button type="submit" class="btn">Ver stock bajo</button>
                    <button type="button" id="btn-todos" class="btn">Ver todos</button>
                </div>
            </form>
        </section>
        <section class="panel"><div id="tabla"></div></section>`;

    const tabla = document.getElementById("tabla");
    const msg = document.getElementById("msg");
    const acciones = esAdmin ? p => `
        <button class="btn btn-chico" data-editar="${p.id}">Editar</button>
        <button class="btn btn-chico btn-peligro" data-eliminar="${p.id}">Eliminar</button>` : null;
    const pintar = lista => tabla.innerHTML = tablaHtml(columnasProducto, lista, acciones);
    pintar(productos);

    const filtro = document.getElementById("form-filtro");
    filtro.addEventListener("submit", async (e) => {
        e.preventDefault();
        try {
            pintar(await api(`/productos/stock-bajo?umbral=${encodeURIComponent(filtro.umbral.value)}`));
            msg.innerHTML = "";
        } catch (error) {
            mostrarAlerta(msg, error);
        }
    });
    document.getElementById("btn-todos").addEventListener("click", () => pintar(productos));

    if (esAdmin) {
        activarCrud({
            form: document.getElementById("form-producto"),
            items: productos,
            ruta: "/productos",
            nombre: "Producto",
            aCuerpo: d => ({ nombre: d.nombre, categoria: d.categoria, precio: d.precio === "" ? null : Number(d.precio) })
        });
    }
}
