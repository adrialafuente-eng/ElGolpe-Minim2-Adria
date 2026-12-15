// Página de la tienda: lista los objetos (GET /tienda/objetos) y compra (POST /usuarios/{id}/compras).

const usuario = comprobarSesion();

function mostrarUsuario() {
    document.getElementById("nombreUsuario").textContent = usuario.nombre;
    document.getElementById("monedas").textContent = usuario.monedas;
}

// Cada objeto se muestra en una tarjeta: icono, nombre, descripción, precio y botón de comprar.
function crearTarjeta(o) {
    const tarjeta = document.createElement("div");
    tarjeta.className = "tarjeta";
    tarjeta.innerHTML =
        "<img class='icono' src='" + urlIcono(o.id) + "' alt=''>" +
        "<h3>" + o.nombre + "</h3>" +
        "<p>" + o.descripcion + "</p>" +
        "<p class='precio'>" + o.precio + " monedas</p>" +
        "<div class='comprar'>" +
        "<input type='number' min='1' max='99' step='1' value='1' id='cant" + o.id + "'>" +
        "<button>Comprar</button>" +
        "</div>";
    tarjeta.querySelector("button").addEventListener("click", function () {
        comprar(o.id);
    });
    return tarjeta;
}

async function cargarObjetos() {
    const contenedor = document.getElementById("objetos");
    try {
        const res = await fetch(API + "/tienda/objetos");
        const objetos = await res.json();
        contenedor.innerHTML = "";
        objetos.forEach(function (o) {
            contenedor.appendChild(crearTarjeta(o));
        });
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

async function comprar(objetoId) {
    const texto = document.getElementById("cant" + objetoId).value;
    const error = validarCantidad(texto);
    if (error !== null) {
        mostrarMensaje(error);
        return;
    }
    const cantidad = Number(texto);

    try {
        const res = await fetch(API + "/usuarios/" + usuario.id + "/compras", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ objetoId: objetoId, cantidad: cantidad })
        });

        if (res.status === 201) {
            const compra = await res.json();
            usuario.monedas = compra.monedasRestantes;
            guardarUsuario(usuario);
            mostrarUsuario();
            mostrarMensaje("Compra realizada. Has gastado " + compra.precioTotal + " monedas.", "ok");
        } else if (res.status === 402) {
            mostrarMensaje("No tienes monedas suficientes.");
        } else if (res.status === 400) {
            mostrarMensaje(await motivoDelServidor(res, "La cantidad no es válida."));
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
    cargarObjetos();
}
