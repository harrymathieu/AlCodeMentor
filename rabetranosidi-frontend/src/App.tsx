import { useState, useEffect  } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from '/vite.svg'
import './App.css'
import {getEtudiants} from './services/api'


function App() {
  const [etudiants, setEtudiants] = useState<any[]>([]);

  useEffect(() => {
      getEtudiants().then(setEtudiants);
    }, []);



return (
    <div>
      <h1>Liste des étudiants</h1>
      <ul>
        {etudiants.map((e) => (
          <li key={e.id}>{e.nom} {e.prenom}</li>
        ))}
      </ul>
    </div>
  );
}

export default App
