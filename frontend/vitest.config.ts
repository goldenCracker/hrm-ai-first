import { defineConfig } from 'vitest/config';

export default defineConfig({
  test: {
    // Several Angular component specs are stable in isolation but exceed the
    // default per-test budget when Vitest runs heavy files in parallel.
    // Serializing file execution keeps the suite deterministic without
    // broadening timeouts globally.
    fileParallelism: false
  }
});
