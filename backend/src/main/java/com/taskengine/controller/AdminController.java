package com.taskengine.controller;

import com.taskengine.service.WorkerControlService;
import com.taskengine.reaper.Reaper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final WorkerControlService workerControlService;
    private final Reaper reaper;

    public AdminController(WorkerControlService workerControlService, Reaper reaper) {
        this.workerControlService = workerControlService;
        this.reaper = reaper;
    }

    @PostMapping("/workers/pause")
    public ResponseEntity<String> pause() {
        workerControlService.pauseWorkers();
        return ResponseEntity.ok("{\"status\":\"workers paused\"}");
    }

    @PostMapping("/workers/resume")
    public ResponseEntity<String> resume() {
        workerControlService.resumeWorkers();
        return ResponseEntity.ok("{\"status\":\"workers resumed\"}");
    }

    @PostMapping("/reaper/run")
    public ResponseEntity<String> triggerReaper() {
        reaper.runOnce();
        return ResponseEntity.ok("{\"status\":\"reaper triggered\"}");
    }
}