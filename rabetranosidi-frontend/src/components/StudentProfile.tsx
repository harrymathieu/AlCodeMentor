import { useEffect, useState } from "react";
import { getStudent } from "../services/studentService";
import type { Student } from "../types/Student";

export function ProfileTab({ paramId }: { paramId?: string }) {
  const [me, setMe] = useState<Student | null>(null);
  const id = paramId ?? JSON.parse(localStorage.getItem("currentUser") || "null")?.id;

  useEffect(() => {
    if (!id) return;
    let mounted = true;
    (async () => {
      try {
        const s = await getStudent(Number(id));
        if (mounted) setMe(s);
      } catch {
        if (mounted) setMe(null);
      }
    })();
    return () => { mounted = false; };
  }, [id]);

  if (!id) return <div>Pas d’utilisateur sélectionné.</div>;
  if (!me) return <div>Chargement du profil…</div>;

  return (
    <div>
      <h2>Mon profil</h2>
      <p>Prénom: {me.firstname}</p>
      <p>Nom: {me.lastname}</p>
      <p>ID: {me.id}</p>
    </div>
  );
}
