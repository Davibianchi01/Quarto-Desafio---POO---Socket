import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;

public class ClienteSocket {
    public static void main(String[] args) throws IOException {
        Scanner entrada = new Scanner(System.in);
        Socket cliente = new Socket("127.0.0.1", 7000);
        System.out.println("Conectado ao servidor.");

        PrintStream saida = new PrintStream(cliente.getOutputStream());
        BufferedReader dados = new BufferedReader(new InputStreamReader(cliente.getInputStream()));

        while (true) {
            System.out.println("\nEscolha uma opção:");
            System.out.println("1 - Cadastrar evento");
            System.out.println("2 - Listar eventos com fuso horário");
            System.out.println("0 - Sair");
            System.out.print("> ");
            String opcao = entrada.nextLine();

            if (opcao.equals("0")) {
                break;
            } else if (opcao.equals("1")) {
                System.out.print("Descrição: ");
                String descricao = entrada.nextLine();
                System.out.print("Local: ");
                String local = entrada.nextLine();
                System.out.print("Data e hora com fuso (ex: 2025-10-07T15:00-03:00): ");
                String data = entrada.nextLine();

                String msg = descricao + ";" + local + ";" + data;
                saida.println(msg);
            } else if (opcao.equals("2")) {
                System.out.print("Informe o fuso horário (ex: America/Sao_Paulo): ");
                String fuso = entrada.nextLine();
                saida.println("LISTAR_FUSO:" + fuso);
            }

            // Ler resposta do servidor
            String linha;
            while ((linha = dados.readLine()) != null) {
                if (linha.startsWith("=== Fim")) break;
                System.out.println(linha);
            }
        }

        cliente.close();
        entrada.close();
    }
}
