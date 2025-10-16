import { useEffect, useState } from "react";
import { getStudents } from "../services/api";

export function StudentList() {
  const [students, setStudents] = useState<any[]>([]);

  useEffect(() => {
    getStudents().then(setStudents);
  }, []);

  return (

    <ul>
      {students.map(s => (
        <li key={s.id}>{s.lastname} {s.firstname}</li>
      ))}
    </ul>
  );
}
