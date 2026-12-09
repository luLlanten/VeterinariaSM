import type { ReactNode } from "react";
import { Navigate } from "react-router-dom";
import { obtenerRol } from "../../data/token";

interface RutaProps{
    // "CLIENTE" = cualquier sesion iniciada, "VETERINARIO" = veterinario o admin, "ADMIN" = solo admin
    rol: "CLIENTE" | "VETERINARIO" | "ADMIN";
    children: ReactNode;
}

function RutaProtegida({rol, children}: RutaProps){
    // el rol se lee del token que entrego el Back; si no hay token o ya vencio, no hay sesion
    const rolActual = obtenerRol();
    const logueado = rolActual !== null;

    if (!logueado){
        return <Navigate to="/login" replace />;
    }
    if (rol === "ADMIN" && rolActual !== "ADMIN"){
        return <Navigate to="/" replace />;
    }
    if (rol === "VETERINARIO" && rolActual !== "ADMIN" && rolActual !== "VETERINARIO"){
        return <Navigate to="/" replace />;
    }
    return <>{children}</>;
}

export default RutaProtegida;
