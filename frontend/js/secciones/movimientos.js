/*
 * Movimientos: registrar ENTRADA / SALIDA / TRANSFERENCIA (ADMIN y EMPLEADO)
 * y consultar con filtro por tipo o por rango de fechas.
 * El usuario responsable lo toma el backend del token.
 */
const columnasMovimiento = [
    { titulo: "Id", valor: m => m.id },
    { titulo: "Fecha", valor: m => formatoFecha(m.fecha) },
    { titulo: "Tipo", valor: m => etiqueta(m.tipo) },
    { titulo: "Usuario", valor: m => esc(m.usuario) },
    { titulo: "Origen", valor: m => esc(m.bodegaOrigen?.nombre ?? "—") },
    { titulo: "Destino", valor: m => esc(m.bodegaDestino?.nombre ?? "—") },
    { titulo: "Productos", valor: m => (m.detalles || []).map(d => `${esc(d.producto)} × ${formatoNumero(d.cantidad)}`).join("<br>") },
    { titulo: "Total", valor: m => formatoNumero(m.totalUnidades), clase: "numero" }
];

async function seccionMovimientos() {
    const [bodegas, productos, movimientos] = await Promise.all([
        api("/bodegas"), api("/productos"), api("/movimientos")
    ]);
    const opcionesBodega = bodegas.map(b => `<option value="${b.id}">${esc(b.nombre)}</option>`).join("");
    const opcionesProducto = productos.map(p =>
        `<option value="${p.id}">${esc(p.nombre)} (stock total ${formatoNumero(p.stock)})</option>`).join("");

    main.innerHTML = `
        <h1>Movimientos</h1>
        <div id="msg">${tomarAviso()}</div>
        <section class="panel">
            <h2>Registrar movimiento</h2>
            <form id="form-mov" novalidate>
                <div class="form-grid">
                    <label>Tipo
                        <select name="tipo">
                            <option value="ENTRADA">ENTRADA (llega mercancía)</option>
                            <option value="SALIDA">SALIDA (sale mercancía)</option>
                            <option value="TRANSFERENCIA">TRANSFERENCIA (entre bodegas)</option>
                        </select>
                    </label>
                    <label id="campo-origen">Bodega origen
                        <select name="bodegaOrigenId"><option value="">Seleccione...</option>${opcionesBodega}</select>
                    </label>
                    <label id="campo-destino">Bodega destino
                        <select name="bodegaDestinoId"><option value="">Seleccione...</option>${opcionesBodega}</select>
                    </label>
                </div>
                <h2 style="margin-top:1.2rem">Productos</h2>
                <div id="detalles"></div>
                <div class="acciones">
                    <button type="button" id="btn-agregar" class="btn">+ Agregar producto</button>
                    <button type="submit" class="btn btn-primario">Registrar movimiento</button>
                </div>
            </form>
        </section>

        <section class="panel">
            <h2>Consultar</h2>
            <form id="form-filtro" class="form-grid">
                <label>Tipo
                    <select name="tipo">
                        <option value="">Todos</option>
                        <option>ENTRADA</option><option>SALIDA</option><option>TRANSFERENCIA</option>
                    </select>
                </label>
                <label>Desde <input type="date" name="inicio"></label>
                <label>Hasta <input type="date" name="fin"></label>
                <div class="acciones">
                    <button type="submit" class="btn">Filtrar</button>
                    <button type="button" id="btn-limpiar" class="btn">Limpiar</button>
                </div>
            </form>
            <p class="nota" style="text-align:left">Filtra por tipo, o por rango de fechas si llenas "Desde" y "Hasta".</p>
            <div id="tabla"></div>
        </section>`;

    const msg = document.getElementById("msg");
    const form = document.getElementById("form-mov");
    const detalles = document.getElementById("detalles");
    const tabla = document.getElementById("tabla");

    // --- Formulario de registro ---
    function actualizarBodegas() {
        const tipo = form.tipo.value;
        document.getElementById("campo-origen").hidden = tipo === "ENTRADA";
        document.getElementById("campo-destino").hidden = tipo === "SALIDA";
    }

    function agregarFila() {
        const fila = document.createElement("div");
        fila.className = "detalle-fila";
        fila.innerHTML = `
            <label>Producto <select class="det-producto"><option value="">Seleccione...</option>${opcionesProducto}</select></label>
            <label>Cantidad <input class="det-cantidad" type="number" min="1" value="1"></label>
            <button type="button" class="btn btn-chico btn-peligro det-quitar">Quitar</button>`;
        fila.querySelector(".det-quitar").addEventListener("click", () => {
            if (detalles.children.length > 1) fila.remove();
        });
        detalles.appendChild(fila);
    }

    form.tipo.addEventListener("change", actualizarBodegas);
    document.getElementById("btn-agregar").addEventListener("click", agregarFila);
    actualizarBodegas();
    agregarFila();

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        const tipo = form.tipo.value;
        const cuerpo = {
            tipo,
            bodegaOrigenId: tipo !== "ENTRADA" && form.bodegaOrigenId.value ? Number(form.bodegaOrigenId.value) : null,
            bodegaDestinoId: tipo !== "SALIDA" && form.bodegaDestinoId.value ? Number(form.bodegaDestinoId.value) : null,
            detalles: [...detalles.querySelectorAll(".detalle-fila")].map(f => ({
                productoId: f.querySelector(".det-producto").value ? Number(f.querySelector(".det-producto").value) : null,
                cantidad: f.querySelector(".det-cantidad").value ? Number(f.querySelector(".det-cantidad").value) : null
            }))
        };
        try {
            const mov = await conBoton(form.querySelector("button[type=submit]"),
                () => api("/movimientos", { method: "POST", body: cuerpo }));
            await recargar(`Movimiento #${mov.id} (${mov.tipo}) registrado con ${formatoNumero(mov.totalUnidades)} unidades.`);
        } catch (error) {
            mostrarAlerta(msg, error);
        }
    });

    // --- Consulta y filtros ---
    const pintar = lista => tabla.innerHTML = tablaHtml(columnasMovimiento, lista);
    pintar(movimientos);

    const filtro = document.getElementById("form-filtro");
    filtro.addEventListener("submit", async (e) => {
        e.preventDefault();
        const { tipo, inicio, fin } = Object.fromEntries(new FormData(filtro));
        try {
            if (inicio || fin) {
                if (!inicio || !fin) throw new Error("Para filtrar por fechas llena \"Desde\" y \"Hasta\".");
                let lista = await api(`/movimientos/rango?inicio=${inicio}&fin=${fin}`);
                if (tipo) lista = lista.filter(m => m.tipo === tipo);
                pintar(lista);
            } else if (tipo) {
                pintar(await api(`/movimientos/tipo/${tipo}`));
            } else {
                pintar(await api("/movimientos"));
            }
            msg.innerHTML = "";
        } catch (error) {
            mostrarAlerta(msg, error);
        }
    });
    document.getElementById("btn-limpiar").addEventListener("click", () => {
        filtro.reset();
        pintar(movimientos);
        msg.innerHTML = "";
    });
}
