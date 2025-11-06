package com.mobydrake.parser;

import com.mobydrake.OwnRedis;
import com.mobydrake.resp.RespValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.internal.matchers.Any;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.awaitility.Awaitility.await;

public class OwnRedisTest {

    private static final RespValue.StringResp OK_RESP = new RespValue.StringResp("OK");

    @Test
    public void whenPingThenPong() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final RespValue expected = new RespValue.StringResp("PONG");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream("PING".getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

    @Test
    public void whenEchoThenEchoValue() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String inputValue = "apple";
        final RespValue expected = new RespValue.BulkStringResp(inputValue);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(("ECHO " + inputValue).getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

    @Test
    public void whenSetThenOK() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String inputData = "SET foo bar";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(((RespValue) OK_RESP).convertToRespString());
    }

    @Test
    public void whenGetThenSetterValue() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        String inputData = "SET foo bar";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(((RespValue) OK_RESP).convertToRespString());

        final RespValue expectedGetValue = new RespValue.BulkStringResp("bar");
        inputData = "GET foo";
        socket = Mockito.mock(Socket.class);

        out = new ByteArrayOutputStream();
        in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);
        ownRedis.handledClient(socket);

        actualValue = out.toString();
        assertThat(actualValue).isEqualTo(expectedGetValue.convertToRespString());
    }

    @Test
    public void whenGetThenNull() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String expected = new RespValue.NullResp().convertToRespString();
        final String inputData = "GET foo";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);
        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(expected);
    }

    @Test
    public void whenSetWithArgument() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String inputData = "SET foo bar EX 2";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);
        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(OK_RESP.convertToRespString());
    }

    @Test
    public void whenGetThenSetterValueWithArg() throws IOException, InterruptedException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        String inputData = "SET foo bar EX 2";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(((RespValue) OK_RESP).convertToRespString());

        Thread.sleep(Duration.ofSeconds(3));
//        await().pollInterval(Duration.ofSeconds(3))
//                .atMost(4, TimeUnit.SECONDS)
//                .until(() -> actualValue.equals(((RespValue) OK_RESP).convertToRespString()));
        final RespValue expectedGetValue = new RespValue.NullResp();
        inputData = "GET foo";
        socket = Mockito.mock(Socket.class);

        out = new ByteArrayOutputStream();
        in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);
        ownRedis.handledClient(socket);
        String actualValue1 = out.toString();
        assertThat(actualValue1).isEqualTo(expectedGetValue.convertToRespString());
    }
}
