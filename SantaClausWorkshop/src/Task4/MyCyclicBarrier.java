package Task4;

import java.util.concurrent.Semaphore;

public class MyCyclicBarrier {
	private int parties;
	private int count = 0; // number of current thread waiting for the barrier
	static Semaphore mutex, semaphore;

	public MyCyclicBarrier(int parties) {
		this.parties = parties;
		mutex = new Semaphore(1); // the mutex can be used by only one thread a a time
		semaphore = new Semaphore(0); // blocking semaphores of 0 permits
	}

	/*
	 * checks the number of threads currently using the barrier if they are less
	 * than the designated number of parties, they acquire the blocking semaphore
	 * otherwise they are released
	 */
	public void await() {
		try {
			mutex.acquire();
			count++;
			//if not all elves are on the diagonal
			if (count < parties) {
				mutex.release(); //release mutex
				semaphore.acquire(); //acquire blocking semaphore
			} else {
				for (int i = 0; i < parties; i++) {
					semaphore.release();
				}
				count = 0; //reset the counter
				mutex.release();
			}
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
