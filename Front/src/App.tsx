import './App.css'
import { Route,Routes } from 'react-router-dom'
import Principal from './pages/Principal'
import Noticias from './pages/Noticias'
import Login from './pages/Login'
import Registro from './pages/Registro'
import PrincipalAdmin from './pages/PrincipalAdmin'
import Catalogo from './pages/Catalogo'
import Detalle from './pages/Detalle'
import MedVac from './pages/MedVac'
import Modificaciones from './pages/Modificaciones'
import DetalleMed from './pages/DetalleMed'
import Ficha from './pages/Ficha'
import DetalleMod from './pages/DetalleMod'
import Agregar from './pages/Agregar'
import FichaReal from './pages/FichaReal'
import Nosotros from './pages/Nosotros'
import Carrito from './pages/Carrito'
import Mascota from './pages/Mascota'
import OlvideContrasena from './pages/OlvideContrasena'
import CambiarContrasena from './pages/CambiarContrasena'
import PerfilUser from './pages/PerfilUser'
import PerfilAdmin from './pages/PerfilAdmin'
import Citas from './pages/Citas'
import RutaProtegida from './components/atoms/RutaProtegida'

import DetalleModMed from './pages/DetalleModMed'

function App() {
  return (
    <>
    <Routes>
      <Route
      path='/'
      element={<Principal/>}
      />
      <Route
      path='/noticias'
      element={<Noticias/>}
      />
      <Route
      path='/login'
      element={<Login/>}
      />
      <Route
      path='/registro'
      element={<Registro/>}
      />
      <Route
      path='/admin'
      element={<RutaProtegida rol="ADMIN"><PrincipalAdmin/></RutaProtegida>}
      />
      <Route
      path='/servicios'
      element={<Catalogo/>}
      />
      <Route
      path='/servicio/:id'
      element={<Detalle/>}
      />
      <Route
      path='/medicamentos'
      element={<MedVac/>}
      />
      <Route
      path='/modificaciones'
      element={<RutaProtegida rol="ADMIN"><Modificaciones/></RutaProtegida>}
      />
      <Route
      path='/modificacion/med/:id'
      element={<RutaProtegida rol="ADMIN"><DetalleModMed/></RutaProtegida>}
      />
      <Route
      path='/modificacion/serv/:id'
      element={<RutaProtegida rol="ADMIN"><DetalleMod/></RutaProtegida>}
      />
      <Route
      path='/ficha'
      element={<RutaProtegida rol="CLIENTE"><Ficha/></RutaProtegida>}
      /> 
      <Route 
      path='/medicamento/:id' 
      element={<DetalleMed/>} 
      />
      <Route
      path='/agregar'
      element={<RutaProtegida rol="ADMIN"><Agregar/></RutaProtegida>}
      />
      <Route
      path='/ficha-real'
      element={<RutaProtegida rol="VETERINARIO"><FichaReal/></RutaProtegida>}
      />
      <Route
      path='/nosotros'
      element={<Nosotros/>}
      />
            <Route
      path='/carrito'
      element={<Carrito/>}
      />
      <Route
      path='/mascota'
      element={<RutaProtegida rol="VETERINARIO"><Mascota/></RutaProtegida>}
      />
      <Route
      path='/olvide-contrasena'
      element={<OlvideContrasena/>}
      />
      <Route
      path='/cambiar-contrasena'
      element={<CambiarContrasena/>}
      />
      <Route
      path='/perfil'
      element={<RutaProtegida rol="CLIENTE"><PerfilUser/></RutaProtegida>}
      />
      <Route
      path='/perfil-admin'
      element={<RutaProtegida rol="ADMIN"><PerfilAdmin/></RutaProtegida>}
      />
      <Route
      path='/citas'
      element={<RutaProtegida rol="CLIENTE"><Citas/></RutaProtegida>}
      />
      <Route
      path='/citas'
      element={<Citas/>}
      />
    </Routes>
    </>
  )
}

export default App