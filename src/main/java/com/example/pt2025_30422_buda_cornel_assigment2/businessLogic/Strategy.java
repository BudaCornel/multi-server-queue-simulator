package com.example.pt2025_30422_buda_cornel_assigment2.businessLogic;

import com.example.pt2025_30422_buda_cornel_assigment2.model.Server;
import com.example.pt2025_30422_buda_cornel_assigment2.model.Task;

import java.util.function.Consumer;


import java.util.List;

public interface Strategy {
    Server chooseServer(List<Server> servers, Task task);

    default void addTask(List<Server> servers,
                         Task task,
                         Consumer<String> log) {
        Server s = chooseServer(servers, task);
        s.addTask(task);
        log.accept("Task " + task.getID() +
                " (arr=" + task.getArrivalTime() +
                ", srv=" + task.getServiceTime() +
                ") -> Queue " + s.getId());
    }
}