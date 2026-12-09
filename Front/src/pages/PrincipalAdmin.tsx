import { Link } from "react-router-dom"
import { useEffect, useState } from "react"
import Footer from "../components/organisms/Footer"
import "../pages/Admin.css"
import AdminNavbar from "../components/organisms/AdminNavbar"

interface Cuenta{
    id:number;
    nombre:string;
    apellido:string;
    correo:string;
    tipo?:boolean;
}

function PrincipalAdmin(){
    const [usuarios,setUsuarios]=useState<Cuenta[]>([])
    const [admins,setAdmins]=useState<Cuenta[]>([])
    const [cargando,setCargando]=useState(true)

    const [recarga,setRecarga]=useState(0)

    useEffect(()=>{
        const cargarCuentas=async()=>{
            try{
                const respuestaUsers=await fetch("/lobby/users")
                const respuestaAdmins=await fetch("/lobby/admins")
                if(!respuestaUsers.ok||!respuestaAdmins.ok){
                    throw new Error("Error al cargar las cuentas")
                }
                setUsuarios((await respuestaUsers.json()) as Cuenta[])
                setAdmins((await respuestaAdmins.json()) as Cuenta[])
            }catch(error){
                console.error("Error al cargar usuarios",error)
                alert("Intente nuevamente")
            }finally{
                setCargando(false)
            }
        }
        cargarCuentas()
    },[recarga])

    const hacerVeterinario=async(id:number)=>{
        if(!window.confirm("¿Asignar el rol de veterinario a este usuario?")){
            return
        }
        try{
            const idAdmin=localStorage.getItem("usuarioId")
            if(idAdmin===null){
                alert("Debe iniciar sesion nuevamente")
                return
            }
            const respuesta=await fetch(`/administracion/set-veterinario/${id}?admin=${idAdmin}`,{
                method:"PATCH"
            })
            if(!respuesta.ok){
                throw new Error(`Error HTTP ${respuesta.status}`)
            }
            alert("Rol de veterinario asignado")
            setRecarga(recarga+1)
        }catch(error){
            console.error("Error al asignar veterinario",error)
            alert("No se pudo asignar como veterinario")
        }
    }

    return(
        <>
        <div className="admin-layout">
            <AdminNavbar/>
            <div className="container py-5">

                <div className="admin-hero mb-5">
                    <h1>Panel de Administración</h1>
                    <p>Ha iniciado sesión en una cuenta de administrador.</p>
                    <p>Aquí encontrará las opciones y vistas de administración que necesite.</p>
                </div>

                <div className="row g-4 mb-5">
                    <div className="col-12">
                        <Link to="/modificaciones" className="admin-opcion">
                            <img src="images/icono_caja.png" alt="ic_inventario" className="admin-icono" />
                            <h3>Inventario</h3>
                            <p>
                                Aquí puedes observar un detalle resumido del stock
                                disponible en el inventario, puedes usar sus datos
                                para añadir cualquier producto al catálogo.
                            </p>
                            <span className="admin-irA">Ir al inventario →</span>
                        </Link>
                    </div>
                </div>

                <div className="admin-panel">
                    <h2>Lista de Usuarios</h2>
                    <table className="admin-tabla">
                        <thead>
                            <tr>
                                <th>Nombre</th>
                                <th>Rol</th>
                            </tr>
                        </thead>
                        <tbody>
                            {admins.map(admin=>(
                                <tr key={"admin-"+admin.id}>
                                    <td>{admin.nombre} {admin.apellido}</td>
                                    <td><span className="admin-rol rol-admin">Administrador</span></td>
                                </tr>
                            ))}
                            {usuarios.map(usuario=>(
                                <tr key={"user-"+usuario.id}>
                                    <td>{usuario.nombre} {usuario.apellido}</td>
                                    <td>
                                        {usuario.tipo?(
                                            <span className="admin-rol rol-vet">Veterinario</span>
                                        ):(
                                            <>
                                            <span className="admin-rol rol-cliente">Cliente</span>
                                            <button className="admin-btn ms-2" onClick={()=>hacerVeterinario(usuario.id)}>Hacer veterinario</button>
                                            </>
                                        )}
                                    </td>
                                </tr>
                            ))}
                            {cargando&&(
                                <tr><td colSpan={2}>Cargando usuarios...</td></tr>
                            )}
                        </tbody>
                    </table>
                </div>

            </div>
            <Footer/>
        </div>
        </>
    )
}
export default PrincipalAdmin
