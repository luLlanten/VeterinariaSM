// Manejo del token JWT que entrega el Back al iniciar sesion.
// El Front solo lee el rol para mostrar u ocultar pantallas; quien verifica la firma y los permisos es el gateway.

interface DatosToken {
    id: number;
    sub: string;
    rol: string;
    exp: number;
}

export function obtenerToken(): string | null {
    return localStorage.getItem("token");
}

function leerDatos(): DatosToken | null {
    const token = obtenerToken();
    if (token === null) {
        return null;
    }
    try {
        const partes = token.split(".");
        const base64 = partes[1].replace(/-/g, "+").replace(/_/g, "/");
        const binario = atob(base64 + "=".repeat((4 - (base64.length % 4)) % 4));
        const texto = new TextDecoder().decode(Uint8Array.from(binario, (c) => c.charCodeAt(0)));
        return JSON.parse(texto) as DatosToken;
    } catch {
        return null;
    }
}

// rol del token (ADMIN, VETERINARIO o CLIENTE); null si no hay sesion o el token ya vencio
export function obtenerRol(): string | null {
    const datos = leerDatos();
    if (datos === null || datos.exp < Date.now() / 1000) {
        return null;
    }
    return datos.rol;
}

export function sesionVigente(): boolean {
    return obtenerRol() !== null;
}

export function guardarSesion(token: string, id: number, nombre: string, correo: string, rol: string) {
    localStorage.setItem("token", token);
    localStorage.setItem("usuarioLogueado", "true");
    localStorage.setItem("usuarioId", String(id));
    localStorage.setItem("usuarioNombre", nombre);
    localStorage.setItem("correoUsuario", correo);
    localStorage.setItem("usuarioRol", rol);
}

export function cerrarSesion() {
    localStorage.removeItem("token");
    localStorage.removeItem("usuarioLogueado");
    localStorage.removeItem("correoUsuario");
    localStorage.removeItem("usuarioId");
    localStorage.removeItem("usuarioNombre");
    localStorage.removeItem("usuarioRol");
}

// Agrega "Authorization: Bearer <token>" a todas las llamadas al Back (las que parten con "/")
// y cierra la sesion si el Back responde 401 (token vencido o invalido).
export function instalarToken() {
    const fetchOriginal = window.fetch.bind(window);
    window.fetch = async (entrada: RequestInfo | URL, opciones?: RequestInit) => {
        const esLlamadaAlBack = typeof entrada === "string" && entrada.startsWith("/");
        const token = obtenerToken();
        let init = opciones;
        if (esLlamadaAlBack && token !== null) {
            const cabeceras = new Headers(opciones?.headers);
            if (!cabeceras.has("Authorization")) {
                cabeceras.set("Authorization", "Bearer " + token);
            }
            init = { ...opciones, headers: cabeceras };
        }
        const respuesta = await fetchOriginal(entrada, init);
        if (esLlamadaAlBack && respuesta.status === 401 && !entrada.startsWith("/lobby/login")) {
            cerrarSesion();
            alert("Su sesión expiró, inicie sesión nuevamente");
            window.location.href = "/login";
        }
        if (esLlamadaAlBack && respuesta.status === 403) {
            alert("No tiene permisos para realizar esta acción");
        }
        return respuesta;
    };
}


// ---------- Renovacion del token ----------
// El token dura 120 minutos. Cuando quedan menos de 30 y el usuario estuvo activo, se pide uno nuevo al Back.
const MINUTOS_ANTES = 30;
let ultimaActividad = Date.now();

function segundosRestantes(): number {
    const datos = leerDatos();
    if (datos === null) {
        return 0;
    }
    return datos.exp - Date.now() / 1000;
}

async function renovarToken() {
    try {
        const respuesta = await fetch("/lobby/renovar", { method: "POST" });
        if (!respuesta.ok) {
            return;
        }
        const datos = await respuesta.json();
        localStorage.setItem("token", datos.token);
        localStorage.setItem("usuarioRol", datos.rol);
    } catch (error) {
        console.error("No se pudo renovar el token", error);
    }
}

export function iniciarRenovacion() {
    const marcarActividad = () => {
        ultimaActividad = Date.now();
    };
    window.addEventListener("click", marcarActividad);
    window.addEventListener("keydown", marcarActividad);
    setInterval(() => {
        const restante = segundosRestantes();
        const activo = Date.now() - ultimaActividad < MINUTOS_ANTES * 60 * 1000;
        if (restante > 0 && restante < MINUTOS_ANTES * 60 && activo) {
            renovarToken();
        }
    }, 60 * 1000);
}
