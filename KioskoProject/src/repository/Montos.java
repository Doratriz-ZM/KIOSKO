package repository;

import java.math.BigDecimal;
import java.math.RoundingMode;


final class Montos {
    private Montos() {}
    static BigDecimal dinero(double v) { return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP); }
}
