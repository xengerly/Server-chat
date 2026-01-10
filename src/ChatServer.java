import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    public static  void main(String[] args) throws IOException {
        // Определяем порт, который будет слушать сервер
        int port = 12345;

        // Используем try-with-resources для автоматического закрытия ServerSocket
        try (ServerSocket serverSocket = new ServerSocket(port)){
            System.out.println("╔══════════════════════════════════════╗");
            System.out.println("║     ЧАТ-СЕРВЕР 4.0 ЗАПУЩЕН           ║");
            System.out.println("║     Порт: " + port + "                         ║");
            System.out.println("║     Ожидаем подключения...          ║");
            System.out.println("╚══════════════════════════════════════╝\n");

            int clientCounter = 0;

            // Основной цикл приема подключений
            while(true){
                // Ожидаем подключения клиента
                Socket clientSocket = serverSocket.accept();
                clientCounter++;

                System.out.println("════════════════════════════════════════");
                System.out.println("Подключен # " + clientCounter);
                System.out.println("Клиент : " + clientSocket.getInetAddress()
                + ":" + clientSocket.getPort());
                System.out.println("════════════════════════════════════════\n");

                // Создаем и запускаем обработчик клиента
                ClientHandler clientHandler = new ClientHandler(clientSocket);
                Thread clientThread = new Thread(clientHandler);
                clientThread.setDaemon(true); // Поток демон (завершится с основной программой)

                clientThread.start();
            }
        }catch (IOException e){
            System.out.println("Ошибка при принятии подключения : " + e.getMessage());
        }
    }
}