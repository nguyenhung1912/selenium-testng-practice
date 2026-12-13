package Bai1_UnitTest;

public class Giai_thua {
    public static long tinhGiaiThua(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n phai >= 0");
        }
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
}
