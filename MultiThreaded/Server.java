import java.io.*;
import java.net.*;

public class Server {
    private static volatile boolean running = true;
    private static ServerSocket serverSocket = null;

    public static void run() throws IOException {
        int port = 8010;
        
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setSoTimeout(20000);
            System.out.println("Server is running on port " + port);
            
            while (running) {
                try {
                    System.out.println("Waiting for client connection...");
                    Socket acceptedConnection = serverSocket.accept();
                    System.out.println("Client connected from: " + acceptedConnection.getRemoteSocketAddress());
                    
                    handleClient(acceptedConnection);
                    
                } catch (java.net.SocketTimeoutException e) {
                    // Timeout is expected, continue listening
                    continue;
                } catch (IOException e) {
                    if (running) {
                        System.err.println("Error accepting client connection: " + e.getMessage());
                    }
                }
            }
        } finally {
            closeServer();
        }
    }
    
    private static void handleClient(Socket clientSocket) {
        // Create a new thread for each client
        Thread clientThread = new Thread(() -> {
            PrintWriter toClient = null;
            BufferedReader fromClient = null;
            
            try {
                toClient = new PrintWriter(clientSocket.getOutputStream(), true);
                fromClient = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                
                // Read client message
                String clientMessage = fromClient.readLine();
                System.out.println("Received from client: " + clientMessage);
                
                // Send response to client
                toClient.println("Hello from the server! Your message was: " + clientMessage);
                
            } catch (IOException e) {
                System.err.println("Error handling client: " + e.getMessage());
            } finally {
                // Close client resources
                closeQuietly(fromClient);
                closeQuietly(toClient);
                closeQuietly(clientSocket);
            }
        });
        
        // Start the client thread
        clientThread.start();
        System.out.println("New thread started for client: " + clientThread.getName());
    }
    
    private static void closeQuietly(Closeable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (IOException e) {
                System.err.println("Error closing resource: " + e.getMessage());
            }
        }
    }
    
    private static void closeQuietly(Socket socket) {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    }
    
    private static void closeServer() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                System.out.println("Server socket closed successfully");
            } catch (IOException e) {
                System.err.println("Error closing server socket: " + e.getMessage());
            }
        }
    }
    
    // Shutdown hook for graceful termination
    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nShutting down server...");
            closeServer();
        }));
    }

    public static void main(String[] args) {
        try {
            run();
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}