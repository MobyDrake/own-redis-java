# Project: Own-redis-java
## Environment for performing basic Redis functions

The project is an environment for performing basic functions of the Redis. 

The project has implemented a syntax analyzer for processing RESP types, and also supports a set of basic commands that duplicate the main functionality of Redis.
The general idea and the course of implementation are inspired by the [Code Crafters](https://app.codecrafters.io)

### Response types:

Expect the following types of data in the app's responses:

* IntResp — a number.
    * Format: `:[<+|->]<value>\r\n`
* StringResp — string-word.
    * Format: `+<value>\r\n`
* BulkStringResp — string.
    * Format: `$<length>\r\n<data>\r\n`
* ArrayResp — array of types. 
    * Format: `*<number-of-elements>\r\n<element-1>...<element-n>`
* NullResp — NULL.
    * Format: `_\r\n`
* ErrResp — error.
    * Format: `ERR - <message>\r\n`

### Supported commands

The project implements the following basic commands, similar to those supported in Redis:

* PING - returns 'PONG' on successful connection.
    * Example:
        ```terminaloutput
        .>PING
        PONG
        ```
* ECHO - outputs the passed argument.
    * Example:
      ```terminaloutput
      .>ECHO "Hello, world!"
      "Hello, world!"
      ```
* SET — sets the value by key.
    * Accepts a key and value.
      * Example:
        ```terminaloutput
        .>SET key value
        OK
        ```
    * Takes two additional arguments 'EX` or' PX ' and a number indicating the data expiration time.
      * Example:
        ```terminaloutput
        .>SET key value EX 13
        OK
        ```
* GET — Returns a value or 'NULL' if the key is missing.
    * Example:
      ```terminaloutput
      .>GET key
      value
      ```
* RPUSH - adds items to the end of the list.
    * Accepts a key and values.
      * Example:
        ```terminaloutput
        .>RPUSH list value1 value2
        2
        ```
* LRANGE - retrieves a subset of list items.
    * Accepts key and indexes.
      * Example:
        ```terminaloutput
        .>LRANGE list 0 -1
        value1 value2
        ```
* LPUSH - adds items to the head of the list.
    * Accepts a key and values.
      * Example:
        ```terminaloutput
        .>LPUSH list value1 value2
        2
        ```
* LLEN - getting the number of items in the list.
    * Returns the number of items in the list.
      * Example:
        ```terminaloutput
        .>LLEN list
        2
        ```
* LPOP - deletes and returns the first item from the list.
    * Accepts a key and returns an element or `NULL ' if the list is empty.
      * Example:
        ```terminaloutput
        .>LPOP list
        value1
        ```