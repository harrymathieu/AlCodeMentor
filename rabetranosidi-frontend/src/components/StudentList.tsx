import { useEffect, useState } from "react";
import { getStudents } from "../services/studentService";
import type { Student } from "../types/Student";


export function StudentList() {
  const [students, setStudents] = useState<Student[]>([]);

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
