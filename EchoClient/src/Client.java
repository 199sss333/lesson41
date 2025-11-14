import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private final int port;
    private final String host;

    private Client(int port, String host) {
        this.port = port;
        this.host = host;
    }

    public static Client connectToServer(int port) {
        String host = "127.0.0.1";
        return new Client(port, host);
    }

    public void run(){
        System.out.println("напиши bye 'чтобы выйти");

        try(Socket socket = new Socket(host, port)) {
            Scanner scanner = new Scanner(System.in);
            OutputStream outputStream = socket.getOutputStream();
            PrintWriter printWriter = new PrintWriter(outputStream);

            try(scanner,printWriter){

            }
        }
    }
}
