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
            System.out.println("Сервер запущен и ожидает подключиние....");

            //accept() блокирует программу , пока не будет подключиние
            Socket clientSocket = serverSocket.accept();
            System.out.println("Клиент подключен : " + clientSocket.getInetAddress());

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
            //Читаем строку от клиента
            String message = in.readLine();
            System.out.println("Получено от клиента : " + message);

            //Отправляем обратно ту же строку(эхо)
            out.println("Эхо : " + message);

            clientSocket.close();
            System.out.println("Соединение с клиентом закрыто");
        } catch (IOException e) {
            System.err.println("Ошибка в  работе сервера : " + e.getMessage());
        }
    }
}