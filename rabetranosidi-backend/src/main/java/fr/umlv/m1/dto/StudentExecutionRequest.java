package fr.umlv.m1.dto;

public record StudentExecutionRequest(
    Long exerciseId, 
    String studentCode
) {}