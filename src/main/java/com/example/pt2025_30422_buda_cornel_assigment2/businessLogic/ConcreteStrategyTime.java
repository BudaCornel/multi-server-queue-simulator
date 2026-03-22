package com.example.pt2025_30422_buda_cornel_assigment2.businessLogic;

import com.example.pt2025_30422_buda_cornel_assigment2.model.Server;
import com.example.pt2025_30422_buda_cornel_assigment2.model.Task;

import java.util.List;
import java.util.function.Consumer;

public class ConcreteStrategyTime implements Strategy {
    @Override
    public Server chooseServer(List<Server> servers, Task task) {
        Server best = servers.get(0);
        int   minT = best.getWaitingPeriod().get();
        for (Server s : servers) {
            int w = s.getWaitingPeriod().get();
            if (w < minT) {
                minT = w;
                best = s;
            }
        }
        return best;
    }
    @Override
    public void addTask(List<Server> servers, Task task, Consumer<String> log) {
        if (servers == null || servers.isEmpty())
            return;

        Server correctServer = servers.get(0);
        int minWaitingTime = correctServer.getWaitingPeriod().get();

        for (Server server : servers) {
            int serverWaitingTime = server.getWaitingPeriod().get();
            if (serverWaitingTime < minWaitingTime) {
                correctServer = server;
                minWaitingTime = serverWaitingTime;
            }
        }
        correctServer.addTask(task);
        log.accept("Task " + task.getID() +
                " (arr=" + task.getArrivalTime() +
                ", srv=" + task.getServiceTime() +
                ") -> Queue " + correctServer.getId());
    }
}