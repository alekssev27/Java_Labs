package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class SampleRegistry {
    private final Map<SampleId, DataSample> samples = new HashMap<>();

    public DataSample put(SampleId id, DataSample sample) {
        return samples.put(Objects.requireNonNull(id), Objects.requireNonNull(sample));
    }

    public DataSample get(SampleId id) {
        return samples.get(id);
    }

    public DataSample remove(SampleId id) {
        return samples.remove(id);
    }

    public boolean containsKey(SampleId id) {
        return samples.containsKey(id);
    }

    public int size() {
        return samples.size();
    }
}
