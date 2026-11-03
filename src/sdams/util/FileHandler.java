package sdams.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import sdams.exception.DataAccessException;

public final class FileHandler {

	public static final String DATA_DIR = "data";
	
	private static final Charset UTF8 = StandardCharsets.UTF_8;
	
	private FileHandler() {}
	
	public static Path ensureFile(String fileName, String header) throws DataAccessException {
	        Path path = Paths.get(DATA_DIR, fileName);
	        try {
	            Files.createDirectories(path.getParent());
	            if (Files.notExists(path)) {
	                Files.write(path, List.of(header), UTF8);
	            }
	            return path;
	        } catch (IOException e) {
	            throw new DataAccessException("Could not create data file: " + path, e);
	        }
	    }
	/** Reads every data line (header skipped, blank lines skipped). */
    public static List<String> readLines(String fileName, String header) throws DataAccessException {
        Path path = ensureFile(fileName, header);
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, UTF8)) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (isHeader) {          // first line is the header
                    isHeader = false;
                    continue;
                }
                if (!line.isBlank()) {   // skip empty lines
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            throw new DataAccessException("Could not read file: " + path, e);
        }
        return lines;
    }

    /** Adds one line at the end of the file. */
    public static void appendLine(String fileName, String header, String line) throws DataAccessException {
        Path path = ensureFile(fileName, header);
        try (BufferedWriter writer = Files.newBufferedWriter(path, UTF8, StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            throw new DataAccessException("Could not append to file: " + path, e);
        }
    }

    /** Replaces the whole file: header first, then every line in the list. */
    public static void overwrite(String fileName, String header, List<String> lines) throws DataAccessException {
        Path path = ensureFile(fileName, header);
        try (BufferedWriter writer = Files.newBufferedWriter(path, UTF8)) {
            writer.write(header);
            writer.newLine();
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new DataAccessException("Could not write file: " + path, e);
        }
    }

}
