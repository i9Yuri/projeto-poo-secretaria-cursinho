package service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import model.Aluno;
import model.Gasto;
import model.PagamentoAluno;
import model.PagamentoFuncionario;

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

public class FinanceiroService {

    private static FinanceiroService instance;
    private static final String GASTOS_FILE_PATH = "gastos.json";
    private static final String PAGAMENTOS_ALUNOS_FILE_PATH = "pagamentos_alunos.json";
    private static final String PAGAMENTOS_FUNCIONARIOS_FILE_PATH = "pagamentos_funcionarios.json";

    private final AlunoService alunoService = AlunoService.getInstance();
    private final ProfessorService professorService = ProfessorService.getInstance();
    private final Gson gson;

    private FinanceiroService() {
        gson = new GsonBuilder()
                .registerTypeAdapter(BigDecimal.class, new BigDecimalTypeAdapter())
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .setPrettyPrinting()
                .create();
    }

    public static FinanceiroService getInstance() {
        if (instance == null) {
            instance = new FinanceiroService();
        }
        return instance;
    }

    // Métodos de Gastos
    public List<Gasto> getTodosGastos() {
        File file = new File(GASTOS_FILE_PATH);
        if (!file.exists() || file.length() == 0) return new ArrayList<>();
        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Gasto>>() {}.getType();
            List<Gasto> gastos = gson.fromJson(reader, listType);
            return gastos != null ? gastos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Falha ao ler o arquivo de gastos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void salvarGastos(List<Gasto> gastos) {
        try (FileWriter writer = new FileWriter(GASTOS_FILE_PATH)) {
            gson.toJson(gastos, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void registrarGasto(Gasto gasto) {
        List<Gasto> gastos = getTodosGastos();
        int novoId = gastos.stream().mapToInt(Gasto::getId).max().orElse(0) + 1;
        gasto.setId(novoId);
        gastos.add(gasto);
        salvarGastos(gastos);
    }

    public void atualizarGasto(Gasto gastoAtualizado) {
        List<Gasto> gastos = getTodosGastos();
        gastos.stream().filter(g -> g.getId() == gastoAtualizado.getId()).findFirst().ifPresent(g -> {
            g.setDescricao(gastoAtualizado.getDescricao());
            g.setCategoria(gastoAtualizado.getCategoria());
            g.setValor(gastoAtualizado.getValor());
            g.setData(gastoAtualizado.getData());
            salvarGastos(gastos);
        });
    }

    public void removerGasto(Gasto gasto) {
        List<Gasto> gastos = getTodosGastos();
        gastos.removeIf(g -> g.getId() == gasto.getId());
        salvarGastos(gastos);
    }

    // Métodos de Pagamento de Aluno
    public List<PagamentoAluno> getTodosPagamentosAlunos() {
        File file = new File(PAGAMENTOS_ALUNOS_FILE_PATH);
        if (!file.exists() || file.length() == 0) return new ArrayList<>();
        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<PagamentoAluno>>() {}.getType();
            List<PagamentoAluno> pagamentos = gson.fromJson(reader, listType);
            return pagamentos != null ? pagamentos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Falha ao ler o arquivo de pagamentos de alunos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void salvarPagamentosAlunos(List<PagamentoAluno> pagamentos) {
        try (FileWriter writer = new FileWriter(PAGAMENTOS_ALUNOS_FILE_PATH)) {
            gson.toJson(pagamentos, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void registrarPagamentoAluno(Aluno aluno, BigDecimal valorPago, LocalDate dataPagamento) {
        List<PagamentoAluno> pagamentos = getTodosPagamentosAlunos();
        int novoId = pagamentos.stream().mapToInt(PagamentoAluno::getId).max().orElse(0) + 1;
        PagamentoAluno novoPagamento = new PagamentoAluno(aluno, valorPago, dataPagamento);
        novoPagamento.setId(novoId);
        pagamentos.add(novoPagamento);
        salvarPagamentosAlunos(pagamentos);

        aluno.setSaldoDevedor(aluno.getSaldoDevedor().subtract(valorPago));
        alunoService.atualizarAluno(aluno);
    }

    public void excluirPagamento(PagamentoAluno pagamento) {
        List<PagamentoAluno> pagamentos = getTodosPagamentosAlunos();
        pagamentos.removeIf(p -> p.getId() == pagamento.getId());
        salvarPagamentosAlunos(pagamentos);

        Aluno aluno = pagamento.getAluno();
        aluno.setSaldoDevedor(aluno.getSaldoDevedor().add(pagamento.getValorPago()));
        alunoService.atualizarAluno(aluno);
    }

    public List<PagamentoAluno> getHistoricoPagamentos(Aluno aluno) {
        List<PagamentoAluno> historico = new ArrayList<>();
        for (PagamentoAluno p : getTodosPagamentosAlunos()) {
            if (p.getAluno().getLogin().equals(aluno.getLogin())) {
                historico.add(p);
            }
        }
        return historico;
    }

    // Métodos de Pagamento de Funcionário
    public List<PagamentoFuncionario> getTodosPagamentosFuncionarios() {
        File file = new File(PAGAMENTOS_FUNCIONARIOS_FILE_PATH);
        if (!file.exists() || file.length() == 0) return new ArrayList<>();
        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<PagamentoFuncionario>>() {}.getType();
            List<PagamentoFuncionario> pagamentos = gson.fromJson(reader, listType);
            return pagamentos != null ? pagamentos : new ArrayList<>();
        } catch (Exception e) {
            System.err.println("Falha ao ler o arquivo de pagamentos de funcionarios: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void salvarPagamentosFuncionarios(List<PagamentoFuncionario> pagamentos) {
        try (FileWriter writer = new FileWriter(PAGAMENTOS_FUNCIONARIOS_FILE_PATH)) {
            gson.toJson(pagamentos, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void registrarPagamentoFuncionario(PagamentoFuncionario pagamento) {
        List<PagamentoFuncionario> pagamentos = getTodosPagamentosFuncionarios();
        int novoId = pagamentos.stream().mapToInt(PagamentoFuncionario::getId).max().orElse(0) + 1;
        pagamento.setId(novoId);
        pagamentos.add(pagamento);
        salvarPagamentosFuncionarios(pagamentos);
    }
}