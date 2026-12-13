package Bai1_UnitTest;

import java.util.ArrayList;
import java.util.List;

public class BaiTapJava {

    public static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    // 1. Liet ke tat ca cac so nguyen to nho hon n
    public static List<Integer> listPrimesLessThanN(int n) {
        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i < n; i++) {
            if (isPrime(i)) {
                primes.add(i);
            }
        }
        return primes;
    }

    // 2. Liet ke n so nguyen to dau tien
    public static List<Integer> listFirstNPrimes(int n) {
        List<Integer> primes = new ArrayList<>();
        int count = 0;
        int num = 2;
        while (count < n) {
            if (isPrime(num)) {
                primes.add(num);
                count++;
            }
            num++;
        }
        return primes;
    }

    // 3. Liet ke tat ca cac so nguyen to co 5 chu so
    public static List<Integer> list5DigitPrimes() {
        List<Integer> primes = new ArrayList<>();
        for (int i = 10000; i <= 99999; i++) {
            if (isPrime(i)) {
                primes.add(i);
            }
        }
        return primes;
    }

    // 4. Phan tich so nguyen n thanh cac thua so nguyen to
    public static List<Integer> primeFactors(int n) {
        List<Integer> factors = new ArrayList<>();
        int temp = Math.abs(n);
        for (int i = 2; i * i <= temp; i++) {
            while (temp % i == 0) {
                factors.add(i);
                temp /= i;
            }
        }
        if (temp > 1) {
            factors.add(temp);
        }
        return factors;
    }

    // 5. Tinh tong cac chu so cua mot so nguyen n
    public static int sumOfDigits(int n) {
        int sum = 0;
        int temp = Math.abs(n);
        while (temp > 0) {
            sum += temp % 10;
            temp /= 10;
        }
        return sum;
    }

    // 6. Tim cac so thuan nghich co 6 chu so
    public static boolean isPalindrome(int n) {
        int original = Math.abs(n);
        int reversed = 0;
        int temp = original;
        while (temp > 0) {
            reversed = reversed * 10 + (temp % 10);
            temp /= 10;
        }
        return original == reversed;
    }

    public static List<Integer> list6DigitPalindromes() {
        List<Integer> palindromes = new ArrayList<>();
        for (int i = 100000; i <= 999999; i++) {
            if (isPalindrome(i)) {
                palindromes.add(i);
            }
        }
        return palindromes;
    }

    // 7. Liet ke cac so Fibonacci nho hon n la so nguyen to
    public static List<Integer> listFibonacciPrimesLessThanN(int n) {
        List<Integer> fibPrimes = new ArrayList<>();
        int a = 0;
        int b = 1;
        while (b < n) {
            if (isPrime(b)) {
                fibPrimes.add(b);
            }
            int next = a + b;
            a = b;
            b = next;
        }
        return fibPrimes;
    }
}
