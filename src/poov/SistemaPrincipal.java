package poov;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import poov.dao.DoacaoDAO;
import poov.dao.DoadorDAO;
import poov.model.Doacao;
import poov.model.Doador;
import poov.model.Rh;
import poov.model.Situacao;
import poov.model.TipoSanguineo;

public class SistemaPrincipal {
    private static final Scanner s = new Scanner(System.in);
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        int opcao;
        do {
            System.out.println("\n--- SISTEMA DE DOAÇÃO ---");
            System.out.println("1 - Menu Doador\n2 - Menu Doação\n3 - Sair");
            opcao = lerInt();
            if (opcao == 1) menuDoador();
            else if (opcao == 2) menuDoacao();
        } while (opcao != 3);
    }

    private static int lerInt() {
        try { return Integer.parseInt(s.nextLine()); } catch (Exception e) { return -1; }
    }

    // ================= MENU DOADOR =================
    private static void menuDoador() {
        System.out.println("\n1-Cadastrar 2-Pesquisar 3-Alterar (Análise) 4-Remover 5-Voltar");
        int op = lerInt();
        switch(op) {
            case 1 -> cadastrarDoador();
            case 2 -> pesquisarDoador();
            case 3 -> alterarDoador();
            case 4 -> removerDoador();
        }
    }

    private static void cadastrarDoador() {
        Doador d = new Doador();
        System.out.print("Nome: "); d.setNome(s.nextLine());
        System.out.print("CPF: "); d.setCpf(s.nextLine());
        System.out.print("Contato: "); d.setContato(s.nextLine());
        
        System.out.println("Tipo (1-A 2-B 3-AB 4-O 5-DESC): ");
        d.setTipoSanguineo(TipoSanguineo.values()[lerInt()-1]);
        System.out.println("RH (1-POS 2-NEG 3-DESC): ");
        d.setRh(Rh.values()[lerInt()-1]);
        
        d.setSituacao(Situacao.ATIVO);
        d.setTipoERhCorretos(false);

        executarDAO(f -> { f.criarDoadorDAO().gravar(d); return null; });
        System.out.println("Cadastrado! ID: " + d.getCodigo());
    }

    private static void alterarDoador() {
        System.out.print("ID do Doador: ");
        long id = Long.parseLong(s.nextLine());
        executarDAO(f -> {
            DoadorDAO dao = f.criarDoadorDAO();
            Doador d = dao.buscar(id);
            if (d != null) {
                System.out.println("Deseja marcar como CORRETO após análise? (S/N)");
                if (s.nextLine().equalsIgnoreCase("S")) {
                    d.setTipoERhCorretos(true);
                    dao.atualizar(d);
                    System.out.println("Análise concluída!");
                }
            }
            return null;
        });
    }

    private static void pesquisarDoador() {
        System.out.println("1-ID 2-Nome 3-CPF");
        int op = lerInt();
        executarDAO(f -> {
            DoadorDAO dao = f.criarDoadorDAO();
            if (op == 1) System.out.println(dao.buscar(Long.parseLong(s.nextLine())));
            else if (op == 2) dao.buscarPeloNome(s.nextLine()).forEach(System.out::println);
            else if (op == 3) dao.buscarPeloCPF(s.nextLine()).forEach(System.out::println);
            return null;
        });
    }

    private static void removerDoador() {
        System.out.print("ID para remover: ");
        long id = Long.parseLong(s.nextLine());
        executarDAO(f -> {
            DoadorDAO dao = f.criarDoadorDAO();
            Doador d = dao.buscar(id);
            if (d != null) { d.setSituacao(Situacao.INATIVO); dao.atualizar(d); }
            return null;
        });
    }

    // ================= MENU DOAÇÃO =================
    private static void menuDoacao() {
        System.out.println("\n1-Cadastrar 2-Pesquisar 3-Voltar");
        int op = lerInt();
        if (op == 1) cadastrarDoacao();
        else if (op == 2) pesquisarDoacao();
    }

    private static void cadastrarDoacao() {
        System.out.print("ID do Doador: ");
        long id = Long.parseLong(s.nextLine());
        executarDAO(f -> {
            Doador d = f.criarDoadorDAO().buscar(id);
            if (d != null) {
                Doacao doa = new Doacao();
                doa.setDoador(d);
                doa.setData(LocalDate.now());
                doa.setHora(LocalTime.now());
                System.out.print("Volume (ml): ");
                doa.setVolume(Double.parseDouble(s.nextLine()));
                doa.setSituacao(Situacao.ATIVO);
                f.criarDoacaoDAO().gravar(doa);
                System.out.println("Doação registrada!");
            }
            return null;
        });
    }

    private static void pesquisarDoacao() {
        System.out.println("1-ID Doador 2-Nome Doador 3-Data (Ini/Fim)");
        int op = lerInt();
        executarDAO(f -> {
            DoacaoDAO dao = f.criarDoacaoDAO();
            if (op == 1) dao.buscarPeloCodigoDoador(Long.parseLong(s.nextLine())).forEach(System.out::println);
            else if (op == 2) dao.buscarPeloNomeDoador(s.nextLine()).forEach(System.out::println);
            else if (op == 3) {
                System.out.print("Data Ini (dd/mm/aaaa ou enter): ");
                String d1 = s.nextLine();
                System.out.print("Data Fim (dd/mm/aaaa ou enter): ");
                String d2 = s.nextLine();
                LocalDate ld1 = d1.isEmpty() ? null : LocalDate.parse(d1, fmt);
                LocalDate ld2 = d2.isEmpty() ? null : LocalDate.parse(d2, fmt);
                dao.buscarPorData(ld1, ld2).forEach(System.out::println);
            }
            return null;
        });
    }

    // Utilitário para gerenciar conexão
    @FunctionalInterface interface DAOAction<T> { T run(DAOFactory f) throws SQLException; }
    private static <T> void executarDAO(DAOAction<T> action) {
        DAOFactory f = new DAOFactory();
        try {
            f.abrirConexao();
            action.run(f);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            f.fecharConexao();
        }
    }
}
