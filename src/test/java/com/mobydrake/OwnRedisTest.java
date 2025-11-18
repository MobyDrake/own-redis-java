package com.mobydrake;

import com.mobydrake.resp.RespValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class OwnRedisTest {

    private static final RespValue.StringResp OK_RESP = new RespValue.StringResp("OK");

    private OwnRedis redis;

    @BeforeEach
    void setUp() {
        redis = new OwnRedis();
    }

    @Test
    public void whenPingThenPong() {
        final RespValue expected = new RespValue.StringResp("PONG");
        final String inputData = "PING";

        assertExecute(inputData, expected);
    }

    @Test
    public void whenEchoThenEchoValue() {
        final String inputValue = "apple";
        final String inputData = "ECHO " + inputValue;
        final RespValue expected = new RespValue.BulkStringResp(inputValue);
        assertExecute(inputData, expected);
    }

    @Test
    public void whenEchoTwoArgumentThenError() {
        final String inputValue = "apple orange";
        final String inputData = "ECHO " + inputValue;
        final RespValue expected = new RespValue.ErrResp("Syntax error: incorrect args count");

        assertExecute(inputData, expected);
    }

    @Test
    public void whenSetThenOK() {
        final String inputData = "SET foo bar";
        assertExecute(inputData, OK_RESP);
    }

    @Test
    public void whenGetThenSetterValue() {
        String inputData = "SET foo bar";
        assertExecute(inputData, OK_RESP);

        final RespValue expected = new RespValue.BulkStringResp("bar");
        inputData = "GET foo";
        assertExecute(inputData, expected);
    }

    @Test
    public void whenGetThenNull() {
        final String inputData = "GET foo";
        final RespValue.BulkStringResp expected = new RespValue.BulkStringResp(null);
        assertExecute(inputData, expected);
    }

    @Test
    public void whenSetWithArgument() {
        final String inputData = "SET foo bar EX 2";
        assertExecute(inputData, OK_RESP);
    }

    @Test
    public void whenGetThenSetterValueWithArg() throws InterruptedException {
        String inputData = "SET foo bar EX 2";
        assertExecute(inputData, OK_RESP);
        Thread.sleep(Duration.ofSeconds(3));
        //        await().pollInterval(Duration.ofSeconds(3))
        //                .atMost(4, TimeUnit.SECONDS)
        //                .until(() -> actualValue.equals(((RespValue) OK_RESP).convertToRespString()));
        final RespValue expected = new RespValue.BulkStringResp(null);
        inputData = "GET foo";
        assertExecute(inputData, expected);
    }

    @Test
    public void whenRPUSHThenCountElements() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expected = new RespValue.IntResp(elements.size());
        RespValue actual = executePush(listName, elements);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLRANGEThenElements() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());
        executePush(listName, elements);

        List<RespValue> respValues = elements.subList(0, 3).stream()
                .map(RespValue.BulkStringResp::new)
                .collect(Collectors.toUnmodifiableList());
        RespValue.ArrayResp expected = new RespValue.ArrayResp(respValues);
        RespValue actual = executeLrange(listName, 0, 2);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLRANGEWhenListNotExistThenEmpty() {
        final String listName = "myList";
        RespValue.ArrayResp expected = new RespValue.ArrayResp();
        RespValue actual = executeLrange(listName, 0, 2);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLRANGEWhenNegativeIndexThenElements() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());
        executePush(listName, elements);

        RespValue.ArrayResp expected = new RespValue.ArrayResp("c", "d", "e");
        RespValue actual = executeLrange(listName, 2, -1);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLRANGEWhenTwoNegativeIndexThenElements() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        executePush(listName, elements);

        List<RespValue> respValues = elements.subList(elements.size() - 2, elements.size())
                .stream()
                .map(RespValue.BulkStringResp::new)
                .collect(Collectors.toUnmodifiableList());
        RespValue.ArrayResp expected = new RespValue.ArrayResp(respValues);
        RespValue actual = executeLrange(listName, -2, -1);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLPUSHThenElementCount() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expected = new RespValue.IntResp(elements.size());
        RespValue actual = executeLPush(listName, elements);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLPUSHThenElements() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c", "d", "e");
        final RespValue expectedElementCount = new RespValue.IntResp(elements.size());
        executeLPush(listName, elements);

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
        RespValue actual = executeLrange(listName, 0, -1);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLPUSHAfterTwoPush() {
        final String listName = "list";
        executeLPush(listName, List.of("c"));
        executeLPush(listName, List.of("b", "a"));

        final RespValue expected = new RespValue.ArrayResp("a", "b", "c");
        RespValue actual = executeLrange(listName, 0, -1);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLLENThenListSize() {
        final String listName = "list";
        List<String> list = IntStream.rangeClosed('a', 'd')
                .mapToObj(Character::toChars)
                .map(String::valueOf)
                .toList();
        executePush(listName, list);

        final String inputData = "LLEN " + listName;
        RespValue expected = new RespValue.IntResp(list.size());
        RespValue actual = redis.execute(inputData);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLLENWhenListNotExistThenListSize() {
        final String listName = "list";
        final String inputData = "LLEN " + listName;
        RespValue expected = new RespValue.IntResp(0);
        RespValue actual = redis.execute(inputData);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLPOPThenValue() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c");
        executePush(listName, elements);

        final String inputData = "LPOP " + listName;
        RespValue expected = new RespValue.BulkStringResp(elements.getFirst());
        RespValue actual = redis.execute(inputData);
        assertThat(actual).isEqualTo(expected);

        expected = new RespValue.ArrayResp(elements.subList(1, elements.size()).toArray(new String[0]));
        actual = executeLrange(listName, 0, -1);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLPOPWhenListNotExistThenNullValue() {
        final String inputData = "LPOP missingList";
        RespValue expected = new RespValue.BulkStringResp(null);
        RespValue actual = redis.execute(inputData);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void whenLPOPWhenMultiElementsThenValues() {
        final String listName = "myList";
        final List<String> elements = List.of("a", "b", "c");
        final List<String> expectedValues = List.of("a", "b");
        executePush(listName, elements);

        final String inputData = "LPOP " + listName + " " + expectedValues.size();
        RespValue expected = new RespValue.ArrayResp(expectedValues.toArray(String[]::new));
        RespValue actual = redis.execute(inputData);
        assertThat(actual).isEqualTo(expected);

        expected = new RespValue.ArrayResp(List.of("c").toArray(String[]::new));
        actual = executeLrange(listName, 0, -1);
        assertThat(actual).isEqualTo(expected);
    }

    private void assertExecute(final String inputData, RespValue expected) {
        RespValue actual = redis.execute(inputData);
        assertThat(actual).isEqualTo(expected);
    }

    private RespValue executePush(String listName, List<String> elements) {
        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "RPUSH " + listName + " " + elementsStr;
        return redis.execute(inputData);
    }

    private RespValue executeLPush(String listName, List<String> elements) {
        String elementsStr = elements.stream()
                .map(s -> "\"" + s + "\"")
                .collect(Collectors.joining(" "));
        String inputData = "LPUSH " + listName + " " + elementsStr;
        return redis.execute(inputData);
    }

    private RespValue executeLrange(String listName, int start, int stop) {
        final String inputData = "LRANGE %s %d %d".formatted(listName, start, stop);
        return redis.execute(inputData);
    }
}
