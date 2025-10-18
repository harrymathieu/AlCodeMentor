import { BrowserRouter, Routes, Route } from "react-router-dom";
import { HomePage} from "./pages/HomePage";
import { StudentPage } from "./pages/studentPage";


export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/student" element={<StudentPage />} />
      </Routes>
    </BrowserRouter>
  );
}

