package Common;

public class Main {
	public static void main(String[] args) {

		GiftBuffer giftBuffer = new GiftBuffer(); // queue for gift transferring
		SantaClaus Santa = new SantaClaus(giftBuffer);
		Workshop workshop = new Workshop(giftBuffer);

		workshop.createFactories();
		Santa.start(); // Santa can start receiving gifts
	}
}
