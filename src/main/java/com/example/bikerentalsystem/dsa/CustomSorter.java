package com.example.bikerentalsystem.dsa;

import java.util.Comparator;
import java.util.List;

/**
 * A simple implementation of the QuickSort algorithm.
 * Provides sorting for lists and arrays without using built-in sorting methods.
 */
public class CustomSorter {
    
    /**
     * Sorts a list using QuickSort algorithm with a custom comparator.
     * @param <T> The type of elements in the list
     * @param list The list to be sorted
     * @param comparator The comparator to determine the order
     */
    public static <T> void quickSort(List<T> list, Comparator<? super T> comparator) {
        if (list == null || list.size() <= 1) {
            return; // Already sorted or empty
        }
        quickSort(list, 0, list.size() - 1, comparator);
    }
    
    /**
     * Sorts a list of comparable elements using QuickSort.
     * @param <T> The type of elements in the list
     * @param list The list to be sorted
     */
    public static <T extends Comparable<? super T>> void quickSort(List<T> list) {
        if (list == null || list.size() <= 1) {
            return; // Already sorted or empty
        }
        quickSort(list, 0, list.size() - 1, (a, b) -> a.compareTo(b));
    }
    
    /**
     * Internal method to recursively sort a list using QuickSort.
     */
    private static <T> void quickSort(List<T> list, int low, int high, Comparator<? super T> comparator) {
        if (low < high) {
            int pivotIndex = partition(list, low, high, comparator);
            quickSort(list, low, pivotIndex - 1, comparator);
            quickSort(list, pivotIndex + 1, high, comparator);
        }
    }
    
    /**
     * Partitions a list around a pivot element.
     */
    private static <T> int partition(List<T> list, int low, int high, Comparator<? super T> comparator) {
        T pivot = list.get(high);
        int i = low - 1;
        
        for (int j = low; j < high; j++) {
            if (comparator.compare(list.get(j), pivot) <= 0) {
                i++;
                // Swap elements
                T temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }
        
        // Place pivot in its final position
        T temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);
        
        return i + 1;
    }
    
    /**
     * Sorts an array using QuickSort algorithm with a custom comparator.
     * @param <T> The type of elements in the array
     * @param array The array to be sorted
     * @param comparator The comparator to determine the order
     */
    public static <T> void quickSort(T[] array, Comparator<? super T> comparator) {
        if (array == null || array.length <= 1) {
            return; // Already sorted or empty
        }
        quickSort(array, 0, array.length - 1, comparator);
    }
    
    /**
     * Sorts an array of comparable elements using QuickSort.
     * @param <T> The type of elements in the array
     * @param array The array to be sorted
     */
    public static <T extends Comparable<? super T>> void quickSort(T[] array) {
        if (array == null || array.length <= 1) {
            return; // Already sorted or empty
        }
        quickSort(array, 0, array.length - 1, (a, b) -> a.compareTo(b));
    }
    
    /**
     * Internal method to recursively sort an array using QuickSort.
     */
    private static <T> void quickSort(T[] array, int low, int high, Comparator<? super T> comparator) {
        if (low < high) {
            int pivotIndex = partition(array, low, high, comparator);
            quickSort(array, low, pivotIndex - 1, comparator);
            quickSort(array, pivotIndex + 1, high, comparator);
        }
    }
    
    /**
     * Partitions an array around a pivot element.
     */
    private static <T> int partition(T[] array, int low, int high, Comparator<? super T> comparator) {
        T pivot = array[high];
        int i = low - 1;
        
        for (int j = low; j < high; j++) {
            if (comparator.compare(array[j], pivot) <= 0) {
                i++;
                // Swap elements
                T temp = array[i];
                array[i] = array[j];
                array[j] = temp;
            }
        }
        
        // Place pivot in its final position
        T temp = array[i + 1];
        array[i + 1] = array[high];
        array[high] = temp;
        
        return i + 1;
    }
}
