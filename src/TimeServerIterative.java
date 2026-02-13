import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class TimeServerIterative {

    public static String filePredefinito = "tcp_udp.mp3";

    public static void main(String[] args) {
        int port = 9876;
        try (DatagramSocket socket = new DatagramSocket(port)) {
            System.out.println("Server UDP (Single Thread) avviato sulla porta " + port);

            byte[] receiveBuffer = new byte[1024];

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);

                socket.receive(receivePacket);

                InetAddress clientAddress = receivePacket.getAddress();
                int clientPort = receivePacket.getPort();

                System.out.println("Richiesta da: " + clientAddress + ":" + clientPort);
                File file = new File(filePredefinito);


                byte[] nameBuffer = filePredefinito.getBytes();
                socket.send(new DatagramPacket(nameBuffer, nameBuffer.length, clientAddress, clientPort));

                if (file.exists()) {
                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] fileBuffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = fis.read(fileBuffer)) != -1) {
                            socket.send(new DatagramPacket(fileBuffer, bytesRead, clientAddress, clientPort));
                            Thread.sleep(2);
                        }
                        socket.send(new DatagramPacket(new byte[0], 0, clientAddress, clientPort));
                        System.out.println("File " + filePredefinito + " inviato con successo.");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    System.out.println("Errore: Il file " + filePredefinito + " non esiste sul disco.");
                }

                System.out.println("Risposta inviata a " + clientAddress + ":" + clientPort);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
