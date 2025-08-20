package Task2;

import java.util.ArrayList;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class DiagonalSemaphore {
	
	private int size;
	private ArrayList<Semaphore> semaphoreList = new ArrayList<Semaphore>(); //list of semaphores
	private Semaphore barierSemaphore; //common barrier semaphore
	private Lock diagonalLock; 
	
	public DiagonalSemaphore(int size) {
		this.size = size / 2; //the maximum number of elves is half the factory size
		barierSemaphore = new Semaphore(this.size);
		diagonalLock = new ReentrantLock();
	}
	
	/*when an elf steps on the diagonal they will create a semaphore with 0 permits 
	 * when the common semaphore reaches 0 permits it will wake all the elves*/
	public void acquire(int elfId) {
		System.out.println("Elf" + elfId + " is sleeping on the diagonal");
		
		diagonalLock.lock();
		int index = semaphoreList.size(); 
		semaphoreList.add(new Semaphore(0));
		
		diagonalLock.unlock();
		try {
			barierSemaphore.acquire(); //acquire permit from the main semaphore
		}catch(InterruptedException e) {
			e.printStackTrace();
		}
		
		//the last elf will releaase all the other elves
		if(barierSemaphore.availablePermits() == 0) { 
			for(Semaphore semaphore : semaphoreList) {
				semaphore.release();
			}
		}
		try {
			semaphoreList.get(index).acquire();
		}catch(InterruptedException e) {
			e.printStackTrace();
		}
		
		barierSemaphore.release();
		System.out.println("Elf " + elfId + " woke up from the diagonal");
		semaphoreList.clear();
	}
}
