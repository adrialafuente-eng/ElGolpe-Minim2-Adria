// Página del inventario: objetos que tiene el usuario (GET /usuarios/{id}/inventario)
// y devolución a la tienda (POST /usuarios/{id}/devoluciones, issue #30).

const usuario = comprobarSesion();

function mostrarUsuario() {
    document.getElementById("nombreUsuario").textContent = usuario.nombre;
    document.getElementById("monedas").textContent = usuario.monedas;
}

function crearFila(e) {
    const fila = document.createElement("tr");
    fila.innerHTML =
        "<td><img class='icono-pequeno' src='" + urlIcono(e.objetoId) + "' alt=''>" + e.nombre + "</td>" +
        "<td>" + e.cantidad + "</td>" +
        "<td><input type='number' min='1' max='" + e.cantidad + "' step='1' value='1' id='dev" + e.objetoId + "'></td>" +
        "<td><button>Devolver</button></td>";
    fila.querySelector("button").addEventListener("click", function () {
        devolver(e.objetoId, e.cantidad);
    });
    return fila;
}

async function cargarInventario() {
    const tabla = document.getElementById("tablaInventario");
    try {
        const res = await fetch(API + "/usuarios/" + usuario.id + "/inventario");

        if (res.status === 404) {
            mostrarMensaje("No existe el usuario. Vuelve a iniciar sesión.");
            return;
        }

        const inventario = (await res.json()).filter(function (e) {
            return e.cantidad > 0;
        });
        tabla.innerHTML = "";
        if (inventario.length === 0) {
            tabla.innerHTML = "<tr><td colspan='4'>Todavía no tienes objetos.</td></tr>";
        }
        inventario.forEach(function (e) {
            tabla.appendChild(crearFila(e));
        });
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

async function devolver(objetoId, tiene) {
    const texto = document.getElementById("dev" + objetoId).value;
    const error = validarCantidad(texto);
    if (error !== null) {
        mostrarMensaje(error);
        return;
    }
    const cantidad = Number(texto);
    if (cantidad > tiene) {
        mostrarMensaje("Solo tienes " + tiene + " unidades de este objeto.");
        return;
    }

    try {
        const res = await fetch(API + "/usuarios/" + usuario.id + "/devoluciones", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ objetoId: objetoId, cantidad: cantidad })
        });

        if (res.status === 201) {
            const devolucion = await res.json();
            usuario.monedas = devolucion.monedasRestantes;
            guardarUsuario(usuario);
            mostrarUsuario();
            mostrarMensaje("Devolución hecha. Recuperas " + devolucion.monedasDevueltas + " monedas.", "ok");
            cargarInventario();
        } else if (res.status === 409) {
            mostrarMensaje("No tienes tantas unidades de este objeto.");
            cargarInventario();
        } else if (res.status === 400) {
            mostrarMensaje("La cantidad no es válida.");
        } else if (res.status === 404) {
            mostrarMensaje("No existe el usuario o el objeto.");
        } else {
            mostrarMensaje("Error " + res.status);
        }
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

if (usuario) {
    mostrarUsuario();
    document.getElementById("cerrarSesion").addEventListener("click", cerrarSesion);
    cargarInventario();
}
