package com.example.pt2025_30422_buda_cornel_assigment2.businessLogic;

import com.example.pt2025_30422_buda_cornel_assigment2.GUI.SimulationFrame;
import com.example.pt2025_30422_buda_cornel_assigment2.model.Server;
import com.example.pt2025_30422_buda_cornel_assigment2.model.Task;

import java.util.*;
import java.util.function.Consumer;


public class SimulationManager implements Runnable {
    public int timeLimit=100;
    public int maxProcessingTime=10;
    public int minProcessingTime=2;
    public int minArrival;
    public int maxArrival;
    public int numberOfServers = 3;
    public int numberOfClients = 100;
    public SelectionPolicy selectionPolicy;

    private int totalWaitingTime = 0;
    private int totalServiceTime = 0;
    private int tasksDispatched  = 0;
    private int peakLoad         = 0;
    private int peakHour         = 0;


    private final Consumer<String> log;


    private int currentTime = 0;

    private Scheduler scheduler;
    private SimulationFrame frame;
    private List<Task> generatedTasks;

    public SimulationManager(int timeLimit, int numberOfClients,int minArrival,
                             int maxArrival, int minProcessingTime, int maxProcessingTime,
                             int numberOfServers, SelectionPolicy selectionPolicy,Consumer<String> log) {
        this.timeLimit = timeLimit;
        this.minArrival = minArrival;
        this.maxArrival = maxArrival;
        this.maxProcessingTime = maxProcessingTime;
        this.minProcessingTime = minProcessingTime;
        this.numberOfClients = numberOfClients;
        this.numberOfServers = numberOfServers;
        this.selectionPolicy= selectionPolicy;
        this.log = log;
        this.scheduler = new Scheduler(numberOfServers, numberOfClients, log);
        this.scheduler.changeStrategy(this.selectionPolicy);

        generateNRandomTasks();
    }

    public void generateNRandomTasks() {
        generatedTasks = new ArrayList<>();
        Random rand = new Random();

        for(int i = 1; i <= numberOfClients; i++) {
            int arrivalTime = rand.nextInt(maxArrival - minArrival + 1) + minArrival;
            int serviceTime = rand.nextInt(maxProcessingTime - minProcessingTime + 1)
                    + minProcessingTime;
            Task task = new Task(i, arrivalTime, serviceTime);
            generatedTasks.add(task);

        }
        Collections.sort(generatedTasks, (t1, t2) -> Integer.compare(t1.getArrivalTime(), t2.getArrivalTime()));
    }

    @Override
    public void run(){
        while(currentTime<timeLimit) {
            List<Task> toRemove = new ArrayList<>();
            for (Task task : generatedTasks) {
                if (task.getArrivalTime() == currentTime) {

                    int wait = scheduler.peekWaitingTime(task, selectionPolicy);

                    totalWaitingTime += wait;
                    totalServiceTime += task.getServiceTime();
                    tasksDispatched++;

                    scheduler.dispatchTask(task);
                    toRemove.add(task);
                }
            }

            int load = generatedTasks.size();
            for (Server s : scheduler.getServers()) {
                load += s.getPendingTasks().size();
            }
            if (load > peakLoad) {
                peakLoad = load;
                peakHour = currentTime;
            }

            generatedTasks.removeAll(toRemove);
            logState(currentTime);

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            currentTime++;
        }
        emitSummary();
    }
    private void logState(int currentTime) {

        log.accept("Time " + currentTime);

        if (generatedTasks.isEmpty()) {
            log.accept("Waiting clients: none");
        } else {
            StringBuilder sb = new StringBuilder("Waiting clients:");
            for (Task t : generatedTasks) {
                sb.append(" (").append(t.getID())
                        .append(",").append(t.getArrivalTime())
                        .append(",").append(t.getServiceTime())
                        .append(")");
            }
            log.accept(sb.toString());
        }

        int qnum = 1;
        for (Server s : scheduler.getServers()) {
            List<Task> pend = s.getPendingTasks();
            if (pend.isEmpty()) {
                log.accept("Queue " + qnum + ": closed");
            } else {
                StringBuilder sb = new StringBuilder("Queue " + qnum + ":");
                for (Task t : pend) {
                    sb.append(" (").append(t.getID())
                            .append(",").append(t.getArrivalTime())
                            .append(",").append(t.getServiceTime())
                            .append(")");
                }
                log.accept(sb.toString());
            }
            qnum++;
        }
        log.accept("");
    }
    private void emitSummary() {
        double avgWait    = tasksDispatched == 0
                ? 0
                : (double) totalWaitingTime / tasksDispatched;
        double avgService = tasksDispatched == 0
                ? 0
                : (double) totalServiceTime  / tasksDispatched;

        log.accept("=== SIMULATION SUMMARY ===");
        log.accept(String.format("Tasks processed:      %d", tasksDispatched));
        log.accept(String.format("Average waiting time: %.2f seconds", avgWait));
        log.accept(String.format("Average service time: %.2f seconds", avgService));
        log.accept(String.format("Peak load:            %d tasks at time=%d",
                peakLoad, peakHour));
    }

}