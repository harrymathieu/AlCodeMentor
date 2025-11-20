import { Editor } from "@monaco-editor/react";
import { useEffect, useState, type ChangeEvent } from "react";
import { useLocation } from "react-router-dom";
import { Button, TextField } from "@react-ui-org/react-ui";
import { addFeedbackToSubmission } from "../services/SubmissionService";




export function ProfessorCheckSubmission() {
  const { state } = useLocation();
  const exercice = state?.exercice;
  const submission = state?.submission;
  const [activeFeedback, setActiveFeedback] = useState(false);
  const [feedback, setFeedback] = useState(submission?.feedback || "");
  const [feedbackAdded, setFeedbackAdded] = useState(false);

  useEffect(() => {
      if (submission?.feedback) {
        setFeedbackAdded(true);
      }
    }, [submission]);

  return (
    <div>
      <h1>Professor Check Submission Page</h1>
      <h3>Soumission de l'étudiant : {submission?.student.firstname} {submission?.student.lastname}</h3>
      <h3>Exercice : {exercice?.title}</h3>
      <Editor
        height="400px"
        defaultLanguage="java"
        value={submission?.codeSubmit ?? "Aucune soumission trouvée."}
        options={{ readOnly: true, minimap: { enabled: false } }}
      />
      <Button
        color="primary"
        variant="contained"
        style={{ marginTop: "10px" }} 
        onClick={() => {setActiveFeedback(!activeFeedback);}}
        label={activeFeedback ? "Cacher Feedback" : "Ajouter Feedback"}>
      </Button>

      {activeFeedback && (
        <div>
          <h3>Feedback</h3>
          <div style={{ marginBottom: "10px" }}>
            <TextField
              placeholder="Ajouter votre feedback ici"
              value={feedback}
              onChange={(e: ChangeEvent<HTMLTextAreaElement>) => setFeedback(e.target.value)}
              multiline
              rows={4}
              style={{ width: "100%" }}
            />
            <Button 
              onClick={() => {
                addFeedbackToSubmission(submission.id, feedback).then(() => {
                  alert("Feedback ajouté avec succès !");
                  setFeedbackAdded(true);
                }).catch((error) => {
                  alert("Erreur lors de l'ajout du feedback : " + error.message);
                });
              }}
              label={feedbackAdded ? "Modifier" : "Soumettre Feedback"}
            >
            </Button>
          </div>
        </div>
      )}
    </div>
  );
}