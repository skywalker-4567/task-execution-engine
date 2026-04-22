package com.taskengine.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class WorkerControlService {
    private final AtomicBoolean paused = new AtomicBoolean(false);

    public void pauseWorkers() { paused.set(true); }
    public void resumeWorkers() { paused.set(false); }
    public boolean isPaused() { return paused.get(); }
}