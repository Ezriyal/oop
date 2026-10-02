import java.io.*;
import java.util.ArrayList;
import java.util.List;

public abstract class Storage {

    // each subclass defines its own file
    protected abstract String getFileName();

    // shared file helpers — available to all subclasses
    protected void writeLines(List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(getFileName(), false))) {
            for (String line : lines) { bw.write(line); bw.newLine(); }
        } catch (IOException e) {
            System.out.println("Error writing " + getFileName() + ": " + e.getMessage());
        }
    }

    protected void appendLine(String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(getFileName(), true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving to " + getFileName() + ": " + e.getMessage());
        }
    }

    protected List<String> readLines() {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(getFileName()))) {
            String line;
            while ((line = br.readLine()) != null)
                if (!line.isBlank()) lines.add(line);
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
            System.out.println("Error reading " + getFileName() + ": " + e.getMessage());
        }
        return lines;
    }


    protected void writeLinesTo(String filename, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename, false))) {
            for (String line : lines) { bw.write(line); bw.newLine(); }
        } catch (IOException e) {
            System.out.println("Error writing " + filename + ": " + e.getMessage());
        }
    }

    protected List<String> readLinesFrom(String filename) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null)
                if (!line.isBlank()) lines.add(line);
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
            System.out.println("Error reading " + filename + ": " + e.getMessage());
        }
        return lines;
    }
}
