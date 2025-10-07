import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ServidorSocket {

    static class Evento {
        String descricao;
        String local;
        ZonedDateTime dataEvento;
        ZonedDateTime dataCadastro;

        Evento(String descricao, String local, ZonedDateTime dataEvento, ZonedDateTime dataCadastro) {
            this.descricao = descricao;
            this.local = local;
            this.dataEvento = dataEvento;
            this.dataCadastro = dataCadastro;
        }

        @Override
        public String toString() {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm z");
            return String.format("Evento: %s | Local: %s | Data Evento: %s | Cadastro: %s",
                    descricao, local, dataEvento.format(fmt), dataCadastro.format(fmt));
        }
    }

    private static List<Evento> eventos = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        ServerSocket servidor = new ServerSocket(7000);
        System.out.println("Servidor iniciado na porta 7000...");

        while (true) {
            Socket conexao = servidor.accept();
            System.out.println("Cliente conectado: " + conexao.getInetAddress());

            new Thread(() -> handleClient(conexao)).start();
        }
    }

    private static void handleClient(Socket conexao) {
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(conexao.getInputStream()));
             PrintStream saida = new PrintStream(conexao.getOutputStream())) {

            String linha;
            while ((linha = entrada.readLine()) != null) {

                if (linha.startsWith("LISTAR_FUSO:")) {
                    String zoneId = linha.substring("LISTAR_FUSO:".length()).trim();
                    listarEventosComFuso(saida, zoneId);
                    continue;
                }

                String[] partes = linha.split(";");
                if (partes.length != 3) {
                    saida.println("Formato inválido. Use: descricao;local;dataEvento");
                    continue;
                }

                String descricao = partes[0].trim();
                String local = partes[1].trim();
                ZonedDateTime dataEvento;
                try {
                    dataEvento = ZonedDateTime.parse(partes[2].trim());
                } catch (Exception e) {
                    saida.println("Data inválida. Use o formato ISO ex: 2025-10-07T15:00-03:00");
                    continue;
                }

                boolean existe = eventos.stream().anyMatch(ev -> ev.descricao.equalsIgnoreCase(descricao));
                if (existe) {
                    saida.println("Evento já cadastrado: " + descricao);
                } else {
                    Evento novo = new Evento(descricao, local, dataEvento, ZonedDateTime.now());
                    eventos.add(novo);
                    saida.println("Evento cadastrado com sucesso!");
                }

                saida.println("=== Lista de eventos cadastrados ===");
                for (Evento ev : eventos) {
                    saida.println(ev.toString());
                }
                saida.println("=== Fim da lista ===");
            }

        } catch (IOException e) {
            System.out.println("Erro com cliente: " + e.getMessage());
        } finally {
            try { conexao.close(); } catch (IOException ignored) {}
        }
    }

    private static void listarEventosComFuso(PrintStream saida, String zoneId) {
        try {
            ZoneId novoFuso = ZoneId.of(zoneId);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm z");

            saida.println("=== Eventos no fuso: " + zoneId + " ===");
            for (Evento ev : eventos) {
                ZonedDateTime convertido = ev.dataEvento.withZoneSameInstant(novoFuso);
                saida.println(String.format("%s | Local: %s | Data: %s",
                        ev.descricao, ev.local, convertido.format(fmt)));
            }
            saida.println("=== Fim ===");
        } catch (Exception e) {
            saida.println("Fuso horário inválido. Ex: America/Sao_Paulo");
        }
    }
}