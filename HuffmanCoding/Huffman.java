package org.dsa.algorithms.datacompression.HuffmanCoding;

import lombok.Getter;
import lombok.Setter;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

public class Huffman {
    private Node root;
    private final String text;
    @Setter
    @Getter
    private Map<Character, Integer> charFrequencies;
    private final Map<Character, String> huffmanCodes;

    public Huffman(String text) {
        if (text == null || text.isBlank())
            throw new IllegalArgumentException("Input text cannot be empty or null.");
        this.text = text;
        this.huffmanCodes = new HashMap<>();
        fillCharFrequenciesMap();
    }

    public Huffman() {
        this.text = "";
        this.huffmanCodes = new HashMap<>();
        fillCharFrequenciesMap();
    }

    public void fillCharFrequenciesMap() {
        charFrequencies = new HashMap<>();

        for (char character : text.toCharArray())
            charFrequencies.compute(character, (_, integer) -> integer != null ? integer + 1 : 1);
    }

    public String encode() {
        Queue<Node> queue = new PriorityQueue<>();

        charFrequencies.forEach((character, frequency) ->
                queue.add(new Leaf(character, frequency))
        );
        if (queue.size() == 1) {
            root = queue.peek();
            generateHuffmanCodes(root, "0");
            return getEncodeText();
        }
        while (queue.size() > 1)
            queue.add(new Node(queue.poll(), queue.poll()));

        root = queue.poll();
        generateHuffmanCodes(root, "");
        return getEncodeText();
    }

    protected void generateHuffmanCodes(Node node, String code) {
        if (node instanceof Leaf) {
            huffmanCodes.put(((Leaf) node).getCharacter(), code);
            return;
        }
        generateHuffmanCodes(node.getLeft(), code + "0");
        generateHuffmanCodes(node.getRight(), code + "1");
    }

    protected String getEncodeText() {
        StringBuilder sb = new StringBuilder();

        for (char character : text.toCharArray())
            sb.append(huffmanCodes.get(character));

        return sb.toString();
    }

    public String decode(String encodedText) {
        if (root instanceof Leaf)
            return String.valueOf(((Leaf) root).getCharacter()).repeat(text.length());

        StringBuilder sb = new StringBuilder();
        Node current = root;

        for (char bit : encodedText.toCharArray()) {
            current = bit == '0' ? current.getLeft() : current.getRight();
            if (current instanceof Leaf) {
                sb.append(((Leaf) current).getCharacter());
                current = root;
            }
        }
        return sb.toString();
    }

    public void buildTreeFromFrequencies(Map<Character, Integer> freqMap) {
        this.charFrequencies = freqMap;
        Queue<Node> queue = new PriorityQueue<>();

        freqMap.forEach((ch, freq) -> queue.add(new Leaf(ch, freq)));
        if (queue.size() == 1) {
            root = queue.peek();
            generateHuffmanCodes(root, "0");
            return;
        }
        while (queue.size() > 1)
            queue.add(new Node(queue.poll(), queue.poll()));

        root = queue.poll();
        generateHuffmanCodes(root, "");
    }
}