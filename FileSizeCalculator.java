import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.DecimalFormat;
import javax.swing.*;

public class FileSizeCalculator extends JFrame {

    JTextArea resultArea;
    JButton chooseFileBtn;
    JButton saveReportBtn;
    JLabel statusLabel;
    JFileChooser fileChooser;

    public FileSizeCalculator() {
        setTitle("File Size Calculator");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        chooseFileBtn = new JButton("Choose File");
        saveReportBtn = new JButton("Save Report");
        saveReportBtn.setEnabled(false);
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        statusLabel = new JLabel("No file selected");

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(chooseFileBtn);
        topPanel.add(saveReportBtn);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        fileChooser = new JFileChooser();
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Text files (*.txt)", "txt"));
        fileChooser.addChoosableFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF files (*.pdf)", "pdf"));
        fileChooser.setAcceptAllFileFilterUsed(true);

        chooseFileBtn.addActionListener(e -> chooseFile());
        saveReportBtn.addActionListener(e -> saveReport());

        setVisible(true);
    }

    private void chooseFile() {
        int option = fileChooser.showOpenDialog(this);

        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            analyzeFile(file);
        }
    }

    private void analyzeFile(File file) {
        try {
            String fileName = file.getName();
            long fileBytes = Files.size(file.toPath());
            String formattedSize = formatFileSize(fileBytes);

            String content = "";
            if (fileName.toLowerCase().endsWith(".pdf")) {
                // PDF text extraction is not bundled. Inform the user and only show size.
                JOptionPane.showMessageDialog(this, "PDF parsing is not available. Add Apache PDFBox to enable PDF text extraction.\nShowing file size only.", "PDF Not Supported", JOptionPane.INFORMATION_MESSAGE);
            } else {
                byte[] bytes = Files.readAllBytes(file.toPath());
                content = new String(bytes, StandardCharsets.UTF_8);
            }

            int charCount = content.length();
            String[] lines = content.isEmpty() ? new String[0] : content.split("\\R", -1);
            int lineCount = lines.length;

            int wordCount = 0;
            int totalWordChars = 0;
            String longestWord = "";

            if (!content.isEmpty()) {
                String[] rawWords = content.split("\\s+");
                for (String w : rawWords) {
                    String stripped = w.replaceAll("[^\\p{L}\\p{Nd}]", ""); // keep letters and digits
                    if (stripped.length() == 0) continue;
                    wordCount++;
                    totalWordChars += stripped.length();
                    if (stripped.length() > longestWord.length()) longestWord = stripped;
                }
            }

            double avgWordLength = wordCount == 0 ? 0 : (double) totalWordChars / wordCount;

            DecimalFormat df = new DecimalFormat("#.##");
            StringBuilder sb = new StringBuilder();
            sb.append("File Name: ").append(fileName).append("\n");
            sb.append("File Path: ").append(file.getAbsolutePath()).append("\n");
            sb.append("File Size: ").append(formattedSize).append(" (").append(df.format(fileBytes / 1024.0)).append(" KB)\n");
            sb.append("Lines: ").append(lineCount).append("\n");
            sb.append("Total Words: ").append(wordCount).append("\n");
            sb.append("Total Characters: ").append(charCount).append("\n");
            sb.append("Longest Word: ").append(longestWord).append("\n");
            sb.append("Average Word Length: ").append(df.format(avgWordLength)).append("\n");

            resultArea.setText(sb.toString());
            statusLabel.setText("Selected: " + fileName);
            saveReportBtn.setEnabled(true);

        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "I/O error reading file: " + ioe.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Error reading file");
            saveReportBtn.setEnabled(false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Error reading file");
            saveReportBtn.setEnabled(false);
        }
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024) return String.format("%.2f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format("%.2f MB", mb);
        double gb = mb / 1024.0;
        return String.format("%.2f GB", gb);
    }

    private void saveReport() {
        try {
            JFileChooser saver = new JFileChooser();
            saver.setDialogTitle("Save Report");
            int option = saver.showSaveDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                File out = saver.getSelectedFile();
                try (FileWriter fw = new FileWriter(out)) {
                    fw.write(resultArea.getText());
                }
                JOptionPane.showMessageDialog(this, "Report saved to " + out.getAbsolutePath(), "Saved", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(this, "Error saving report: " + ioe.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileSizeCalculator());
    }
}
