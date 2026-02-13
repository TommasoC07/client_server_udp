import java.io.FileOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class TimeClient {

    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 9876;

        try (DatagramSocket socket = new DatagramSocket();
             Scanner scanner = new Scanner(System.in)) {

            socket.setSoTimeout(10000);
            InetAddress address = InetAddress.getByName(hostname);

            System.out.println("Client di Richiesta Canzoni Avviato");

            byte[] sendBuffer = "SONG_REQUEST".getBytes();
            DatagramPacket packetToSend = new DatagramPacket(
                    sendBuffer, sendBuffer.length, address, port);

            socket.send(packetToSend);

            byte[] nameBuffer = new byte[1024];
            DatagramPacket namePacket = new DatagramPacket(nameBuffer, nameBuffer.length);
            socket.receive(namePacket);
            String fileName = new String(namePacket.getData(), 0, namePacket.getLength());

            System.out.println("Ricezione file: " + fileName);

            try (FileOutputStream fos = new FileOutputStream("scaricato_" + fileName)) {
                byte[] receiveBuffer = new byte[4096];
                while (true) {
                    DatagramPacket packetReceived = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                    socket.receive(packetReceived);

                    if (packetReceived.getLength() == 0) break;

                    fos.write(packetReceived.getData(), 0, packetReceived.getLength());
                }
                System.out.println("Canzone scaricata dal server: " + fileName + "\n");
            } catch (IOException e) {
                System.err.println("Errore durante la ricezione dei dati.");
            }

        } catch (IOException e) {
            System.err.println("Errore: Il server non ha risposto o file non trovato.");
        }
    }
}
