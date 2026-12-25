package app.controller;

import app.model.PointResult;
import app.service.AreaService;
import app.service.SessionRegistry;
import app.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// проверка точек
@RestController
public class PointController {
    private static final Set<String> FORM_X_VALUES = Set.of("-2", "-1.5", "-1", "-0.5", "0", "0.5", "1", "1.5", "2");
    private static final Set<String> R_VALUES = Set.of("1", "2", "3", "4", "5");
    private static final BigDecimal MIN_Y = BigDecimal.valueOf(-5);
    private static final BigDecimal MAX_Y = BigDecimal.valueOf(5);

    private final AreaService areaService;
    private final StatisticsService statistics;

    public PointController(AreaService areaService, StatisticsService statistics) {
        this.areaService = areaService;
        this.statistics = statistics;
    }

    @GetMapping("/points")
    public ResponseEntity<Map<String, Object>> checkPoint(
            @RequestParam(name = "x") String x,
            @RequestParam(name = "y") String y,
            @RequestParam(name = "r") String r,
            @RequestParam(name = "graph", defaultValue = "false") boolean graph,
            HttpSession session) {
        try {
            BigDecimal bx = parseDecimal(x);
            BigDecimal by = parseDecimal(y);
            BigDecimal br = parseDecimal(r);

            if (!graph && !FORM_X_VALUES.contains(canonical(bx))) {
                return error("Недопустимое значение X.");
            }
            if (!graph && (by.compareTo(MIN_Y) < 0 || by.compareTo(MAX_Y) > 0)) {
                return error("Y должен находиться в диапазоне от -5 до 5.");
            }
            if (!R_VALUES.contains(canonical(br))) {
                return error("R должен быть одним из значений 1, 2, 3, 4, 5.");
            }

            boolean hit = areaService.contains(bx, by, br);
            PointResult result = new PointResult(bx, by, br, hit, LocalDateTime.now());

            // сохраняем в HTTP-сессию
            @SuppressWarnings("unchecked")
            List<PointResult> history = (List<PointResult>) session.getAttribute(SessionRegistry.HISTORY_ATTRIBUTE);
            if (history == null) history = new ArrayList<>();
            history.add(0, result);
            session.setAttribute(SessionRegistry.HISTORY_ATTRIBUTE, history);

            statistics.add(result);

            // формируем json
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("x", bx.toPlainString());
            response.put("y", by.toPlainString());
            response.put("r", br.toPlainString());
            response.put("hit", hit);
            response.put("time", result.getFormattedTime());
            return ResponseEntity.ok(response);
        } catch (NumberFormatException exception) {
            return error("X, Y и R должны быть числами");
        }
    }

    private BigDecimal parseDecimal(String value) {
        String normalized = value.trim().replace(',', '.');
        if (!normalized.matches("[+-]?(?:\\d+(?:\\.\\d*)?|\\.\\d+)")) {
            throw new NumberFormatException("Некорректное десятичное число");
        }
        return new BigDecimal(normalized);
    }

    private String canonical(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private ResponseEntity<Map<String, Object>> error(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", message));
    }
}
