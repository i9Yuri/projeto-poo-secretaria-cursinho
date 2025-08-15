package service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import model.Usuario;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioService {

    private static UsuarioService instance;
    private static final String FILE_PATH = "usuarios.json";
    private final Gson gson;

    private UsuarioService() {
        gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public static UsuarioService getInstance() {
        if (instance == null) {
            instance = new UsuarioService();
        }
        return instance;
    }

    private List<Usuario> getTodosUsuarios() {
        File file = new File(FILE_PATH);
        if (!file.exists() || file.length() == 0) {
            List<Usuario> usuariosIniciais = criarUsuariosIniciais();
            salvarUsuarios(usuariosIniciais);
            return usuariosIniciais;
        }

        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Usuario>>() {}.getType();
            List<Usuario> usuarios = gson.fromJson(reader, listType);
            return usuarios != null ? usuarios : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void salvarUsuarios(List<Usuario> usuarios) {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(usuarios, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void atualizarSenha(String login, String novaSenha) {
        List<Usuario> usuarios = getTodosUsuarios();
        Optional<Usuario> usuarioParaAtualizar = usuarios.stream()
                .filter(u -> u.getLogin().equals(login))
                .findFirst();

        usuarioParaAtualizar.ifPresent(u -> {
            u.setSenha(novaSenha);
            salvarUsuarios(usuarios);
        });
    }

    public Usuario autenticar(String login, String senha) {
        return getTodosUsuarios().stream()
                .filter(u -> u.getLogin().equals(login) && u.getSenha().equals(senha))
                .findFirst()
                .orElse(null);
    }

    public boolean registarUsuario(Usuario usuario) {
        List<Usuario> usuarios = getTodosUsuarios();
        boolean loginExiste = usuarios.stream().anyMatch(u -> u.getLogin().equals(usuario.getLogin()));
        if (loginExiste) {
            return false;
        }
        usuarios.add(usuario);
        salvarUsuarios(usuarios);
        return true;
    }

    public void removerUsuario(String login) {
        List<Usuario> usuarios = getTodosUsuarios();
        usuarios.removeIf(u -> u.getLogin().equals(login));
        salvarUsuarios(usuarios);
    }

    private List<Usuario> criarUsuariosIniciais() {
        List<Usuario> usuarios = new ArrayList<>();
        usuarios.add(new Usuario("diretor", "123", model.Cargo.DIRETOR));
        usuarios.add(new Usuario("secretaria", "123", model.Cargo.SECRETARIA));
        usuarios.add(new Usuario("professor", "123", model.Cargo.PROFESSOR));
        return usuarios;
    }
}