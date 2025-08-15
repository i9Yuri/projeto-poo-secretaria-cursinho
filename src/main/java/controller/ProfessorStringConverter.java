package controller;

import javafx.util.StringConverter;
import model.Professor;

public class ProfessorStringConverter extends StringConverter<Professor> {

    @Override
    public String toString(Professor professor) {
        return professor == null ? null : professor.getNome();
    }

    @Override
    public Professor fromString(String string) {
        return null;
    }
}