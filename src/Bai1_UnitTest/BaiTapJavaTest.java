package Bai1_UnitTest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class BaiTapJavaTest {

    @Test
    @DisplayName("Test 1: Liet ke cac so nguyen to nho hon n")
    void testListPrimesLessThanN() {
        List<Integer> expected = Arrays.asList(2, 3, 5, 7, 11, 13, 17, 19);
        assertEquals(expected, BaiTapJava.listPrimesLessThanN(20));
        assertTrue(BaiTapJava.listPrimesLessThanN(2).isEmpty());
    }

    @Test
    @DisplayName("Test 2: Liet ke n so nguyen to dau tien")
    void testListFirstNPrimes() {
        List<Integer> expected = Arrays.asList(2, 3, 5, 7, 11);
        assertEquals(expected, BaiTapJava.listFirstNPrimes(5));
        assertTrue(BaiTapJava.listFirstNPrimes(0).isEmpty());
    }

    @Test
    @DisplayName("Test 3: Liet ke cac so nguyen to co 5 chu so")
    void testList5DigitPrimes() {
        List<Integer> primes = BaiTapJava.list5DigitPrimes();
        assertFalse(primes.isEmpty());
        assertEquals(10007, primes.get(0));
        assertEquals(99991, primes.get(primes.size() - 1));
        assertTrue(primes.stream().allMatch(BaiTapJava::isPrime));
    }

    @Test
    @DisplayName("Test 4: Phan tich so nguyen thanh thua so nguyen to")
    void testPrimeFactors() {
        assertEquals(Arrays.asList(2, 2, 7), BaiTapJava.primeFactors(28));
        assertEquals(Arrays.asList(2, 3, 5), BaiTapJava.primeFactors(30));
        assertEquals(Arrays.asList(13), BaiTapJava.primeFactors(13));
    }

    @Test
    @DisplayName("Test 5: Tinh tong cac chu so")
    void testSumOfDigits() {
        assertEquals(10, BaiTapJava.sumOfDigits(1234));
        assertEquals(15, BaiTapJava.sumOfDigits(555));
        assertEquals(0, BaiTapJava.sumOfDigits(0));
    }

    @Test
    @DisplayName("Test 6: So thuan nghich co 6 chu so")
    void testPalindromes() {
        assertTrue(BaiTapJava.isPalindrome(123321));
        assertFalse(BaiTapJava.isPalindrome(123456));

        List<Integer> palindromes = BaiTapJava.list6DigitPalindromes();
        assertEquals(900, palindromes.size());
        assertEquals(100001, palindromes.get(0));
        assertEquals(999999, palindromes.get(palindromes.size() - 1));
    }

    @Test
    @DisplayName("Test 7: So Fibonacci nho hon n la so nguyen to")
    void testFibonacciPrimes() {
        // Day Fibonacci: 0, 1, 1, 2, 3, 5, 8, 13, 21, 34, 55, ...
        // Cac so nguyen to: 2, 3, 5, 13
        assertEquals(Arrays.asList(2, 3, 5, 13), BaiTapJava.listFibonacciPrimesLessThanN(20));
    }
}
