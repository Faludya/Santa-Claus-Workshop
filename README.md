# 🎅 Santa’s Workshop — Concurrent Systems Simulation (Java)

A multithreaded simulation of Santa’s Workshop built in Java.  
It models **factories**, **elves**, **reindeer**, and **Santa** interacting concurrently with proper synchronization (locks, semaphores, barriers) and a small **TCP client/server** for gift delivery.

---

## 🎯 What it Simulates

- **Workshop** spawns a random number of **factories** (2–5), each with an `N x N` grid (N ∈ [100..500]).
- **Elves** spawn over time (every 500–1000 ms), each at a unique grid cell.  
  They move (L/R/U/D), create a **gift** on each move, rest briefly, and report their position.
- **Reindeer** read gifts from factories (up to **10** reindeer concurrently per factory) and push them through a **buffer** to **Santa** over **TCP**.
- **Santa** consumes gifts from the buffer.
- Hard concurrency constraints ensure:
  - no two elves share the same cell,
  - atomic updates to factory maps, elf lists, and gift lists,
  - controlled reader concurrency for reindeer.

---

## 🧩 Key Concurrency Concepts Used

- **Locks**:  
  - Factory grid updates (movement + spawn)  
  - Elves list (spawn/report)  
  - Gifts list (elf produce / reindeer consume)
- **Semaphores**:  
  - Cap reindeer concurrent reads per factory (max 10)  
  - Custom flows like *retiring elves* (extra task)
- **Barriers**:  
  - Sleeping elves on diagonal using:
    - a custom semaphore-based barrier
    - `CyclicBarrier` (java.util.concurrent)
    - a custom **MyCyclicBarrier** implementation
- **Threading**: `Factory`, `Elf`, `Reindeer`, `SantaClaus`, `ElfSpawner`, `TCPServer.Connection`.

---

## 🏗️ Architecture Overview

├─ Factory [Thread] x (2..5)


│ ├─ ElfSpawner [Thread]


│ ├─ Elf [Thread] (≤ N/2 per factory)


│ ├─ Gifts (list) + lock


│ ├─ Elves (list) + lock
│ ├─ Factory map N x N + lock


│ ├─ Reindeer semaphore (max 10)


│ ├─ (extra) Diagonal barriers


│ └─ (extra) MyCyclicBarrier


├─ Reindeer [Thread] x (≥ 8)


│ ├─ Reads gifts (limited concurrency)


│ └─ Sends gifts to Santa (TCP client)


├─ SantaClaus [Thread]


│ └─ Consumes gifts from GiftBuffer


└─ GiftBuffer (bounded queue; synchronized)

---
### Output
What you’ll see:

Random number of factories (2–5) with sizes 100–500

Random number of reindeer (≥ 8)

Elves spawning, moving, creating gifts, reporting positions

Reindeer taking gifts, Santa receiving them (via TCP logs)

## Extra Tasks Included

1. Retire an Elf

Randomly retire elves safely (remove from list & grid, stop activity).


2. Sleep on Diagonal — Barrier via Semaphores

Elves that step on the diagonal block at a barrier; all wake together once everyone arrives.

3. Sleep on Diagonal — CyclicBarrier

Same behavior implemented with java.util.concurrent.CyclicBarrier.

4. Custom MyCyclicBarrier

Your own cyclic barrier class with similar semantics, reused to solve the diagonal sleep.
