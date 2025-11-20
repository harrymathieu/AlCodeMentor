import { TextField, SelectField, Button } from "@react-ui-org/react-ui";

export function StudentToolbar({
  query,
  setQuery,
  level,
  setLevel,
  onAdd
}: {
  query: string;
  setQuery: (s: string) => void;
  level?: string;
  setLevel: (s?: string) => void;
  onAdd: () => void;
}) {
  return (
    <div style={{ display: "flex", gap: 12, alignItems: "center", marginTop: 16, marginBottom: 12 }}>
      <TextField
        placeholder="Rechercher par nom ou prénom..."
        value={query}
        onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) => setQuery(e.target.value)}
        style={{ minWidth: 320 }}
      />
      <SelectField
        placeholder="Niveau"
        value={level}
        onChange={(e: React.ChangeEvent<HTMLSelectElement>) => setLevel(e.target.value || undefined)}
        options={[
          { label: "Tous", value: "" },
          { label: "M1", value: "M1" },
          { label: "M2", value: "M2" }
        ]}
      />
      <Button color="dark" label="Ajouter" onClick={onAdd} />
    </div>
  );
}