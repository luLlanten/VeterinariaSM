import { useEffect, useState } from "react";
import CampoInput from "../molecules/CampoInput";
import { Link } from "react-router-dom";
import type { SubmitEvent } from "react";

function FormularioPerfilAdmin(){
    const [nombre, setNombre] = useState(localStorage.getItem("usuarioNombre") || "");
    const [apellido, setApellido] = useState("");
    const [telefono, setTelefono] = useState("");
    const [correo, setCorreo] = useState(localStorage.getItem("correoUsuario") || "");
    const [contrasena, setContrasena] = useState("");
    const [ruta, setRuta] = useState("");
    const [enviando, setEnviando] = useState(false);

    const formatoAdmin = /^[a-zA-Z0-9._-]+@+sanmarcos+\.+cl$/;

    // se cargan los datos actuales de la cuenta desde el Back
    useEffect(() => {
        const cargarPerfil = async () => {
            const usuarioId = localStorage.getItem("usuarioId");
            if (usuarioId === null) return;
            try {
                const respuesta = await fetch(`/lobby/admin/${usuarioId}`);
                if (!respuesta.ok) {
                    throw new Error(`Error HTTP ${respuesta.status}`);
                }
                const admin = await respuesta.json();
                setNombre(admin.nombre);
                setApellido(admin.apellido);
                setTelefono(String(admin.telefono));
            } catch (error) {
                console.error("Error al cargar el perfil", error);
            }
        };
        cargarPerfil();
    }, []);

    const Modificar = async (e: SubmitEvent<HTMLFormElement>) => {
        e.preventDefault();

        if (enviando) return;

        if (nombre.trim() === ""){
            alert("Debe Ingresar Su Nombre");
            return;
        }
        if (apellido.trim() === ""){
            alert("Debe Ingresar Su Apellido");
            return;
        }
        if (telefono.trim() === ""){
            alert("Debe Ingresar Su Telefono");
            return;
        }
        if (correo.trim() === ""){
            alert("Debe Ingresar Su Correo");
            return;
        }
        if (correo.trim() !== localStorage.getItem("correoUsuario")){
            alert("El correo de la cuenta no se puede modificar");
            return;
        }
        if (!formatoAdmin.test(correo)){
            alert("El correo de administrador debe terminar en @sanmarcos.cl");
            return;
        }

        const usuarioId = localStorage.getItem("usuarioId");
        setEnviando(true);
        if (usuarioId !== null){
            try{
                const respuesta = await fetch("/lobby/update/admin", {
                    method: "PUT",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({
                        id: Number(usuarioId),
                        nombre: nombre.trim(),
                        apellido: apellido.trim(),
                        telefono: Number(telefono),
                    }),
                });
                if (!respuesta.ok){
                    throw new Error(`Error HTTP ${respuesta.status}`);
                }
                localStorage.setItem("usuarioNombre", nombre.trim());
            }catch(error){
                console.error("Error al actualizar el perfil", error);
                alert("No se pudo actualizar el perfil, intente nuevamente");
                setEnviando(false);
                return;
            }
        }
        if (contrasena.trim() !== ""){
            if (contrasena.trim().length < 8){
                alert("La contraseña debe tener al menos 8 caracteres");
                return;
            }
            try{
                const respuestaClave = await fetch("/lobby/recuperar/admin", {
                    method: "PATCH",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({ correo: correo.trim(), contrasena: contrasena.trim() }),
                });
                if (!respuestaClave.ok){
                    throw new Error(`Error HTTP ${respuestaClave.status}`);
                }
            }catch(error){
                console.error("Error al cambiar la contraseña", error);
                alert("No se pudo cambiar la contraseña, intente nuevamente");
                setEnviando(false);
                return;
            }
        }
        alert("Perfil de administrador actualizado");
        setRuta("/admin");
        setEnviando(false);
    }

    return(
        <form onSubmit={Modificar} noValidate>
            <CampoInput
                etiqueta="Nombre"
                tipo="text"
                nombre="nombre"
                valor={nombre}
                alCambiar={setNombre}
            />
            <CampoInput
                etiqueta="Apellido"
                tipo="text"
                nombre="apellido"
                valor={apellido}
                alCambiar={setApellido}
            />
            <CampoInput
                etiqueta="Telefono"
                tipo="text"
                nombre="telefono"
                valor={telefono}
                alCambiar={setTelefono}
            />
            <CampoInput
                etiqueta="Correo Institucional"
                tipo="text"
                nombre="correo"
                valor={correo}
                alCambiar={setCorreo}
            />
            <CampoInput
                etiqueta="Nueva Contraseña (opcional)"
                tipo="password"
                nombre="contrasena"
                valor={contrasena}
                alCambiar={setContrasena}
            />

            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", width: "100%", marginTop: "15px" }}>
                <div>
                    <button type="submit" disabled={enviando} style={{ borderWidth: "0cap", backgroundColor: "rgb(24, 80, 43)", color: "white", borderRadius: "10%", padding: "4px 10px" }}>
                        {enviando ? "Guardando" : "Guardar Cambios"}
                    </button>
                    {ruta !== "" && (
                        <Link to={ruta} style={{ borderWidth: "0cap", backgroundColor: "rgb(24, 80, 43)", color: "white", borderRadius: "10%", padding: "4px 10px", textDecoration: "none", display: "inline-block", marginLeft: "8px" }}>
                            siguiente
                        </Link>
                    )}
                </div>
                <Link to="/admin" style={{ borderWidth: "0cap", backgroundColor: "rgb(24, 80, 43)", color: "white", borderRadius: "10%", padding: "4px 10px", textDecoration: "none", display: "inline-block" }}>
                    Volver
                </Link>
            </div>
        </form>
    );
}

export default FormularioPerfilAdmin;