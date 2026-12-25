package app.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class AreaService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    public boolean contains(BigDecimal x, BigDecimal y, BigDecimal r) {
        // четверть круга
        boolean quarterCircle = x.compareTo(ZERO) >= 0
                && y.compareTo(ZERO) >= 0
                && x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0;

        // треугольник
        BigDecimal halfR = r.divide(TWO);
        boolean triangle = x.compareTo(halfR.negate()) >= 0
                && x.compareTo(ZERO) <= 0
                && y.compareTo(ZERO) >= 0
                && y.compareTo(x.add(halfR)) <= 0;

        // прямоугольник
        boolean rectangle = x.compareTo(ZERO) >= 0
                && x.compareTo(r) <= 0
                && y.compareTo(r.negate()) >= 0
                && y.compareTo(ZERO) <= 0;

        return quarterCircle || triangle || rectangle;
    }
}
