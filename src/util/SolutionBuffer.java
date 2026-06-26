package util;

/***
 * From HAHA @lehrbaum2012
 */
public interface SolutionBuffer {
    public void add(int idx, double fitness);
    public boolean contains(int idx, double fitness);
}

