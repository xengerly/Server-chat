import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class EchoServer {
    public static  void main(String[] args) throws IOException {
        // Определяем порт, который будет слушать сервер
        int port = 12345;

        try{
          // Шаг 1 : Создаем ServerSocket
          ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Многопоточный сервер 3.0 запущен на порту " + port);
            System.out.println("Ожидаем подключение клиентов...");

            // Шаг 2 : Бесконечный цикл для принятия подключений
            int clientCount = 0;

            while (true){
                //accept() блокирует выполнение , пока не подключится клиент
                Socket clientSocket = serverSocket.accept();
                clientCount++;

                System.out.println("\n===Клиент №" + clientCount + " подключен ===");
                System.out.println("Адрес : " + clientSocket.getInetAddress());
                System.out.println("Порт клиента : " + clientSocket.getPort());

                // Шаг 3 : Создаем обработчик для этого клиента
                ClientHandler clientHandler = new ClientHandler(clientSocket);

                // Шаг 4 : Создаем и запускаем поток для обработчика
                Thread clientThread = new Thread(clientHandler);
                clientThread.start(); // Запускаем новый поток

                System.out.println("Создан новй поток для клиента. ID потока :"
                        + clientThread.getId());
                System.out.println("Активные потоки : " + Thread.activeCount());
                System.out.println("Ожидаем новых подключений...\n");

                //serverSocket.close(); - это код никогда не выполнится из за бесконечного цикла
            }
        }catch (IOException e){
            System.out.println("Ошибка сервера : " + e.getMessage());
        }

    }
}