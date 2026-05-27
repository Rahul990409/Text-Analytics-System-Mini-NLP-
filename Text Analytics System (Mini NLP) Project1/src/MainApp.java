import java.io.*;
import java.util.*;

// ---------------- FILE HANDLER ----------------
class FileHandler {

    public List<String> readFile(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();

        // try-with-resources (best practice)
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;

            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }

        return lines;
    }
}

// ---------------- TEXT PROCESSOR ----------------
class TextProcessor {

    public Map<String, Integer> calculateWordFrequency(String text) {
        Map<String, Integer> wordCount = new HashMap<>();

        String[] words = text.toLowerCase()
                .replaceAll("[^a-zA-Z ]", "")
                .split("\\s+");

        for (String word : words) {
            if (!word.isEmpty()) {
                wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
            }
        }

        return wordCount;
    }
}

// ---------------- SENTIMENT ANALYZER ----------------
class SentimentAnalyzer {

    private final Set<String> positive = new HashSet<>(Arrays.asList(
            "good", "great", "excellent", "happy", "love", "awesome"
    ));

    private final Set<String> negative = new HashSet<>(Arrays.asList(
            "bad", "worst", "hate", "sad", "poor", "terrible"
    ));

    public int getSentimentScore(String text) {
        int score = 0;

        String[] words = text.toLowerCase().split("\\s+");

        for (String word : words) {
            if (positive.contains(word)) {
                score++;
            } else if (negative.contains(word)) {
                score--;
            }
        }

        return score;
    }
}

// ---------------- MULTITHREADING ----------------
class WorkerThread extends Thread {

    private final String text;

    public WorkerThread(String text) {
        this.text = text;
    }

    @Override
    public void run() {
        TextProcessor processor = new TextProcessor();
        SentimentAnalyzer analyzer = new SentimentAnalyzer();

        Map<String, Integer> frequency = processor.calculateWordFrequency(text);
        int sentiment = analyzer.getSentimentScore(text);

        System.out.println("\nThread: " + Thread.currentThread().getName());
        System.out.println("Text: " + text);

        System.out.println("Word Frequency:");
        for (Map.Entry<String, Integer> entry : frequency.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        System.out.println("Sentiment Score: " + sentiment);

        if (sentiment > 0) {
            System.out.println("Overall: Positive 😊");
        } else if (sentiment < 0) {
            System.out.println("Overall: Negative 😞");
        } else {
            System.out.println("Overall: Neutral 😐");
        }
    }
}

// ---------------- MAIN CLASS ----------------
public class MainApp {

    public static void main(String[] args) {

        try {
            FileHandler fileHandler = new FileHandler();

            // 🔴 Make sure input.txt exists in same folder
            List<String> texts = fileHandler.readFile("input.txt");

            List<Thread> threads = new ArrayList<>();

            // create threads
            for (String text : texts) {
                WorkerThread worker = new WorkerThread(text);
                threads.add(worker);
                worker.start();
            }

            // wait for all threads
            for (Thread t : threads) {
                t.join();
            }

            System.out.println("\n✅ All processing completed!");

        } catch (FileNotFoundException e) {
            System.out.println("❌ File not found. Please check input.txt");
        } catch (IOException e) {
            System.out.println("❌ Error reading file");
        } catch (InterruptedException e) {
            System.out.println("❌ Thread interrupted");
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
        }
    }
}