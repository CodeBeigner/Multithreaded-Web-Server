import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;

public class Client {

    public Runnable getRunnable(){
        return new Runnable() {
            @Override
            public void run(){
                int port = 8010;
                try{
                    InetAddress address = InetAddress.getByName("localhost");
                    Socket socket = new Socket(address, port);
                    try(
                        PrintWriter toSocket = new PrintWriter(socket.getOutputStream(), true);
                        BufferedReader fromSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()))
                    ){
                        toSocket.println("Hello from the client "+ socket.getLocalSocketAddress());
                        String line = fromSocket.readLine();
                        System.out.println("Response from the server " + line);
                    }catch(IOException ex){
                        ex.printStackTrace();
                    }
                }catch (IOException ex){
                    ex.printStackTrace();
                }
            }
        };
    }
    
    public static void main(String[] args){
        System.out.println("Starting multithreaded client...");
        Client client = new Client();
        for(int i=0; i<100; i++){
            try{
                Thread thread = new Thread(client.getRunnable());
                thread.setName("Client-" + (i + 1));
                thread.start();
                System.out.println("Started client thread: " + thread.getName());
                
                // Small delay between thread starts
                Thread.sleep(100);
            }catch(Exception e){
                System.err.println("Error starting client thread " + (i + 1) + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("All client threads started. Press Enter to exit...");
        try {
            System.in.read();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
