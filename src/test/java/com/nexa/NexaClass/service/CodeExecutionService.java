package com.nexa.NexaClass.service;

import com.nexa.NexaClass.dto.CodeResponse;
import org.springframework.stereotype.Service;

import java.io.*;

@Service
public class CodeExecutionService {

    public CodeResponse executeCode(String code, String language) {

        String fileExtension;
        String compileCommand = null;
        String runCommand;
        String filename;

        try {
            switch (language.toLowerCase()) {
                case "java":
                    fileExtension = ".java";
                    filename = "Main"; // Java class must be named Main
                    compileCommand = "javac " + filename + fileExtension;
                    runCommand = "java " + filename;
                    break;
                case "python":
                    fileExtension = ".py";
                    filename = "main";
                    runCommand = "python3 " + filename + fileExtension;
                    break;
                case "c":
                    fileExtension = ".c";
                    filename = "main";
                    compileCommand = "gcc " + filename + fileExtension + " -o " + filename;
                    runCommand = "./" + filename;
                    break;
                case "cpp":
                    fileExtension = ".cpp";
                    filename = "main";
                    compileCommand = "g++ " + filename + fileExtension + " -o " + filename;
                    runCommand = "./" + filename;
                    break;
                default:
                    return new CodeResponse("", "Unsupported language: " + language);
            }

            // Save the code to a file
            File file = new File(filename + fileExtension);
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(code);
            }

            // Compile if needed
            if (compileCommand != null) {
                Process compile = Runtime.getRuntime().exec(compileCommand);
                String compileError = getStreamAsString(compile.getErrorStream());
                compile.waitFor();
                if (!compileError.isEmpty()) {
                    return new CodeResponse("", compileError);
                }
            }

            // Run the code
            Process run = Runtime.getRuntime().exec(runCommand);
            String output = getStreamAsString(run.getInputStream());
            String error = getStreamAsString(run.getErrorStream());
            run.waitFor();

            return new CodeResponse(output, error);

        } catch (Exception e) {
            return new CodeResponse("", "Exception: " + e.getMessage());
        }
    }

    private String getStreamAsString(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        return sb.toString();
    }
}
