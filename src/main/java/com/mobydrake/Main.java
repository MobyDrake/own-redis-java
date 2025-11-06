package com.mobydrake;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class Main {

    static void main() {
        final OwnRedis redis = new OwnRedis();
        boolean listening = true;
        try(ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(6);
            ServerSocket serverSocket = new ServerSocket(6379)) {
            System.out.println("Server is start...");
            serverSocket.setReuseAddress(true);
            while (listening) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected...");
                executor.submit(() -> redis.handledClient(clientSocket));
            }
        } catch (SocketException exception) {
            throw new RuntimeException(exception);

        } catch (IOException exception) {
            System.out.println("Server socket exception: " + exception.getMessage());
        }
    }
}
