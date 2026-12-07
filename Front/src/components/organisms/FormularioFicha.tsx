import React, {useState} from "react";
import LineaFicha from "../molecules/LineaFicha";
import { Link } from "react-router-dom";

function FormularioFicha(){

    const[propietario, setPropietario] = useState("");
    const[telefono, setTelefono] = useState("");
    const[direccion, setDireccion] = useState("");
    const[especie, setEspecie] = useState("");
    const[identificacion, setIdentificacion] = useState("");
    const[sexo, setSexo] = useState("Macho");
    const[antecedentes, setAntecedentes] = useState("");
    const[nombreMascota, setNombreMascota] = useState("");
    const[raza, setRaza] = useState("");
    const[medicamento, setMedicamento] = useState("");
    const[ruta, setRuta] = useState("");
    const[enviando, setEnviando] = useState(false);

    const guardar = async (e: React.SubmitEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (enviando) return;

        if (propietario.trim() === ""){
            alert("Debe Ingresar El Propietario");
            return;
        }
        if (telefono.trim() === ""){
            alert("Debe Ingresar El Telefono");
            return;
        }
        if (!/^[0-9]{8,}$/.test(telefono)){
            alert("Ingrese Un Telefono Valido");
            return;
        }
        if (direccion.trim() === ""){
            alert("Debe Ingresar La Direccion");
            return;
        }
        if (especie.trim() === ""){
            alert("Debe Ingresar La Especie");
            return;
        }
        if (identificacion.trim() === ""){
            alert("Debe Ingresar La Identificacion");
            return;
        }
        if (identificacion.trim().length > 10){
            alert("La identificacion no puede tener mas de 10 caracteres");
            return;
        }
        if (nombreMascota.trim() === ""){
            alert("Debe Ingresar El Nombre De La Mascota");
            return;
        }
        if (raza.trim() === ""){
            alert("Debe Ingresar La Raza");
            return;
        }
        if (sexo.trim() === ""){
            alert("Debe Ingresar El Sexo");
            return;
        }
        if (antecedentes.trim() === ""){
            alert("Debe Ingresar Los Antecedentes");
            return;
        }
        const usuarioId = localStorage.getItem("usuarioId");
        if (usuarioId === null){
            alert("Debe iniciar sesion para guardar la ficha");
            return;
        }

        setEnviando(true);
        try{
            const respuesta = await fetch("/ficha/crear", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    ficha: {
                        antecedentes: medicamento.trim() === "" ? antecedentes.trim() : `${antecedentes.trim()} | Medicamento: ${medicamento.trim()}`,
                        usuarioDTO: Number(usuarioId),
                    },
                    mascota: {
                        nombre: nombreMascota.trim(),
                        especie: especie.trim(),
                        sexo: sexo === "Macho",
                        raza: raza.trim(),
                        chip: identificacion.trim(),
                    },
                }),
            });
            if (!respuesta.ok){
                throw new Error(`Error HTTP ${respuesta.status}`);
            }
            const mascota = (await respuesta.json()) as { id: number };
            localStorage.setItem("mascotaId", String(mascota.id));
            alert("Ficha guardada con exito");
            setRuta("/citas");
        }catch(error){
            console.error("Error al guardar la ficha", error);
            alert("No se pudo guardar la ficha, intente nuevamente");
        }finally{
            setEnviando(false);
        }
    }

    return(
        <form className="ficha" onSubmit={guardar} noValidate>
            <LineaFicha
            etiqueta="Propietario:"
            tipo="text"
            nombre="propietario"
            valor={propietario}
            alCambiar={setPropietario}
            />
            <LineaFicha
            etiqueta="Teléfono:"
            tipo="text"
            nombre="telefono"
            valor={telefono}
            alCambiar={setTelefono}
            />
            <LineaFicha
            etiqueta="Dirección:"
            tipo="text"
            nombre="direccion"
            valor={direccion}
            alCambiar={setDireccion}
            />
            <LineaFicha
            etiqueta="Nombre de la mascota:"
            tipo="text"
            nombre="nombreMascota"
            valor={nombreMascota}
            alCambiar={setNombreMascota}
            />
            <LineaFicha
            etiqueta="Medicamento:"
            tipo="text"
            nombre="medicamento"
            valor={medicamento}
            alCambiar={setMedicamento}
            />
            <div className="row">
                <div className="col-12 col-md-5">
                    <LineaFicha
                    etiqueta="Especie:"
                    tipo="text"
                    nombre="especie"
                    valor={especie}
                    alCambiar={setEspecie}
                    />
                </div>
                <div className="col-12 col-md-7">
                    <LineaFicha
                    etiqueta="Identificación:"
                    tipo="text"
                    nombre="identificacion"
                    valor={identificacion}
                    alCambiar={setIdentificacion}
                    />
                </div>
            </div>

            <div className="titulo_seccion">Características generales</div>
            <div className="row">
                <div className="col-12 col-md-4">
                    <LineaFicha
                    etiqueta="Raza:"
                    tipo="text"
                    nombre="raza"
                    valor={raza}
                    alCambiar={setRaza}
                    />
                </div>
                <div className="col-12 col-md-4">
                    <div className="lineas_escritura">
                        <label>SEXO:</label>
                        <select
                        className="input-line"
                        value={sexo}
                        onChange={(e) => setSexo(e.target.value)}
                        >
                            <option value="Macho">Macho</option>
                            <option value="Hembra">Hembra</option>
                        </select>
                    </div>
                </div>
            </div>

            <div className="titulo_seccion">
                Antecedentes
                <span style={{fontWeight:"normal", textDecoration:"none"}}>
                    {" "}(desparasitaciones, vacunaciones, patologías anteriores, etc)
                </span>
            </div>
            <textarea
            className="textarea-clean"
            rows={3}
            value={antecedentes}
            onChange={(e) => setAntecedentes(e.target.value)}
            />

            <div className="d-flex flex-wrap gap-3 mt-3">
                <button type="button" className="boton-opcion2" onClick={() => window.print()}>
                    Imprimir Ficha
                </button>
                <button type="submit" className="boton-opcion2" disabled={enviando}>
                    Guardar Ficha
                </button>
                {ruta !== "" && (
                    <Link to={ruta} className="boton-opcion2" style={{ textDecoration: "none" }}>
                        Siguiente
                    </Link>
                )}
            </div>
        </form>
    );
}

export default FormularioFicha;