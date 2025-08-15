package service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import model.Cargo;
import model.Professor;
import model.Usuario;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProfessorService {

    private static ProfessorService instance;
    private static final String FILE_PATH = "professores.json";
    private final Gson gson;
    private final UsuarioService usuarioService;

    private ProfessorService() {
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .setPrettyPrinting()
                .create();
        usuarioService = UsuarioService.getInstance();
    }

    public static ProfessorService getInstance() {
        if (instance == null) {
            instance = new ProfessorService();
        }
        return instance;
    }

    public List<Professor> getTodosProfessores() {
        File file = new File(FILE_PATH);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Professor>>() {}.getType();
            List<Professor> professores = gson.fromJson(reader, listType);
            return professores != null ? professores : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Falha ao ler o arquivo de professores: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void salvarProfessores(List<Professor> professores) {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(professores, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean registrarProfessor(Professor professor, String senha) {
        Usuario novoUsuario = new Usuario(professor.getLogin(), senha, Cargo.PROFESSOR);
        boolean usuarioCriado = usuarioService.registarUsuario(novoUsuario);

        if (usuarioCriado) {
            List<Professor> professores = getTodosProfessores();
            int novoId = professores.stream().mapToInt(Professor::getId).max().orElse(0) + 1;
            professor.setId(novoId);
            professores.add(professor);
            salvarProfessores(professores);
            return true;
        }
        return false;
    }

    public void atualizarProfessor(Professor professorAtualizado) {
        List<Professor> professores = getTodosProfessores();
        Optional<Professor> professorExistente = professores.stream()
                .filter(p -> p.getId() == professorAtualizado.getId())
                .findFirst();

        professorExistente.ifPresent(p -> {
            p.setNome(professorAtualizado.getNome());
            p.setEspecialidade(professorAtualizado.getEspecialidade());
            p.setHorariosAula(professorAtualizado.getHorariosAula());
            p.setContato(professorAtualizado.getContato());
            p.setCaminhoFoto(professorAtualizado.getCaminhoFoto());
            salvarProfessores(professores);
        });
    }

    public void removerProfessor(Professor professor) {
        if (professor.getLogin() != null && !professor.getLogin().isEmpty()) {
            usuarioService.removerUsuario(professor.getLogin());
        }

        List<Professor> professores = getTodosProfessores();
        professores.removeIf(p -> p.getId() == professor.getId());
        salvarProfessores(professores);
    }
}