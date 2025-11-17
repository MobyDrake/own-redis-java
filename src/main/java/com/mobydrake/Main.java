package com.mobydrake;

import com.mobydrake.resp.RespValue;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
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
                executor.submit(() -> handledClient(redis, clientSocket));
            }
        } catch (SocketException exception) {
            throw new RuntimeException(exception);

        } catch (IOException exception) {
            System.out.println("Server socket exception: " + exception.getMessage());
        }
    }

    private static void handledClient(OwnRedis ownRedis, Socket clientSocket) {
        try (clientSocket;
             BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             DataOutputStream output = new DataOutputStream(clientSocket.getOutputStream())) {

            System.out.println("start read command");
            final String inputLine = input.readLine();
            RespValue response = ownRedis.execute(inputLine);
            output.write(response.covertToRespBytes());
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            throw e;
        } finally {
            System.out.println("Client disconnected");
        }
    }
}
