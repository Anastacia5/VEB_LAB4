package app.controller;

import app.model.PointResult;
import app.service.SessionRegistry;
import app.service.StatisticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.ArrayList;
import java.util.List;

// контроллер 2 страниц и обработка запроса очистки состояния
@Controller
public class PageController {
    private final StatisticsService statistics;
    private final SessionRegistry sessions;

    public PageController(StatisticsService statistics, SessionRegistry sessions) {
        this.statistics = statistics;
        this.sessions = sessions;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/stats";
    }

    // первая страница
    @GetMapping("/stats")
    public String statisticsPage(Model model) {
        model.addAttribute("total", statistics.getTotal());
        model.addAttribute("hits", statistics.getHits());
        model.addAttribute("misses", statistics.getMisses());
        model.addAttribute("lastClear", statistics.getLastClearFormatted());
        return "stats";
    }

    // вторая страница
    @GetMapping("/app")
    public String applicationPage(Model model, HttpSession session) {
        model.addAttribute("studentName", "Трескова Анастасия Евгеньевна");
        model.addAttribute("group", "P3207");
        model.addAttribute("variant", "883434");
        model.addAttribute("history", getHistory(session));
        return "app";
    }

    // очистка состояния
    @PostMapping("/clear")
    public String clearAll() {
        statistics.clear();
        sessions.clearAllHistories();
        return "redirect:/stats";
    }
    // получаем историю
    @SuppressWarnings("unchecked")
    private List<PointResult> getHistory(HttpSession session) {
        List<PointResult> history = (List<PointResult>) session.getAttribute(SessionRegistry.HISTORY_ATTRIBUTE);
        if (history == null) {
            history = new ArrayList<>();
            session.setAttribute(SessionRegistry.HISTORY_ATTRIBUTE, history);
        }
        return history;
    }
}
