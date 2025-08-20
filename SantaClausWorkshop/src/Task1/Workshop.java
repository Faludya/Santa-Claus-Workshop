package Task1;

import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

/*This class acts like a "factory" for the entire code. Here are created and started the threads */
public class Workshop {

	public static int noFactories;
	public static int noReindeers;
	public static volatile int noTotalEvles = 1; // used to give individual id's to each elf
	private GiftBuffer giftBuffer;
	private Factory factories[];
	private ElfSpawner elfSpawners[];
	private Reindeer reindeers[];
	private static ReentrantLock elvesCounterLock = new ReentrantLock(); // lock used when incrementing noTotalElves
	//Variables needed to retire an elf
	public static volatile Semaphore elfRetireSemaphore = new Semaphore(0); 
	private ElfRetirement elfRetire = new ElfRetirement();
	
	public Workshop(GiftBuffer giftQueue) {
		this.giftBuffer = giftQueue;
	}

	public void createFactories() {
		Random rand = new Random();
		noFactories = rand.nextInt(3) + 2; // random number between 5 and 2
		noReindeers = rand.nextInt(10) + 8; // random number between 8 and 18

		factories = new Factory[noFactories];
		elfSpawners = new ElfSpawner[noFactories];
		reindeers = new Reindeer[noReindeers];

		System.out.println("*********************************");
		System.out.println("The workshop has " + noFactories + " factories\t*");
		System.out.println("The workshop has " + noReindeers + " reindeers\t*");

		// create a list of threads for factories and spawners
		for (int i = 0; i < noFactories; ++i) {
			int N = rand.nextInt(400) + 100; // size of the factory map, between 100 and 500
			factories[i] = new Factory(i + 1, N);
			elfSpawners[i] = new ElfSpawner(factories[i]);
			System.out.println("Factory " + (i + 1) + " has N = " + N + "\t\t*");
		}

		System.out.println("*********************************");

		// create a list of threads for reindeer
		for (int i = 0; i < noReindeers; ++i) {
			reindeers[i] = new Reindeer(i + 1, giftBuffer, factories);
		}

		// start each factory and spawner thread
		for (int i = 0; i < noFactories; ++i) {
			elfSpawners[i].start();
			factories[i].start();
		}

		// start each reindeer thread
		for (int i = 0; i < noReindeers; ++i) {
			reindeers[i].start();
		}
		
		//begin the thread to retire elves
		elfRetire.start();
	}

	public static ReentrantLock getElvesCounterLock() {
		return elvesCounterLock;
	}
}
