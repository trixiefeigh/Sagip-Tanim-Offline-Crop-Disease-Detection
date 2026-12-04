package com.teamsi.cropdoctor.model;

public class DiseaseInfo {
    private final String name;
    private final String description;
    private final String symptoms;
    private final String actions;

    public DiseaseInfo(String name, String description, String symptoms, String actions) {
        this.name = name;
        this.description = description;
        this.symptoms = symptoms;
        this.actions = actions;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getSymptoms() { return symptoms; }
    public String getActions() { return actions; }

    public boolean hasContent() {
        return !description.isEmpty() || !symptoms.isEmpty() || !actions.isEmpty();
    }
}