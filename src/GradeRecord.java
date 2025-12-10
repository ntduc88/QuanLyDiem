import java.util.ArrayList;
import java.util.List;

public class GradeRecord {
    private List<Double> tx = new ArrayList<>();
    private Double gk = null;
    private Double ck = null;

    public void addTx(double score) { tx.add(score); }
    public void setGk(double score) { gk = score; }
    public void setCk(double score) { ck = score; }
    public List<Double> getTx() { return tx; }

    public double getAverage() {
        int txCount = tx.size();
        double sumTx = 0;
        for (Double d : tx) sumTx += d;
        double numerator = sumTx + (gk == null ? 0 : gk * 2) + (ck == null ? 0 : ck * 3);
        double denom = txCount * 1 + 2 + 3;
        if (denom == 0) return 0.0;
        return numerator / denom;
    }

    @Override
    public String toString() {
        return String.format("TX=%s | GK=%s | CK=%s | DTB=%.2f", tx.toString(), gk, ck, getAverage());
    }
}
