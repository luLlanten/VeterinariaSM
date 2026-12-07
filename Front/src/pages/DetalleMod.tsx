import { useParams } from "react-router-dom";
import AdminNavbar from "../components/organisms/AdminNavbar";
import BotonVolverCatalogo from "../components/atoms/BotonVolverCatologo";
import "../pages/Admin.css";
import { useEffect, useState } from "react";
interface Serv{
        id:number;
        categoria:string;
        nombre:string;
        precio:number;
        imagen:string;
    }
function DetalleMod(){
    const [servicio,setServicio]=useState<Serv>()
    const [cargando, setCargando] = useState(true)
    const [precioNuevo, setPrecioNuevo] = useState("")
    const {id} = useParams();
    useEffect(()=>{
        const cargarProductos=async()=>{
            try{
            const respuesta2 = await fetch(`http://localhost:9090/catalogo/servicios/${id}`)
            if (!respuesta2.ok){
            return(
            <div className="admin-layout">
                <AdminNavbar/>
                <div className="container py-5 text-center">
                    <div className="admin-panel">
                        <h2>No se encontró el producto.</h2>
                        <p>Por favor, vuelve al catálogo y selecciona un servicio o medicamento.</p>
                        <BotonVolverCatalogo ruta="/modificaciones"/>
                    </div>
                </div>
            </div>
        );
    }
            const serv=(await respuesta2.json()) as Serv
            setServicio(serv)
            setPrecioNuevo(String(serv.precio))
        }catch(error){
            console.error("Error al cargar producto",error)
            alert("Intente nuevamente")
        }finally{
            setCargando(false)
        }
    }
    cargarProductos()
},[id])
    

    const guardarCambios = async () => {
        if (!servicio) return
        const precio = Number(precioNuevo)
        if (precioNuevo.trim() === "" || isNaN(precio) || precio < 0){
            alert("Ingrese un precio valido")
            return
        }
        const idAdmin = localStorage.getItem("usuarioId")
        if (idAdmin === null){
            alert("Debe iniciar sesion nuevamente")
            return
        }
        try{
            const respuesta = await fetch(`/administracion/update/serv?idAdmin=${idAdmin}`,{
                method:"PUT",
                headers:{ "Content-Type":"application/json" },
                body: JSON.stringify({
                    id: servicio.id,
                    categoria: servicio.categoria,
                    nombre: servicio.nombre,
                    precio: precio,
                    imagen: servicio.imagen
                })
            })
            if (!respuesta.ok){
                throw new Error(`Error HTTP ${respuesta.status}`)
            }
            setServicio({...servicio, precio: precio})
            alert("Servicio actualizado")
        }catch(error){
            console.error("Error al actualizar servicio",error)
            alert("No se pudo actualizar el servicio")
        }
    }

    return(
        <div className="admin-layout">
            <AdminNavbar/>
            <div className="container py-5">
                <div className="admin-hero mb-4">
                    <h1>Detalle del producto</h1>
                </div>
                {cargando&& <p className="text-center">Cargando producto...</p>}
                {!cargando && (
                <div className="row justify-content-center">
                    {servicio &&<>
                    <div className="col-md-8 col-lg-6">
                        <div className="admin-panel text-center">
                            <img
                                src={servicio.imagen}
                                alt={servicio.nombre}
                                className="img-fluid rounded mb-3"
                                style={{maxHeight:"280px", objectFit:"cover"}}
                            />
                            <h2 className="mb-2">{servicio.nombre}</h2>
                            <p className="fs-3 fw-bold mb-2" style={{color:"#33553A"}}>${servicio.precio}</p>
                            <div className="row g-2 justify-content-center mb-3">
                                <div className="col-6">
                                    <label htmlFor="precioNuevo" className="form-label">Precio:</label>
                                    <input id="precioNuevo" type="number" min={0} className="form-control" value={precioNuevo} onChange={(e) => setPrecioNuevo(e.target.value)}/>
                                </div>
                            </div>
                            <button className="admin-btn me-2" onClick={guardarCambios}>
                                Guardar cambios
                            </button>
                            <button
                                className="admin-btn me-2"
                                onClick={() => fetch(`/catalogo/servicios/borrar/${id}`,{
                                    method:'DELETE'
                                }).then((respuesta)=>alert(respuesta.ok?"Objeto eliminado, vuelva a inicio para continuar":"No se pudo eliminar el objeto"))
                                }
                            >
                                Eliminar
                            </button>
                            <BotonVolverCatalogo ruta="/modificaciones"/>
                        </div>
                    </div></>}
                </div>)}
            </div>
        </div>
    );
}

export default DetalleMod;
