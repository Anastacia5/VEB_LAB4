package app.service;

import app.model.PointResult;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class StatisticsService {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private final List<PointResult> allPoints = new CopyOnWriteArrayList<>();
    private volatile LocalDateTime lastClear = LocalDateTime.now();

    public void add(PointResult result) {
        allPoints.add(result);
    }
    public synchronized void clear() {
        allPoints.clear();
        lastClear = LocalDateTime.now();
    }
    public int getTotal() {
        return allPoints.size();
    }
    public long getHits() {
        return allPoints.stream().filter(PointResult::isHit).count();
    }
    public long getMisses() {
        return getTotal() - getHits();
    }
    public String getLastClearFormatted() {
        return lastClear.format(FORMAT);
    }
}
