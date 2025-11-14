import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;

public class Server {
    private final int port;

    private Server(int port) {
        this.port = port;
    }

    public static Server bindToServer(int port) {
        return new Server(port);
    }

    public void run() {
        try (ServerSocket server = new ServerSocket(port)) {
            try (Socket socket = server.accept()) {
                handle(socket);

            }
        } catch (IOException e) {
            System.out.printf("вероятнее всего порт %s занят.%n", port);
            e.printStackTrace();
        }
    }

    private void handle(Socket socket) throws IOException {
        InputStream inputStream = socket.getInputStream();
        InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
        OutputStream outputStream = socket.getOutputStream();
        PrintWriter out = new PrintWriter(outputStream, true);

        Map<String, Function<String, String>> commands = Map.of(
                "date", msg -> LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                "time", msg -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                "reverse", msg -> new StringBuilder(msg).reverse().toString(),
                "upper", msg -> msg.toUpperCase(),
                "bye", msg -> {
                    System.out.println("сервер заверщает работу");
                    return null;
                }
        );

        try (Scanner scanner = new Scanner(inputStreamReader)) {
            while (true) {
                String message = scanner.nextLine().trim();
                System.out.printf("got message %s%n", message);
                String response = commands.entrySet().stream()
                        .filter(entry -> message.toLowerCase().startsWith(entry.getKey()))
                        .findFirst()
                        .map(entry -> entry.getValue().apply(
                                message.substring(entry.getKey().length()).trim()
                        ))
                        .orElse(message);

                out.println(response);
            }
        }
    }
}
