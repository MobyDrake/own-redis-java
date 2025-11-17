package com.mobydrake;

import com.mobydrake.resp.RespValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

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
    public void whenEchoTwoArgumentThenError() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String inputValue = "apple orange";
        final RespValue expected = new RespValue.ErrResp("Syntax error: incorrect args count");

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

        final RespValue.BulkStringResp expected = new RespValue.BulkStringResp(null);
        final String inputData = "GET foo";

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);
        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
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
        final RespValue expectedGetValue = new RespValue.BulkStringResp(null);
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

    @Test
    public void whenRPUSHThenCountElements() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expected = new RespValue.IntResp(elements.size());

        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "RPUSH " + listName + " " + elementsStr;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String actualValue = out.toString();
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

    @Test
    public void whenLRANGEThenElements() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());

        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "RPUSH " + listName + " " + elementsStr;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String elementCount = out.toString();
        assertThat(elementCount).isEqualTo(expectedElementCount.convertToRespString());

        inputData = "LRANGE %s %d %d".formatted(listName, 0, 2);

        out = new ByteArrayOutputStream();
        in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        List<RespValue> respValues = elements.subList(0, 3).stream()
                .map(RespValue.BulkStringResp::new)
                .collect(Collectors.toUnmodifiableList());
        RespValue.ArrayResp expected = new RespValue.ArrayResp(respValues);
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

    @Test
    public void whenLRANGEWhenListNotExistThenEmpty() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String listName = "myList";
        String inputData = "LRANGE %s %d %d".formatted(listName, 0, 2);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        RespValue.ArrayResp expected = new RespValue.ArrayResp(List.of());
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

    @Test
    public void whenLRANGEWhenNegativeIndexThenElements() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());

        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "RPUSH " + listName + " " + elementsStr;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String elementCount = out.toString();
        assertThat(elementCount).isEqualTo(expectedElementCount.convertToRespString());

        inputData = "LRANGE %s %d %d".formatted(listName, 2, -1);

        out = new ByteArrayOutputStream();
        in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        List<RespValue> respValues = elements.subList(2, elements.size()).stream()
                .map(RespValue.BulkStringResp::new)
                .collect(Collectors.toUnmodifiableList());
        RespValue.ArrayResp expected = new RespValue.ArrayResp(respValues);
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

    @Test
    public void whenLRANGEWhenTwoNegativeIndexThenElements() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());

        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "RPUSH " + listName + " " + elementsStr;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String elementCount = out.toString();
        assertThat(elementCount).isEqualTo(expectedElementCount.convertToRespString());

        inputData = "LRANGE %s %d %d".formatted(listName, -2, -1);

        out = new ByteArrayOutputStream();
        in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        List<RespValue> respValues = elements.subList(elements.size() - 2, elements.size()).stream()
                .map(RespValue.BulkStringResp::new)
                .collect(Collectors.toUnmodifiableList());
        RespValue.ArrayResp expected = new RespValue.ArrayResp(respValues);
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

    @Test
    public void whenLPUSHThenElementCount() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());

        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "LPUSH " + listName + " " + elementsStr;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String elementCount = out.toString();
        assertThat(elementCount).isEqualTo(expectedElementCount.convertToRespString());
    }

    @Test
    public void whenLPUSHThenElements() throws IOException {
        OwnRedis ownRedis = new OwnRedis();
        Socket socket = Mockito.mock(Socket.class);

        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());

        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "LPUSH " + listName + " " + elementsStr;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);
        String elementCount = out.toString();
        assertThat(elementCount).isEqualTo(expectedElementCount.convertToRespString());

        inputData = "LRANGE %s %d %d".formatted(listName, 0, -1);

        out = new ByteArrayOutputStream();
        in = new ByteArrayInputStream(inputData.getBytes());

        Mockito.when(socket.getOutputStream()).thenReturn(out);
        Mockito.when(socket.getInputStream()).thenReturn(in);

        ownRedis.handledClient(socket);

        String actualValue = out.toString();
        Deque<RespValue> respValues = elements.stream()
                .map(RespValue.BulkStringResp::new)
                .collect(Collector.of(
                        ArrayDeque::new,
                        ArrayDeque::addFirst,
                        (d1, d2) -> {
                            d2.addAll(d1);
                            return d2;
                        }
                ));
        RespValue.ArrayResp expected = new RespValue.ArrayResp(respValues.stream().toList());
        assertThat(actualValue).isEqualTo(expected.convertToRespString());
    }

}
