import { useState, useEffect  } from 'react'
import reactLogo from './assets/react.svg'
import viteLogo from '/vite.svg'
import './App.css'
import {getStudents} from './services/api'


function App() {
  const [students, setStudents] = useState<any[]>([]);

  useEffect(() => {
      getStudents().then(setStudents);
    }, []);



return (
    <div>
      <h1>Liste des étudiants</h1>
      <ul>
        {students.map((e) => (
          <li key={e.id}>{e.lastname} {e.firstname}</li>
        ))}
      </ul>
    </div>
  );
}

export default App
