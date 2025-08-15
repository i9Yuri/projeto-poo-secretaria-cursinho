package controller;

import javafx.util.StringConverter;
import model.Aluno;

public class AlunoStringConverter extends StringConverter<Aluno> {

    @Override
    public String toString(Aluno aluno) {
        return aluno == null ? null : aluno.getNome();
    }

    @Override
    public Aluno fromString(String string) {
        return null;
    }
}