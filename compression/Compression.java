package org.core.learning.compression;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.AllArgsConstructor;
import org.dsa.algorithms.datacompression.HuffmanCoding.Huffman;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

public final class Compression {
    @AllArgsConstructor
    private static class Data {
        String encoded;
        Map<Character, Integer> freqMap;
    }

    public static void writeCompressed(String text, String filePath) {
        Huffman huffman = new Huffman(text);
        String encoded = huffman.encode();

        Data data = new Data(encoded, huffman.getCharFrequencies());
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(data, writer);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String readCompressed(String filePath) {
        Gson gson = new Gson();

        try (FileReader reader = new FileReader(filePath)) {
            Data data = gson.fromJson(reader, Data.class);
            Huffman huffman = new Huffman();

            huffman.buildTreeFromFrequencies(data.freqMap);
            return huffman.decode(data.encoded);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}