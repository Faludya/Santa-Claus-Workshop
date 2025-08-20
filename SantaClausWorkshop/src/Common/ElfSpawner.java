package Common;

import java.util.Random;
import java.util.concurrent.locks.ReentrantLock;

/*This class will try to spawn an elf every 0.5-1 seconds */
public class ElfSpawner extends Thread {
	private Factory factory;

	public ElfSpawner(Factory factory) {
		this.factory = factory;
	}

	public void run() {

		while (true) {
			Random rand = new Random();
			long delay = rand.nextInt(500) + 500;
			try {
				Thread.sleep(delay);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			// try to spawn elf after a sleep period
			spawnElf();
		}
	}

	private void spawnElf() {
		// elves are not allowed to move while one is being created
		ReentrantLock factoryLock = factory.getFactoryLock();
		factoryLock.lock();

		int factorySize = factory.getSize();
		// an elf can be added only when there are less than half than the factory size
		if (factory.getNoElves() != factorySize / 2) {
			// no other thread is allowed to access the noTotalElves variable
			ReentrantLock elvesCounterLock = Workshop.getElvesCounterLock();
			elvesCounterLock.lock();

			// try to create a new elf
			if (factory.createElf()) {
				Workshop.noTotalEvles++;
			}
			elvesCounterLock.unlock();
		}
		factoryLock.unlock();
	}

}
