package Common;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Random;

/*Each reindeer represents a thread. The gifts are sent to Santa via the TCP protocol */
public class Reindeer extends Thread {
	private int id;
	private GiftBuffer giftBuffer;
	private Factory factories[];

	public Reindeer(int id, GiftBuffer giftBuffer, Factory factories[]) {
		this.factories = factories;
		this.id = id;
		this.giftBuffer = giftBuffer;
	}

	public void run() {
		while (true) {
			int gift = getGiftFromFactory(); // take the gifts from the factory
			// if it received gift from the factory
			if (gift != 0) {
				System.out.println("Reindeer #" + id + " received gift ~" + gift + "~");
				giveGiftToSanta(gift); // sent the gifts to Santa
			}

			// Sleep for 10-30 milliseconds
			Random rand = new Random();
			long sleepTime = rand.nextInt(30) + 10;
			try {
				Thread.sleep(sleepTime);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}

	private void giveGiftToSanta(int gift) {
		// sent the gift into the buffer
		giftBuffer.giveGift(gift);
		String message = new String("Santa received gift ~" + gift + "~ from Reindeer  #" + id);
		TCPClient(message);
	}

	private int getGiftFromFactory() {
		Random rand = new Random();
		// choose a random factory to take the gifts
		int factory = rand.nextInt(Workshop.noFactories);
		// ask the chosen factory to sent the gifts
		return factories[factory].getGift();
	}

	// TCP protocol used to sent the gift to Santa
	private void TCPClient(String message) {
		Socket s = null;
		try {
			int serverPort = 6789;
			s = new Socket("localhost", serverPort);
			DataInputStream in = new DataInputStream(s.getInputStream());
			DataOutputStream out = new DataOutputStream(s.getOutputStream());
			out.writeUTF(message); // UTF is a string encoding.
			String data = in.readUTF();
			System.out.println("Received: " + data);
		} catch (UnknownHostException e) {
			System.out.println("Socket:" + e.getMessage());
		} catch (EOFException e) {
			System.out.println("EOF:" + e.getMessage());
		} catch (IOException e) {
			System.out.println("readline:" + e.getMessage());
		} finally {
			if (s != null)
				try {
					s.close();
				} catch (IOException e) {
					System.out.println("close:" + e.getMessage());
				}
		}
	}
}
