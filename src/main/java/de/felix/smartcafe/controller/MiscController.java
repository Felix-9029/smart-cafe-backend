package de.felix.smartcafe.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/misc")
public class MiscController {

    @Value("${info.app.version}")
    private String version;

    public MiscController() {}

    @GetMapping(value = "/version", produces = "application/json")
    public String getVersion() {
        return "{\"version\": \"" + this.version + "\"}";
    }
}
