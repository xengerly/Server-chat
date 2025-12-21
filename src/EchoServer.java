import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class EchoServer {
    public static void main(String[] args) throws IOException {
        // Определяем порт, который будет слушать сервер
        int port = 12345;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            //Шаг 1: Создаем ServerSocket
            System.out.println("Сервер 2.0 запущен на порту " + port);
            System.out.println("Ожидаем подключеие клиента...");

            //Шаг 2: Принимаем подключение (блокирующая операция)
            //accept() блокирует программу , пока не будет подключиние
            Socket clientSocket = serverSocket.accept();
            System.out.println("Клиент подключен : " + clientSocket.getInetAddress());

            //Шаг 3: Создаем потоки для общения
            //Получаем входной и выходной потоки для общения с клиентом
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(
                            clientSocket.getInputStream()
                    )
            );
            PrintWriter out = new PrintWriter(
                    clientSocket.getOutputStream(),
                    true
            );
            //Шаг 4: Основной цикл общения с клиентом
            //Читаем строку от клиента
            String clientMessage;
            System.out.println("Начинаем диалог с клиентом...");

            //Цикл while будет вылопняться до тех пор , пока :
            //1.Клиент не отправит "exit"
            //2.Соединение не будет разорвано(in.readLine() вернет null)
            while ((clientMessage = in.readLine()) != null){
                System.out.println("Клиент сказал : " + clientMessage);
                out.println("Эхо : " + clientMessage);
                //Проверяем , не хочет ли клиент выйти
                if ("exit".equalsIgnoreCase(clientMessage)){
                    System.out.println("Клиент запросил выход");
                    out.println("До свидания ! Соединение будет закрыто.");
                    break;
                }

            }
            // Если не "exit" , отправляет эхо-ответ
            //Отправляем обратно ту же строку(эхо)
            out.println("Эхо : " + clientMessage);
            System.out.println("Отправленто эхо: " + clientMessage);

            //Шаг 5: Закрывает соединения ()
            System.out.println("Закрываем соединение...");
            in.close();
            out.close();
            clientSocket.close();
            serverSocket.close();
            System.out.println("Сервер завершает работу");

        } catch (IOException e) {
            System.err.println("Ошибка в  работе сервера : " + e.getMessage());
        }
    }
}