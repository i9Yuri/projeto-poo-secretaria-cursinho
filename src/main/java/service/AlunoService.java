package service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import model.Aluno;
import model.Cargo;
import model.Usuario;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AlunoService {

    private static AlunoService instance;
    private static final String FILE_PATH = "alunos.json";
    private final Gson gson;
    private final UsuarioService usuarioService;

    private AlunoService() {
        gson = new GsonBuilder()
                .registerTypeAdapter(BigDecimal.class, new BigDecimalTypeAdapter())
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .setPrettyPrinting()
                .create();
        usuarioService = UsuarioService.getInstance();
    }

    public static AlunoService getInstance() {
        if (instance == null) {
            instance = new AlunoService();
        }
        return instance;
    }

    public List<Aluno> getTodosAlunos() {
        File file = new File(FILE_PATH);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Aluno>>() {}.getType();
            List<Aluno> alunos = gson.fromJson(reader, listType);
            return alunos != null ? alunos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Falha ao ler o arquivo de alunos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void salvarAlunos(List<Aluno> alunos) {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(alunos, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean registarAluno(Aluno aluno, String senha) {
        Usuario novoUsuario = new Usuario(aluno.getLogin(), senha, Cargo.ALUNO);
        boolean usuarioCriado = usuarioService.registarUsuario(novoUsuario);

        if (usuarioCriado) {
            List<Aluno> alunos = getTodosAlunos();
            alunos.add(aluno);
            salvarAlunos(alunos);
            return true;
        }
        return false;
    }

    public void atualizarAluno(Aluno alunoAtualizado) {
        List<Aluno> alunos = getTodosAlunos();
        Optional<Aluno> alunoExistente = alunos.stream()
                .filter(a -> a.getLogin().equals(alunoAtualizado.getLogin()))
                .findFirst();

        alunoExistente.ifPresent(a -> {
            a.setNome(alunoAtualizado.getNome());
            a.setEndereco(alunoAtualizado.getEndereco());
            a.setCurso(alunoAtualizado.getCurso());
            a.setDataNascimento(alunoAtualizado.getDataNascimento());
            a.setCaminhoFoto(alunoAtualizado.getCaminhoFoto());
            a.setAvaliacoes(alunoAtualizado.getAvaliacoes());
            a.setHistorico(alunoAtualizado.getHistorico());
            salvarAlunos(alunos);
        });
    }

    public void removerAluno(Aluno aluno) {
        usuarioService.removerUsuario(aluno.getLogin());
        List<Aluno> alunos = getTodosAlunos();
        alunos.removeIf(a -> a.getLogin().equals(aluno.getLogin()));
        salvarAlunos(alunos);
    }

    public Aluno buscarAlunoPorLogin(String login) {
        return getTodosAlunos().stream()
                .filter(a -> a.getLogin().equals(login))
                .findFirst()
                .orElse(null);
    }
}