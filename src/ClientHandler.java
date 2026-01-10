import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

// CopyOnWriteArrayList - потокобезопасный список
// Подходит для ситуаций , когда чтение происходит часто , а запись редко

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private BufferedReader in;
    private PrintWriter out;
    private String clientAddress;

    // Статическое поле - ОБЩЕЕ  для всех экземпляров ClientHandler
    private static CopyOnWriteArrayList<ClientHandler> allClients = new
            CopyOnWriteArrayList<>();

    // Конструктор
    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        this.clientAddress = socket.getInetAddress() + ":" + socket.getPort();
    }

    @Override
    public void run() {
        try {
            // 1. Получаем потоки для общения
            in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );
            out = new PrintWriter(
                    clientSocket.getOutputStream(), true
            );

            // 2.Добавляем текущего клиента в общий список
            allClients.add(this);
            System.out.println("Клиент подключился : " + clientAddress);
            System.out.println("Всего клиентов онлайн : " + allClients.size());

            // 3. Отправляем приветствие новому клиенту
            out.println("=== Добро пожаловать в чат ! ===");
            out.println("Сейчас в чате : " + (allClients.size() - 1) + " других участников");
            out.println("Для выхода введите '/exit'");
            out.println("=============================");

            // 4. Уведомляем всех о новом участнике (кроме самого нового)
            //broadcastSystemMessage("Пользователь " + clientAddress + " вошел в чат",this);

            String clientMessage;
            while ((clientMessage = in.readLine()) != null) {
                System.out.println("[ " + clientAddress + " ] : " + clientMessage);

                // Проверяем команду выхода
                if ("exit".equalsIgnoreCase(clientMessage.trim())) {
                    out.println("Вы покинули чат. До свидания !");
                    break;
                }

                // Рассылаем сообщение всем другим клиентам
                if (!clientMessage.trim().isEmpty()) {
                    broadcastMessage(clientMessage, this);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка с клиентом " + clientAddress + ": " + e.getMessage());
        } finally {
            // 6. Удаляем клиента из списка и закрываем соединение
            removeClient();
        }
    }

    // Метод для отправки всем КРОМЕ отправителя
    private void broadcastMessage(String message, ClientHandler sender) {
        for (ClientHandler client : allClients){
            if (client != sender){
                client.out.println("[" + sender.clientAddress + "] : " + message);
            }
        }
    }

    // Метод для системных сообщений (когда кто то вошел/вышел)
    private void broadcastSystemMessage(String message , ClientHandler excludedClient){
        for (ClientHandler client : allClients){
            if (client != excludedClient){
                client.out.println("[СИСТЕМА] : " + message);
            }
        }
    }
    private void removeClient () {
        allClients.remove(this);
        System.out.println("Клиент отключился : " + clientAddress);
        System.out.println("Осталось клиентов : " + allClients.size());

        // Уведомляем остальных о выходе
        broadcastSystemMessage("Пользователь " + clientAddress + " вышел из чата",null);

        // Закрываем ресурсы
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (clientSocket != null && clientSocket.isClosed()){
                clientSocket.close();
            }
        }catch (IOException e){
            System.out.println("Ошибка при закрытии ресурсов : " + e.getMessage());
        }
    }
    public String getClientAddress() {
        return clientAddress;
    }
}
