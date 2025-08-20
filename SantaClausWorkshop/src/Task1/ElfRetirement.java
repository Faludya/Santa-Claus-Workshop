package Task1;

/*This thread will release the permit for an elf to retire and sleep*/
public class ElfRetirement extends Thread {
	public void run() {
		while (true) {
			Workshop.elfRetireSemaphore.release();
			try {
				Thread.sleep(800);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
}
