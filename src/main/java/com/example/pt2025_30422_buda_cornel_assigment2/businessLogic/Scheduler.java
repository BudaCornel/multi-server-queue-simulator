package com.example.pt2025_30422_buda_cornel_assigment2.businessLogic;

import com.example.pt2025_30422_buda_cornel_assigment2.model.Server;
import com.example.pt2025_30422_buda_cornel_assigment2.model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Scheduler {
    private List<Server> servers;
    private int maxNoServers;
    private int maxTasksPerServer;
    private Strategy strategy;

    private final Consumer<String> log;

    public Scheduler(int maxNoServers, int maxTasksPerServer, Consumer<String> log) {
        this.log = log;
        this.maxNoServers = maxNoServers;
        this.maxTasksPerServer = maxTasksPerServer;
        servers = new ArrayList<>();

        for (int i = 0; i < maxNoServers; i++) {
            Server server = new Server(i + 1);
            servers.add(server);
            Thread thread = new Thread(server, "Thread Server: " + (i + 1));
            thread.start();
        }
        this.strategy = new ConcreteStrategyQueue();
    }

    public void changeStrategy(SelectionPolicy policy) {
        if (policy == SelectionPolicy.SHORTEST_QUEUE)
            strategy = new ConcreteStrategyQueue();
        else if (policy == SelectionPolicy.SHORTEST_TIME)
            strategy = new ConcreteStrategyTime();
    }
    public int peekWaitingTime(Task task, SelectionPolicy policy) {
        Strategy strat = (policy == SelectionPolicy.SHORTEST_TIME
                ? new ConcreteStrategyTime()
                : new ConcreteStrategyQueue());
        Server chosen = strat.chooseServer(servers, task);
        return chosen.getWaitingPeriod().get();
    }
    public void dispatchTask(Task task) {
        if (strategy != null)
            strategy.addTask(servers, task,log);
        else
            System.out.println("Strategy is null");
    }

    public List<Server> getServers() {
        return servers;
    }
}