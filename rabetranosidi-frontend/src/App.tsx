import { BrowserRouter, Routes, Route } from "react-router-dom";
import { HomePage} from "./pages/HomePage";
import { StudentPage } from "./pages/studentPage";
import { StudentList } from "./components/StudentList";
import { ProfessorPage } from "./pages/ProfessorPage";
import { CreateExercises } from "./pages/CreateExercises";


export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/students/:id" element={<StudentPage />} />
        <Route path="/students" element={<StudentList />} />
        <Route path="/professors/:id" element={<ProfessorPage />} />
        <Route path="/professors/:id/create" element={<CreateExercises />} />

      </Routes>
    </BrowserRouter>
  );
}

