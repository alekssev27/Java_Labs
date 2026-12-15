package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {
    private static final String HEADER = "id;label;source;featureCount;status";

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    @Test
    void loadsValidFileAndUnicodeText() throws IOException {
        Path file = write(HEADER, "S-101;кот;камера-1;128;READY", "S-102;dog;camera-2;3;PENDING");

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getSamples().size());
        DataSample first = result.getSamples().get(0);
        assertEquals("S-101", first.getId());
        assertEquals("кот", first.getLabel());
        assertEquals("камера-1", first.getSource());
        assertEquals(128, first.getFeatureCount());
        assertEquals(SampleStatus.READY, first.getStatus());
    }

    @Test
    void collectsRowErrorsAndKeepsValidRows() throws IOException {
        Path file = write(HEADER,
                "S-1;cat;camera;4;READY",
                "S-2;;camera;4;READY",
                "S-3;dog;camera;not-a-number;READY",
                "S-4;dog;camera;4;UNKNOWN",
                "S-5;dog;camera;4",
                "S-6;bird;camera;2;PENDING");

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("S-1", result.getSamples().get(0).getId());
        assertEquals("S-6", result.getSamples().get(1).getId());
        assertEquals(4, result.getErrors().size());
        assertError(result.getErrors().get(0), 3, "label");
        assertError(result.getErrors().get(1), 4, "featureCount");
        assertError(result.getErrors().get(2), 5, "status");
        assertError(result.getErrors().get(3), 6, "row");
    }

    @Test
    void rejectsOtherEmptyFieldsAndNonPositiveFeatureCount() throws IOException {
        Path file = write(HEADER,
                ";cat;camera;1;READY",
                "S-2;cat;  ;1;READY",
                "S-3;cat;camera;0;READY",
                "S-4;cat;camera;-1;READY",
                "S-5;cat;camera;1;READY;");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(5, result.getErrors().size());
        assertError(result.getErrors().get(0), 2, "id");
        assertError(result.getErrors().get(1), 3, "source");
        assertError(result.getErrors().get(2), 4, "featureCount");
        assertError(result.getErrors().get(3), 5, "featureCount");
        assertError(result.getErrors().get(4), 6, "row");
    }

    @Test
    void checksHeaderSeparately() throws IOException {
        Path file = write("wrong;header", "S-1;cat;camera;1;READY");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertError(result.getErrors().get(0), 1, "header");
    }

    @Test
    void skipsBlankLinesWithoutLosingPhysicalLineNumbers() throws IOException {
        Path file = write(HEADER, "", "S-1;cat;camera;bad;READY");

        LoadResult result = loader.load(file);

        assertEquals(1, result.getErrors().size());
        assertError(result.getErrors().get(0), 3, "featureCount");
    }

    @Test
    void missingFilePreservesIoCause() {
        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> loader.load(missing));

        assertNotNull(error.getCause());
        assertInstanceOf(IOException.class, error.getCause());
        assertTrue(error.getMessage().contains(missing.toString()));
    }

    private Path write(String... lines) throws IOException {
        Path file = tempDir.resolve("samples.txt");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }

    private void assertError(ValidationError error, int lineNumber, String field) {
        assertEquals(lineNumber, error.getLineNumber());
        assertEquals(field, error.getField());
        assertFalse(error.getMessage().isBlank());
    }
}
