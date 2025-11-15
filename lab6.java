import java.util.*;

/**
 * --- ЧАСТИНА З ЛАБОРАТОРНОЇ №5 ---
 */
abstract class ElectricalAppliance {
    private String name;
    private double power;

    public ElectricalAppliance(String name, double power) {
        this.name = name;
        this.power = power;
    }

    public String getName() { return name; }
    public double getPower() { return power; }

    @Override
    public String toString() {
        return String.format("Appliance{name='%s', power=%.1f}", name, power);
    }
}

class KitchenAppliance extends ElectricalAppliance {
    public KitchenAppliance(String name, double power) { super(name, power); }
}

class ComputingDevice extends ElectricalAppliance {
    public ComputingDevice(String name, double power) { super(name, power); }
}

/**
 * --- ЛАБОРАТОРНА №6 ---
 * Реалізація інтерфейсу List на основі масиву.
 */
class ApplianceList<E extends ElectricalAppliance> implements List<E> {

    private static final int INITIAL_CAPACITY = 15;
    private static final double GROWTH_FACTOR = 0.3; // 30%

    private Object[] elements;
    private int size;

    public ApplianceList() {
        this.elements = new Object[INITIAL_CAPACITY];
        this.size = 0;
    }

    public ApplianceList(E item) {
        this();
        add(item);
    }

    public ApplianceList(Collection<? extends E> collection) {
        int inputSize = collection.size();
        int capacity = Math.max(INITIAL_CAPACITY, (int) (inputSize * (1 + GROWTH_FACTOR)));
        this.elements = new Object[capacity];
        this.size = 0;
        for (E item : collection) {
            add(item);
        }
    }

    private void increaseCapacity() {
        int oldCapacity = elements.length;
        int newCapacity = oldCapacity + (int) (oldCapacity * GROWTH_FACTOR);
        if (newCapacity <= oldCapacity) {
            newCapacity = oldCapacity + 1;
        }
        elements = Arrays.copyOf(elements, newCapacity);
        System.out.println("[LOG] Array resized. Old: " + oldCapacity + ", New: " + newCapacity);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (size == elements.length) {
            increaseCapacity();
        }
        elements[size++] = e;
        return true;
    }

    @Override
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        if (size == elements.length) {
            increaseCapacity();
        }
        // Зсуваємо елементи вправо, щоб звільнити місце
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = element;
        size++;
    }

    @SuppressWarnings("unchecked")
    @Override
    public E get(int index) {
        checkIndex(index);
        return (E) elements[index];
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index);
        @SuppressWarnings("unchecked")
        E oldValue = (E) elements[index];
        elements[index] = element;
        return oldValue;
    }

    @Override
    public boolean remove(Object o) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(o, elements[i])) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        @SuppressWarnings("unchecked")
        E oldValue = (E) elements[index];

        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }
        elements[--size] = null;
        return oldValue;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(o, elements[i])) return i;
        }
        return -1;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < size;
            }

            @SuppressWarnings("unchecked")
            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return (E) elements[currentIndex++];
            }
        };
    }

    // --- Заглушки ---
    @Override public Object[] toArray() { return Arrays.copyOf(elements, size); }
    
    @SuppressWarnings("unchecked")
    @Override public <T> T[] toArray(T[] a) { 
        if (a.length < size) return (T[]) Arrays.copyOf(elements, size, a.getClass());
        System.arraycopy(elements, 0, a, 0, size);
        if (a.length > size) a[size] = null;
        return a;
    }
    @Override public boolean containsAll(Collection<?> c) { for(Object e : c) if(!contains(e)) return false; return true; }
    @Override public boolean addAll(Collection<? extends E> c) { for(E e : c) add(e); return true; }
    @Override public boolean addAll(int index, Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(Collection<?> c) { boolean m = false; for(Object e : c) if(remove(e)) m = true; return m; }
    @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public void clear() { for(int i=0; i<size; i++) elements[i]=null; size=0; }
    @Override public int lastIndexOf(Object o) { throw new UnsupportedOperationException(); }
    @Override public ListIterator<E> listIterator() { throw new UnsupportedOperationException(); }
    @Override public ListIterator<E> listIterator(int index) { throw new UnsupportedOperationException(); }
    @Override public List<E> subList(int fromIndex, int toIndex) { throw new UnsupportedOperationException(); }
}

public class lab6 {
    public static void main(String[] args) {
        System.out.println("Lab Work No.6 - Custom Collection");
        System.out.println("Student: Tsyhanenko Hryhorii, Variant (List + Array +30%)\n");

        // 1. Test Constructor 1
        System.out.println("--- Test 1: Empty Constructor ---");
        ApplianceList<ElectricalAppliance> list1 = new ApplianceList<>();
        list1.add(new KitchenAppliance("Microwave", 1200));
        list1.add(new ComputingDevice("Laptop", 65));
        
        // Тест нового методу add(index, element)
        list1.add(0, new KitchenAppliance("Toaster", 800)); // Вставка на початок
        
        System.out.println("List 1 size: " + list1.size());
        System.out.println("Element 0 (should be Toaster): " + list1.get(0));

        // 2. Test Constructor 2
        System.out.println("\n--- Test 2: Single Element Constructor ---");
        ApplianceList<ElectricalAppliance> list2 = new ApplianceList<>(new KitchenAppliance("Fridge", 300));
        System.out.println("List 2 contains: " + list2.get(0));

        // 3. Test Constructor 3
        System.out.println("\n--- Test 3: Collection Constructor ---");
        List<ElectricalAppliance> standardList = new ArrayList<>();
        standardList.add(new ComputingDevice("Router", 15));
        standardList.add(new KitchenAppliance("Blender", 500));
        
        ApplianceList<ElectricalAppliance> list3 = new ApplianceList<>(standardList);
        System.out.println("List 3 size: " + list3.size());
        for (ElectricalAppliance app : list3) {
            System.out.println(app);
        }

        // 4. Test Growth Strategy
        System.out.println("\n--- Test 4: Growth Strategy (Start 15, +30%) ---");
        ApplianceList<ElectricalAppliance> growthList = new ApplianceList<>();
        
        for (int i = 1; i <= 15; i++) {
            growthList.add(new ComputingDevice("Device #" + i, 10 + i));
        }
        System.out.println("Added 15 items. Capacity should be full.");

        System.out.println("Adding 16th item...");
        growthList.add(new ComputingDevice("Trigger Device", 999));
        
        System.out.println("Current size: " + growthList.size());
        System.out.println("Last item: " + growthList.get(15));
    }
}