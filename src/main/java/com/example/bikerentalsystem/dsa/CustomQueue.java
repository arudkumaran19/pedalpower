package com.example.bikerentalsystem.dsa;

/**
 * A simple implementation of a Queue data structure using an array.
 * @param <T> The type of elements stored in the queue
 */
public class CustomQueue<T> {
    private Object[] elements;
    private int front;
    private int rear;
    private int size;
    private int capacity;
    
    // Default capacity
    private static final int DEFAULT_CAPACITY = 10;
    
    /**
     * Constructs an empty queue with the default capacity.
     */
    public CustomQueue() {
        this(DEFAULT_CAPACITY);
    }
    
    /**
     * Constructs an empty queue with the specified capacity.
     * @param initialCapacity the initial capacity of the queue
     */
    public CustomQueue(int initialCapacity) {
        this.capacity = Math.max(initialCapacity, 1);
        this.elements = new Object[capacity];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }
    
    /**
     * Adds an element to the end of the queue.
     * @param item the element to add
     */
    public void enqueue(T item) {
        if (size == capacity) {
            resize();
        }
        rear = (rear + 1) % capacity;
        elements[rear] = item;
        size++;
    }
    
    /**
     * Adds an element to the end of the queue (alias for enqueue).
     * @param item the element to add
     * @return true (as specified by Collection.add)
     */
    public boolean add(T item) {
        enqueue(item);
        return true;
    }
    
    /**
     * Removes and returns the element at the front of the queue.
     * @return the element at the front of the queue
     * @throws IllegalStateException if the queue is empty
     */
    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }
        
        T item = (T) elements[front];
        elements[front] = null; // Help garbage collection
        front = (front + 1) % capacity;
        size--;
        
        return item;
    }
    
    /**
     * Returns, but does not remove, the element at the front of the queue.
     * @return the element at the front of the queue
     * @throws IllegalStateException if the queue is empty
     */
    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }
        return (T) elements[front];
    }
    
    /**
     * Returns the number of elements in the queue.
     * @return the number of elements
     */
    public int size() {
        return size;
    }
    
    /**
     * Returns whether the queue is empty.
     * @return true if the queue is empty
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Removes all elements from the queue.
     */
    public void clear() {
        for (int i = 0; i < capacity; i++) {
            elements[i] = null;
        }
        front = 0;
        rear = -1;
        size = 0;
    }
    
    /**
     * Checks if the queue contains the specified element.
     * @param item element to check for
     * @return true if this queue contains the element
     */
    public boolean contains(T item) {
        if (item == null || isEmpty()) {
            return false;
        }
        
        int index = front;
        for (int i = 0; i < size; i++) {
            if (item.equals(elements[index])) {
                return true;
            }
            index = (index + 1) % capacity;
        }
        
        return false;
    }
    
    /**
     * Removes a single instance of the specified element from this queue.
     * @param item element to be removed
     * @return true if the element was removed
     */
    public boolean remove(T item) {
        if (item == null || isEmpty()) {
            return false;
        }
        
        // Find the item
        int index = front;
        int itemIndex = -1;
        
        for (int i = 0; i < size; i++) {
            if (item.equals(elements[index])) {
                itemIndex = index;
                break;
            }
            index = (index + 1) % capacity;
        }
        
        // If item not found
        if (itemIndex == -1) {
            return false;
        }
        
        // Create a new array and copy all elements except the one to be removed
        Object[] newElements = new Object[capacity];
        int newIndex = 0;
        
        index = front;
        for (int i = 0; i < size; i++) {
            if (index != itemIndex) {
                newElements[newIndex++] = elements[index];
            }
            index = (index + 1) % capacity;
        }
        
        // Update the queue
        elements = newElements;
        front = 0;
        rear = size - 2; // -1 for the removed element, -1 for zero-based indexing
        size--;
        
        return true;
    }
    
    /**
     * Increases the capacity of the queue.
     */
    private void resize() {
        int newCapacity = capacity * 2;
        Object[] newElements = new Object[newCapacity];
        
        // Copy elements to the new array
        int index = front;
        for (int i = 0; i < size; i++) {
            newElements[i] = elements[index];
            index = (index + 1) % capacity;
        }
        
        elements = newElements;
        front = 0;
        rear = size - 1;
        capacity = newCapacity;
    }
    
    /**
     * Removes all elements that satisfy the given predicate.
     * @param filter A predicate which returns true for elements to be removed
     * @return true if any elements were removed
     */
    @SuppressWarnings("unchecked")
    public boolean removeIf(java.util.function.Predicate<? super T> filter) {
        if (isEmpty()) {
            return false;
        }
        
        boolean removed = false;
        Object[] newElements = new Object[capacity];
        int newIndex = 0;
        
        // Copy only elements that don't match the filter
        int index = front;
        for (int i = 0; i < size; i++) {
            T element = (T) elements[index];
            if (!filter.test(element)) {
                newElements[newIndex++] = element;
            } else {
                removed = true;
            }
            index = (index + 1) % capacity;
        }
        
        if (removed) {
            elements = newElements;
            front = 0;
            rear = newIndex - 1;
            size = newIndex;
        }
        
        return removed;
    }
}
