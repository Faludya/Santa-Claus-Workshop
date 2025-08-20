package Common;

/*This class ensures that the gifts from the buffer are taken by Santa */
public class SantaClaus extends Thread {
	private GiftBuffer giftBuffer;

	public SantaClaus(GiftBuffer giftQueue) {
		this.giftBuffer = giftQueue;
	}

	public void run() {
		while (true) {
			int gift = giftBuffer.receiveGift();
		}
	}
}
