package fr.umlv.m1.dto;

// Utile pour ajouter une submission (cf methode add dans SubmissionRepository)
public class SubmissionRequest {
    public Long studentId;
    public Long exerciseId;
    public String codeSubmit;
}
