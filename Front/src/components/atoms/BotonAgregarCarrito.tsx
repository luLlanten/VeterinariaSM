import { Link } from "react-router-dom";

interface BotonProps{
    ruta: string;
    alAgregar: () => boolean | void;
}



function BotonAgregarCarrito({ruta, alAgregar}: BotonProps){
    return(
        <Link
            to={ruta}
            className="boton-opcion2"
            onClick={(e) => {
                // si alAgregar devuelve false (validacion fallida) no se navega
                if (alAgregar() === false) {
                    e.preventDefault();
                }
            }}
        >
            Agregar al carrito
        </Link>
    );
}

export default BotonAgregarCarrito;