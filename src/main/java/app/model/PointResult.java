package app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PointResult {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final BigDecimal x;
    private final BigDecimal y;
    private final BigDecimal r;
    private final boolean hit;
    private final LocalDateTime checkedAt;

    public PointResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, LocalDateTime checkedAt) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.checkedAt = checkedAt;
    }

    public BigDecimal getX() { return x; }
    public BigDecimal getY() { return y; }
    public BigDecimal getR() { return r; }
    public boolean isHit() { return hit; }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }
    public String getFormattedTime() {
        return checkedAt.format(FORMAT);
    }
}
