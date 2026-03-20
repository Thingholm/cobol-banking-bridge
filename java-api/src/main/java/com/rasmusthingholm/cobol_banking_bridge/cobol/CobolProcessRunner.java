package com.rasmusthingholm.cobol_banking_bridge.cobol;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class CobolProcessRunner {

    private final Path binPath;

    public CobolProcessRunner(@Value("${cobol.bin-path}") String binPath) {
        this.binPath = Path.of(binPath);
    }

    public List<String> run(CobolBinary binary, List<String> stdinLines) throws IOException, InterruptedException {
        Process process = new ProcessBuilder(binPath.resolve(binary.getBinaryName()).toString())
                .redirectErrorStream(true)
                .start();

        try (var writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()))){
            for (String line : stdinLines) {
                writer.write(line);
                writer.newLine();
            }
        }

        List<String> output = new ArrayList<>();
        try (var reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.add(line.trim());
            }
        }

        var finished = process.waitFor(10, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("COBOL process timed out: " + binary);
        }

        var exitCode = process.exitValue();
        if (exitCode != 0 && exitCode != 16) {
            throw new RuntimeException("COBOL process failed: " + exitCode);
        }

        return output;
    }
}
