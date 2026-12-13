package Bai1_UnitTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class Giai_thuaTest {

    @Test
    void testTinhGiaiThua() {
        assertEquals(1, Giai_thua.tinhGiaiThua(0));
        assertEquals(1, Giai_thua.tinhGiaiThua(1));
        assertEquals(120, Giai_thua.tinhGiaiThua(5));
        assertEquals(720, Giai_thua.tinhGiaiThua(6));
    }

    @Test
    void testSoAm() {
        assertThrows(IllegalArgumentException.class, () -> Giai_thua.tinhGiaiThua(-1));
    }
}
