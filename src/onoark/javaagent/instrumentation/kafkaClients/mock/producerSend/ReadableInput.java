///*
// * Decompiled with CFR 0.152.
// * 
// * Could not load the following classes:
// *  org.apache.kafka.clients.producer.ProducerRecord
// *  org.apache.kafka.common.header.Header
// */
//package onoark.javaagent.instrumentation.kafkaClients.mock.producerSend;
//
//import java.nio.ByteBuffer;
//import java.util.ArrayList;
//import java.util.HashMap;
//import org.apache.kafka.clients.producer.ProducerRecord;
//import org.apache.kafka.common.header.Header;
//
//public class ReadableInput {
//    private Record record;
//
//    public Record getRecord() {
//        return this.record;
//    }
//
//    public void setRecord(ProducerRecord<Object, Object> record) {
//        ArrayList<HashMap<Object, Object>> parsedHeaders = ReadableInput.parseHeaders(record);
//        Result result = ReadableInput.getResult(record);
//        this.record = new Record(record.topic(), record.partition(), parsedHeaders, result.getKey(), result.getValue(), record.timestamp());
//    }
//
//    private static Result getResult(ProducerRecord<Object, Object> record) {
//        Object key = record.key();
//        Object value = record.value();
//        if (key instanceof byte[]) {
//            AmqpMessageParser.ParsedMessage parsedKey = AmqpMessageParser.bytesToString((byte[])key, "");
//            key = parsedKey.getContent();
//        } else if (key instanceof ByteBuffer) {
//            byte[] keyBytes = new byte[((ByteBuffer)key).remaining()];
//            ((ByteBuffer)key).get(keyBytes);
//            ((ByteBuffer)key).rewind();
//            AmqpMessageParser.ParsedMessage parsedKey = AmqpMessageParser.bytesToString(keyBytes, "");
//            key = parsedKey.getContent();
//        }
//        if (value instanceof byte[]) {
//            AmqpMessageParser.ParsedMessage parsedValue = AmqpMessageParser.bytesToString((byte[])value, "");
//            value = parsedValue.getContent();
//        } else if (value instanceof ByteBuffer) {
//            byte[] valueBytes = new byte[((ByteBuffer)value).remaining()];
//            ((ByteBuffer)value).get(valueBytes);
//            ((ByteBuffer)value).rewind();
//            AmqpMessageParser.ParsedMessage parsedValue = AmqpMessageParser.bytesToString(valueBytes, "");
//            value = parsedValue.getContent();
//        }
//        Result result = new Result(key, value);
//        return result;
//    }
//
//    private static ArrayList<HashMap<Object, Object>> parseHeaders(ProducerRecord<Object, Object> record) {
//        ArrayList<HashMap<Object, Object>> parsedHeaders = new ArrayList<HashMap<Object, Object>>();
//        for (Header header : record.headers().toArray()) {
//            String key = header.key();
//            byte[] value = header.value();
//            HashMap<Object, Object> parsedHeader = new HashMap<Object, Object>();
//            if (key instanceof String && value instanceof byte[]) {
//                AmqpMessageParser.ParsedMessage parsedMessage = AmqpMessageParser.bytesToString(value, "");
//                parsedHeader.put(key, parsedMessage.getContent());
//                parsedHeaders.add(parsedHeader);
//                continue;
//            }
//            if (key instanceof ByteBuffer && value instanceof ByteBuffer) {
//                byte[] keyBytes = new byte[((ByteBuffer)((Object)key)).remaining()];
//                ((ByteBuffer)((Object)key)).get(keyBytes);
//                ((ByteBuffer)((Object)key)).rewind();
//                byte[] valueBytes = new byte[((ByteBuffer)value).remaining()];
//                ((ByteBuffer)value).get(valueBytes);
//                ((ByteBuffer)value).rewind();
//                AmqpMessageParser.ParsedMessage parsedKey = AmqpMessageParser.bytesToString(keyBytes, "");
//                AmqpMessageParser.ParsedMessage parsedValue = AmqpMessageParser.bytesToString(valueBytes, "");
//                parsedHeader.put(parsedKey.getContent(), parsedValue.getContent());
//                continue;
//            }
//            parsedHeader.put(key, value);
//            parsedHeaders.add(parsedHeader);
//        }
//        return parsedHeaders;
//    }
//
//    public void setRecord(Record record) {
//        this.record = record;
//    }
//}
//
