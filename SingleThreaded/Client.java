import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class Client {
    private static final int PORT = 8010;
    private static final String HOST = "localhost";
    
    public void run() throws UnknownHostException, IOException {
        Socket socket = null;
        PrintWriter toServer = null;
        BufferedReader fromServer = null;
        BufferedReader userInput = null;
        
        try {
            // Connect to server
            System.out.println("Connecting to server at " + HOST + ":" + PORT + "...");
            InetAddress address = InetAddress.getByName(HOST);
            socket = new Socket(address, PORT);
            System.out.println("Connected to server successfully!");
            
            // Setup streams
            toServer = new PrintWriter(socket.getOutputStream(), true);
            fromServer = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            userInput = new BufferedReader(new InputStreamReader(System.in));
            
            // Send initial message
            toServer.println("Hello from the client");
            System.out.println("Sent: Hello from the client");
            
            // Read server response
            String serverResponse = fromServer.readLine();
            if (serverResponse != null) {
                System.out.println("Server response: " + serverResponse);
            }
            
            // Interactive mode - allow user to send messages
            System.out.println("\nEnter messages to send to server (type 'quit' to exit):");
            String userMessage;
            while ((userMessage = userInput.readLine()) != null && !userMessage.equalsIgnoreCase("quit")) {
                // Send message to server
                toServer.println(userMessage);
                System.out.println("Sent: " + userMessage);
                
                // Read and display server response
                String response = fromServer.readLine();
                if (response != null) {
                    System.out.println("Server response: " + response);
                } else {
                    System.out.println("No response from server");
                    break;
                }
                
                System.out.print("Enter message: ");
            }
            
            System.out.println("Disconnecting from server...");
            
        } catch (UnknownHostException e) {
            System.err.println("Unknown host: " + HOST);
            throw e;
        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
            throw e;
        } finally {
            // Close all resources
            closeQuietly(userInput);
            closeQuietly(fromServer);
            closeQuietly(toServer);
            closeQuietly(socket);
            System.out.println("Disconnected from server");
        }
    }
    
    private void closeQuietly(Closeable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (IOException e) {
                System.err.println("Error closing resource: " + e.getMessage());
            }
        }
    }
    
    private void closeQuietly(Socket socket) {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        try {
            Client client = new Client();
            client.run();
        } catch (UnknownHostException e) {
            System.err.println("Host not found. Please check the server address.");
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Connection failed. Make sure the server is running.");
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
