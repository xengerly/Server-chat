import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket clientSocket;  // Сокет для общения с клиентом
    private BufferedReader in;    // Поток для чтения от клиента
    private PrintWriter out;      // Поток для записики клиенту


    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try {
            // Шаг 1 : Получаем потоки для общения с клиентом
            in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );
            out = new PrintWriter(clientSocket.getOutputStream(), true);

            // Шаг 2 : Привествуем клиента
            System.out.println("Обработчик запущенн для клиента : "
                    + clientSocket.getInetAddress());
            out.println("Добро пожаловать на сервер ! Для выхода введите 'exit'");

            // Шаг 3 : Основной цикл обработки сообщений клиента
            String clientMessage;
            while ((clientMessage = in.readLine()) != null) {
                System.out.println("Клиент " + clientSocket.getInetAddress()
                        + " сказал : " + clientMessage);

                // Проверяем , не хочет ли клиент выйти
                if ("exit".equalsIgnoreCase(clientMessage)) {
                    System.out.println("Клиент " + clientSocket.getInetAddress()
                            + " запросил выход");
                    out.println("До свидания !");
                    break;
                }
            }
            // Отправляем эхо-ответ
            out.println("Эхо : " + clientMessage);

            // Шаг 4 : Закрываем соединение
            System.out.println("Закрываем соединение с клиентом : "
                    + clientSocket.getInetAddress());
            in.close();
            out.close();
            clientSocket.close();
        } catch (IOException e) {
            System.out.println("Ошибка в обработчике клиента "
                    + clientSocket.getInetAddress() + ": " + e.getMessage());
        }
    }
}
