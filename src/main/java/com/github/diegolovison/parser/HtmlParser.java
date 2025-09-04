package com.github.diegolovison.parser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class HtmlParser {

    private static final Pattern CPOOL_PATTERN = Pattern.compile("const cpool = \\[(.*?)\\];", Pattern.DOTALL);
    private static final Pattern FUNCTIONS_PATTERN = Pattern.compile("(?m)^([a-z])\\((.*?)\\)$");
    private static final Pattern JS_STRING_LITERAL_PATTERN = Pattern.compile("'((?:\\\\.|[^'\\\\])*)'");

    public static List<List<FlameGraphData>> parse(File htmlFile) throws IOException {
        String content = new String(Files.readAllBytes(htmlFile.toPath()));

        Matcher cpoolMatcher = CPOOL_PATTERN.matcher(content);
        if (!cpoolMatcher.find()) {
            throw new IOException("Could not find 'cpool' variable in the HTML file.");
        }
        String cpoolContent = cpoolMatcher.group(1);
        List<String> cpoolList = new ArrayList<>();
        Matcher stringMatcher = JS_STRING_LITERAL_PATTERN.matcher(cpoolContent);
        while (stringMatcher.find()) {
            cpoolList.add(stringMatcher.group(1).replace("\\'", "'"));
        }
        String[] cpool = cpoolList.toArray(new String[0]);

        for (int i = 1; i < cpool.length; i++) {
            if (cpool[i].isEmpty()) continue;
            int prefixLen = cpool[i].charAt(0) - 32;
            if (prefixLen < 0 || prefixLen > cpool[i - 1].length()) continue;
            cpool[i] = cpool[i - 1].substring(0, prefixLen) + cpool[i].substring(1);
        }

        FlameGraphGenerator generator = new FlameGraphGenerator(cpool);
        Matcher functionsMatcher = FUNCTIONS_PATTERN.matcher(content);
        while (functionsMatcher.find()) {
            String function = functionsMatcher.group(1);
            String argString = functionsMatcher.group(2);
            if (argString == null || argString.isEmpty()) continue;

            List<String> trimmedArgs = Arrays.stream(argString.split(",")).map(String::trim).collect(Collectors.toList());
            int key = Integer.parseInt(trimmedArgs.get(0));

            switch (function) {
                case "f":
                    if (trimmedArgs.size() < 3) continue;
                    int level = Integer.parseInt(trimmedArgs.get(1));
                    int left = Integer.parseInt(trimmedArgs.get(2));
                    int width = trimmedArgs.size() > 3 && !trimmedArgs.get(3).isEmpty() ? Integer.parseInt(trimmedArgs.get(3)) : 0;
                    Boolean inln = trimmedArgs.size() > 4 && !trimmedArgs.get(4).isEmpty() ? !"0".equals(trimmedArgs.get(4)) : null;
                    String c1 = trimmedArgs.size() > 5 ? trimmedArgs.get(5) : null;
                    Integer integer = trimmedArgs.size() > 6 && !trimmedArgs.get(6).isEmpty() ? Integer.parseInt(trimmedArgs.get(6)) : null;
                    generator.f(key, level, left, width, inln, c1, integer);
                    break;
                case "u":
                case "n":
                    int uWidth = trimmedArgs.size() > 1 && !trimmedArgs.get(1).isEmpty() ? Integer.parseInt(trimmedArgs.get(1)) : 0;
                    Boolean uInln = trimmedArgs.size() > 2 && !trimmedArgs.get(2).isEmpty() ? !"0".equals(trimmedArgs.get(2)) : null;
                    String uC1 = trimmedArgs.size() > 3 ? trimmedArgs.get(3) : null;
                    Integer uInteger = trimmedArgs.size() > 4 && !trimmedArgs.get(4).isEmpty() ? Integer.parseInt(trimmedArgs.get(4)) : null;

                    if ("u".equals(function)) {
                        generator.u(key, uWidth, uInln, uC1, uInteger);
                    } else {
                        generator.n(key, uWidth, uInln, uC1, uInteger);
                    }
                    break;
                default:
                    System.err.println("Unknown function in async-profiler output: " + function);
            }
        }
        return generator.getLevels();
    }
}
