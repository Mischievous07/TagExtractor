import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;
import javax.swing.filechooser.FileNameExtensionFilter;

public class TagExtractor extends JFrame {
    private JTextArea textArea;
    private JLabel fileLabel;
    private File textFile;
    private File stopFile;
    private Map<String, Integer> wordMap = new TreeMap<>();

    public TagExtractor() {
        super("Tag Extractor with Stop Word Filter");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- Top Panel ---
        JPanel topPanel = new JPanel();
        JButton loadTextButton = new JButton("Load Text File");
        JButton loadStopButton = new JButton("Load Stopword File");
        JButton extractButton = new JButton("Extract Tags");
        JButton saveButton = new JButton("Save Results");

        fileLabel = new JLabel("No text file selected");
        topPanel.add(loadTextButton);
        topPanel.add(loadStopButton);
        topPanel.add(extractButton);
        topPanel.add(saveButton);
        add(topPanel, BorderLayout.NORTH);
        add(fileLabel, BorderLayout.SOUTH);

        // --- Text Area ---
        textArea = new JTextArea();
        textArea.setEditable(false);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // --- Button Actions ---
        loadTextButton.addActionListener(e -> chooseTextFile());
        loadStopButton.addActionListener(e -> chooseStopFile());
        extractButton.addActionListener(e -> extractTags());
        saveButton.addActionListener(e -> saveResults());
    }

    private void chooseTextFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            textFile = chooser.getSelectedFile();
            fileLabel.setText("Loaded text file: " + textFile.getName());
        }
    }

    private void chooseStopFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            stopFile = chooser.getSelectedFile();
            JOptionPane.showMessageDialog(this,
                    "Stopword file loaded: " + stopFile.getName());
        }
    }


    private void extractTags() {
        if (textFile == null || stopFile == null) {
            JOptionPane.showMessageDialog(this, "Please load both text and stopword files.");
            return;
        }

        Set<String> stopWords = loadStopWords(stopFile);
        wordMap.clear();

        try (Scanner scanner = new Scanner(textFile)) {
            while (scanner.hasNext()) {
                String word = scanner.next().toLowerCase().replaceAll("[^a-z]", "");
                if (word.isEmpty() || stopWords.contains(word))
                    continue;
                wordMap.put(word, wordMap.getOrDefault(word, 0) + 1);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading text file.");
            return;
        }

        displayResults();
    }

    private Set<String> loadStopWords(File stopFile) {
        Set<String> stopWords = new TreeSet<>();
        try (Scanner scanner = new Scanner(stopFile)) {
            while (scanner.hasNextLine()) {
                String word = scanner.nextLine().trim().toLowerCase();
                if (!word.isEmpty())
                    stopWords.add(word);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading stopword file.");
        }
        return stopWords;
    }

    private void displayResults() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Tags extracted from %s:\n\n", textFile.getName()));

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(wordMap.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue())); // sort by frequency descending

        for (Map.Entry<String, Integer> entry : sorted) {
            sb.append(String.format("%-20s : %d%n", entry.getKey(), entry.getValue()));
        }

        textArea.setText(sb.toString());
    }

    private void saveResults() {
        if (wordMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No extracted data to save.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save results to file");
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File output = chooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(output)) {
                for (Map.Entry<String, Integer> entry : wordMap.entrySet()) {
                    writer.printf("%s,%d%n", entry.getKey(), entry.getValue());
                }
                JOptionPane.showMessageDialog(this, "Results saved to " + output.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving results.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TagExtractor().setVisible(true));
    }
}
