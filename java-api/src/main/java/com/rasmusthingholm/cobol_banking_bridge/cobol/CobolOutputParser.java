package com.rasmusthingholm.cobol_banking_bridge.cobol;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class CobolOutputParser {

    public Map<String, String> parse(List<String> outputLines) {
        var map = new HashMap<String, String>();

        for (String line : outputLines) {
            if (line.contains(":")) {
                String[] lineParts = line.split(":", 2);
                map.put(lineParts[0].trim(), lineParts[1].trim());
            }
        }
        return map;
    }

}
