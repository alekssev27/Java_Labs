package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {
    private static final String HEADER = "id;label;source;featureCount;status";

    public LoadResult load(Path path) {
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (!HEADER.equals(header)) {
                errors.add(new ValidationError(1, "header", "Expected: " + HEADER));
                return new LoadResult(samples, errors);
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    parseRow(line, lineNumber, samples, errors);
                }
            }
        } catch (IOException cause) {
            throw new DataLoadingException("Cannot read " + path, cause);
        }

        return new LoadResult(samples, errors);
    }

    private void parseRow(String line, int lineNumber, List<DataSample> samples,
                          List<ValidationError> errors) {
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            errors.add(new ValidationError(lineNumber, "row", "Expected 5 fields"));
            return;
        }

        String id = fields[0].trim();
        String label = fields[1].trim();
        String source = fields[2].trim();
        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "Must not be blank"));
            return;
        }
        if (label.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "label", "Must not be blank"));
            return;
        }
        if (source.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "source", "Must not be blank"));
            return;
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(fields[3].trim());
        } catch (NumberFormatException cause) {
            errors.add(new ValidationError(lineNumber, "featureCount", "Must be an integer"));
            return;
        }
        if (featureCount <= 0) {
            errors.add(new ValidationError(lineNumber, "featureCount", "Must be positive"));
            return;
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(fields[4].trim());
        } catch (IllegalArgumentException cause) {
            errors.add(new ValidationError(lineNumber, "status", "Unknown status"));
            return;
        }

        samples.add(new DataSample(id, label, source, featureCount, status));
    }
}
