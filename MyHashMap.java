
import java.util.AbstractSet;
import java.util.HashMap;
import java.util.Objects;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

/* Необходимо написать собственную реализацию HashMap.
 Обязательные методы: get, put, remove.
*/
class SimpleHashMap <K, V> {

    private static final int DEFAULT_CAPACITY = 8;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private transient Node<K, V>[] table;
    private int size;

    class Node <K, V> {
        K key;
        V value;
        Node next;
    
        public Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
        public final K getKey()        { return key; }
        public final V getValue()      { return value; }
        public final String toString() { return key + "=" + value; }

        public final int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

        public final V setValue(V newValue) {
            V oldValue = value;
            value = newValue;
            return oldValue;
        }

        public final boolean equals(Object o) {
            if (o == this)
                return true;

            return o instanceof Map.Entry<?, ?> e
                    && Objects.equals(key, e.getKey())
                    && Objects.equals(value, e.getValue());
        }
    }

    public SimpleHashMap() {
        size = 0;
        table = new Node[DEFAULT_CAPACITY];
    }

    private int getHash(K key) {
        int hash = Objects.hashCode(key) % table.length;
        return (hash < 0) ? hash + table.length : hash;
    }
/*
 * method from the assignment --> put -- добавление элемента
*/
    public V put(K key, V value) {
        /* resizse or not */
        if(size > DEFAULT_LOAD_FACTOR * table.length){
            System.out.println(RED + "[debug] size = " + size +"\n table.length = " + table.length + RESET);
            resize();
            System.out.println(RED + "[debug-after] size = " + size +"\n table.length = " + table.length + RESET);
        }

        int hash = getHash(key);
        if (table[hash] == null) {
            table[hash] = new Node(key, value);
            size++;
            return value;
        } else { //if hash exist
            Node current = table[hash];
            while (true) {
                if (current.key == key) {
                    current.value = value; // обновляем значение
                    //size++;
                    return value;
                }
                if (current.next == null) {
                    current.next = new Node(key, value);
                    size++;
                    return value;
                }
                current = current.next;
            }
        }
        
    }

/*
 * get method main (1)
*/
    public V get(K key) {
        int hash = getHash(key);
        Node current = table[hash];
        while (current != null) {
            if (current.key == key) {
                return (V)current.value; // возвращаем значение
            }
            current = current.next;
        }
        return null; // если ключ не найден
    }
/**
 * method from the assignment
 */
    public V remove(K key) {
        int hash = getHash(key);
        Node current = table[hash];
        Node previous = null;

        while (current != null) {
            if (current.key == key) {
                V ret = (V)current.value;
                if (previous == null) {
                    table[hash] = current.next; // удаляем первый элемент
                } else {
                    previous.next = current.next; // удаляем элемент из цепочки
                }
                size--;
                return ret;
            }
            previous = current;
            current = current.next;
        }
        return null;

    }

    public boolean containsKey(K key) {
        int hash = getHash(key);
        Node current = table[hash];
        while (current != null) {
            if (current.key.equals(key)) {
                return true; // Ключ найден
            }
            current = current.next;
        }
        return false; // Ключ не найден
    }

    private void resize() {
        int newCapacity = table.length * 2; // Увеличиваем размер в 2 раза
        Node<K, V>[] newTable = new Node[newCapacity]; // Создаем новую таблицу
        // Переносим все элементы из старой таблицы в новую
        for (Node<K, V> entry : table) {
            while (entry != null) {
                Node<K, V> next = entry.next; // Сохраняем ссылку на следующий узел
                // Пересчитываем хэш для нового размера таблицы
                int newHash = Objects.hashCode(entry.key) % newCapacity;
                if (newHash < 0) newHash += newCapacity; // Обработка отрицательного хэша
                
                // Вставляем узел в новую таблицу (в начало цепочки)
                entry.next = newTable[newHash];
                newTable[newHash] = entry;
                entry = next; // Переходим к следующему узлу в старой таблице
            }
        }
        
        table = newTable; // Обновляем ссылку на таблицу
    }

    @Override
    public String toString() {
        String res = "[";
        for (Node<K, V> entry : table) {
            while (entry != null) {
                res += entry.key;
                res += "; ";
                entry = entry.next; // Переходим к следующему элементу
            }
        }
        res = res.substring(0, res.length() - 2);
        res += "]";
        return res;
    }

    public int size() {
        return size; 
    }

    public java.util.Set<K> keySet() {
    return new AbstractSet<K>() {
        @Override
        public Iterator<K> iterator() {
            return new Iterator<K>() {
                private int currentIndex = 0;
                private Node<K, V> currentNode = null;
                private Node<K, V> nextNode = findNextNode();

                private Node<K, V> findNextNode() {
                    // Если есть следующий элемент в текущей цепочке
                    if (currentNode != null && currentNode.next != null) {
                        currentNode = currentNode.next;
                        return currentNode;
                    }
                    
                    // Ищем следующую непустую ячейку в таблице
                    while (currentIndex < table.length) {
                        if (table[currentIndex] != null) {
                            currentNode = table[currentIndex++];
                            return currentNode;
                        }
                        currentIndex++;
                    }
                    
                    return null;
                }

                @Override
                public boolean hasNext() {
                    return nextNode != null;
                }

                @Override
                public K next() {
                    if (!hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Node<K, V> nodeToReturn = nextNode;
                    nextNode = findNextNode();
                    return nodeToReturn.key;
                }
            };
        }

        @Override
        public int size() {
            return size;
        }
    };
}

    

    public static void main(String[] args) {

        HashMap h = new HashMap();
        h.put(123, "qwe");
        h.put(12, "rewq");
        System.out.println(YELLOW + "[Default map] --> " + h +"; SIZE = " + h.size() + RESET);

        HashMap<String, Integer> map = new HashMap<>();

        for (int i = 0; i < 20; i++) {
            map.put("Key" + i, i);
            System.out.println(CYAN_UNDERLINED + "Added Key = " + i + ": Current size = " + map.size() + RESET);
        }

        SimpleHashMap myHashMap = new SimpleHashMap();
        myHashMap.put("qwe", 12323);      // добавляем пару (1, 1)
        System.out.println(CYAN +"[ --> HashMap] [testing my hash map]" + myHashMap.put("k1", 22323));      // добавляем пару (2, 2)
        System.out.println(myHashMap.get("k1")); // возвращает 1
        System.out.println(myHashMap.get("k3")); // возвращает null (ключа нет)
        myHashMap.put("k2", 12);      // обновляем значение для ключа 2
        System.out.println(myHashMap.get("k2")); // возвращает 1
        //myHashMap.remove("2");      // удаляем ключ 2
        System.out.println(myHashMap +" * my [END]"+ RESET); // возвращает null (ключа нет)

        HashMap mMap = new HashMap();
        mMap.put("Key1", 1231231);
        mMap.put("Key1", 123);
        System.out.println("default hash map --> " + mMap.get("Key1")); // возвращает 1

        //Set<String> keys = myHashMap.keySet();
        //for (String key : keys) {
        //    System.out.println(key);
        //}
        
        /*for(int i = 0; i < 17; i++) {
            String proverka = "proverka ";
            StringBuilder sb = new StringBuilder();
            sb.append(i);
            proverka += sb.toString();
            myHashMap.put(proverka, 123);
        }
        System.out.println("to String after all --> " + myHashMap.toString());*/
    }

    // ANSI escape codes
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    public static final String BLUE_BOLD = "\033[1;34m";   // BLUE
    public static final String PURPLE_BOLD = "\033[1;35m";
    public static final String GREEN_BOLD = "\033[1;32m";  // GREEN
    public static final String YELLOW_BOLD = "\033[1;33m";  // GREEN

    public static final String PURPLE_BOLD_BRIGHT = "\033[1;95m";// PURPLE
    public static final String RED_BOLD_BRIGHT = "\033[1;91m";// PURPLE
    public static final String YELLOW_BOLD_BRIGHT = "\033[1;93m";// YELLOW

    public static final String CYAN_UNDERLINED = "\033[4;36m";   // CYAN
}