import { BrowserRouter, Routes, Route } from "react-router-dom";
import { HomePage} from "./pages/HomePage";
import { StudentPage } from "./pages/studentPage";
import { StudentList } from "./components/StudentList";


export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/student" element={<StudentPage />} />
        <Route path="/students" element={<StudentList />} />

      </Routes>
    </BrowserRouter>
  );
}

