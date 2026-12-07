import {useState} from "react";
import { Link } from "react-router-dom";
import LineaCarrito from "../molecules/LineaCarrito";
import BotonAccion from "../atoms/BotonAccion";
import { obtenerCarrito, quitarDelCarrito, vaciarCarrito } from "../../data/carrito";

function ListaCarrito(){
    const[items, setItems] = useState(obtenerCarrito());

    function quitar(id: string){
        if (!window.confirm("¿Quitar este producto del carrito?")){
            return;
        }
        quitarDelCarrito(id);
        setItems(obtenerCarrito());
    }

    function vaciar(){
        if (!window.confirm("¿Vaciar todo el carrito?")){
            return;
        }
        vaciarCarrito();
        setItems([]);
    }
    let total = 0;
    for (const item of items){
        total = total + item.precio * item.cantidad;
    }
    const comprar = async () => {
        if (!window.confirm("Confirme compra")){
            return;
        }
        try{
            // se registra la compra en el Back: carrito, productos y boleta
            const respuestaCarrito = await fetch("/compra/crear", { method: "POST" });
            if (!respuestaCarrito.ok){
                throw new Error(`Error HTTP ${respuestaCarrito.status}`);
            }
            const carrito = (await respuestaCarrito.json()) as { id: number };
            for (const item of items){
                const [tipo, idProducto] = item.id.split("-");
                const ruta = tipo === "servicio" ? "agrserv" : "agrmed";
                for (let i = 0; i < item.cantidad; i++){
                    const respuesta = await fetch(`/compra/${carrito.id}/${ruta}/${idProducto}`, { method: "POST" });
                    if (!respuesta.ok){
                        throw new Error(`Error HTTP ${respuesta.status}`);
                    }
                }
            }
            const respuestaCompra = await fetch("/compra/comprar", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ id: carrito.id }),
            });
            if (!respuestaCompra.ok){
                const motivo = await respuestaCompra.text();
                alert(motivo !== "" ? motivo : "No se pudo realizar la compra, intente nuevamente");
                return;
            }
            vaciarCarrito();
            setItems([]);
            alert("Compra realizada con exito");
        }catch(error){
            console.error("Error al comprar", error);
            alert("No se pudo realizar la compra, intente nuevamente");
        }
    }
    
    

    if (items.length === 0){
        return(
            <div className="text-center">
                <p>Tu carrito está vacío.</p>
                <Link to="/medicamentos" className="boton-opcion2">Ver medicamentos</Link>
            </div>
        );
    }

    return(
        <div>
            {items.map(item => (
                <LineaCarrito
                    key={item.id}
                    id={item.id}
                    titulo={item.titulo}
                    precio={item.precio}
                    cantidad={item.cantidad}
                    imagen={item.imagen}
                    alQuitar={quitar}
                />
            ))}
            <div className="text-end mt-4">
                <h4>Total: ${total}</h4>
                <BotonAccion texto="Vaciar carrito" alHacerClick={vaciar}/>
                <BotonAccion texto="Comprar" alHacerClick={comprar}/>
            </div>
        </div>
    );
}

export default ListaCarrito;