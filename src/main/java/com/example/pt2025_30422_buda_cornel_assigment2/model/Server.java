package com.example.pt2025_30422_buda_cornel_assigment2.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class Server implements Runnable {
    private int id;
    private BlockingQueue<Task> tasks;
    private AtomicInteger waitingPeriod;
    private List<Task> pendingTasks;

    public Server(int id) {
        this.id = id;
        this.tasks = new LinkedBlockingQueue<>();
        this.waitingPeriod = new AtomicInteger(0);
        this.pendingTasks = Collections.synchronizedList(new ArrayList<>());
    }

    public int getId() {
        return id;
    }

    public void addTask(Task task) {
        tasks.add(task);
        pendingTasks.add(task);
        waitingPeriod.addAndGet(task.getServiceTime());
    }

    @Override
    public void run() {
        try {
            while (true) {
                Task task = tasks.take();
                while (task.getServiceTime() > 0) {
                    Thread.sleep(1000);
                    task.setServiceTime(task.getServiceTime() - 1);
                    waitingPeriod.decrementAndGet();
                }
                pendingTasks.remove(task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Server interrupted " + Thread.currentThread().getName());
        }
    }

    public List<Task> getPendingTasks() {
        return pendingTasks;
    }

    public AtomicInteger getWaitingPeriod() {
        return waitingPeriod;
    }
}