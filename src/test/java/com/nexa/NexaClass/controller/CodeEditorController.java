package com.nexa.NexaClass.controller;

import com.nexa.NexaClass.service.CodeExecutionService;
import com.nexa.NexaClass.dto.CodeRequest;
import com.nexa.NexaClass.dto.CodeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/code")
public class CodeEditorController {

    @Autowired
    private CodeExecutionService codeExecutionService;

    @PostMapping("/run")
    public CodeResponse runCode(@RequestBody CodeRequest request) {
        return codeExecutionService.executeCode(request.getCode(), request.getLanguage());
    }
}
