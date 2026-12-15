// Página de registro: crea una cuenta nueva con POST /usuarios/registro.

redirigirSiHaySesion();

async function registrar(datos) {
    const res = await fetch(API + "/usuarios/registro", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(datos)
    });

    if (res.status === 201) {
        const usuario = await res.json();
        mostrarMensaje("Cuenta creada. Empiezas con " + usuario.monedas + " monedas. Ahora inicia sesión.", "ok");
    } else if (res.status === 409) {
        mostrarMensaje("Ya existe un usuario con ese nombre.");
    } else if (res.status === 400) {
        mostrarMensaje(await motivoDelServidor(res, "Revisa los datos del formulario."));
    } else {
        mostrarMensaje("Error " + res.status);
    }
}

async function enviarFormulario(e) {
    e.preventDefault();

    const datos = {
        nombre: document.getElementById("nombre").value.trim(),
        email: document.getElementById("email").value.trim(),
        password: document.getElementById("password").value
    };
    const password2 = document.getElementById("password2").value;

    // Primero validamos aquí; si algo falla, no llamamos al servidor
    let error = primerError([
        validarNombre(datos.nombre),
        validarEmail(datos.email),
        validarPassword(datos.password)
    ]);
    if (error === null && datos.password !== password2) {
        error = "Las contraseñas no coinciden.";
    }
    if (error !== null) {
        mostrarMensaje(error);
        return;
    }

    try {
        await registrar(datos);
    } catch (err) {
        mostrarMensaje("No se puede conectar con el servidor.");
    }
}

document.getElementById("formRegistro").addEventListener("submit", enviarFormulario);
