import { BrowserRouter, Routes, Route } from "react-router-dom";
import { HomePage} from "./pages/HomePage";
import { StudentPage } from "./pages/studentPage";
import { StudentList } from "./components/StudentList";
import { ProfessorPage } from "./pages/ProfessorPage";
import { SubmitPage } from "./pages/SubmitPage";
import { CreateExercises } from "./pages/CreateExercises";
import { CheckExercise } from "./pages/CheckExercise";
import { ProfessorCheckSubmission } from "./pages/ProfessorCheckSubmission";


export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/students/:id" element={<StudentPage />} />
        <Route path="/students" element={<StudentList />} />
        <Route path="/professors/:id" element={<ProfessorPage />} />
        <Route path="/professors/:id/create" element={<CreateExercises />} />
        <Route path="/students/:studentId/exercise/:id" element={<SubmitPage />} />
        <Route path="/professors/:professorId/exercise/:id" element={<CheckExercise mode={"professor"} />} />
        <Route path="/students/:studentId/submission/:submissionId" element={<CheckExercise mode={"student"} />} />
        <Route path="/professors/:professorId/exercise/:id/submissions/:submissionId" element={<ProfessorCheckSubmission />} />

      </Routes>
    </BrowserRouter>
  );
}

