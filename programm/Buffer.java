public class Buffer {
    private Request[] slots;
    private int capacity;
    private int count;
    private int tail;

    public Buffer(int capacity) {
        this.capacity = capacity;
        this.slots = new Request[capacity];
        this.count = 0;
        this.tail = 0;
    }

    public boolean isFull() {
        return count == capacity;
    }

    public int getCount() {
        return count;
    }

    public int getCapacity() {
        return capacity;
    }

    public void reset() {
        this.slots = new Request[capacity];
        this.count = 0;
        this.tail = 0;
    }

    public Request addRequest(Request req) {
        if (isFull()) {
            int evictIndex = -1;
            double maxTime = -1.0;
            for (int i = 0; i < capacity; i++) {
                if (slots[i] != null && slots[i].timeGenerated > maxTime) {
                    maxTime = slots[i].timeGenerated;
                    evictIndex = i;
                }
            }

            Request evicted = slots[evictIndex];
            slots[evictIndex] = req;
            return evicted;
        }

        int insertIndex = tail;
        while (slots[insertIndex] != null) {
            insertIndex = (insertIndex + 1) % capacity;
        }

        slots[insertIndex] = req;
        count++;
        tail = (insertIndex + 1) % capacity;

        return null;
    }

    public Request selectRequest() {
        if (count == 0) return null;

        int bestIndex = -1;
        int bestPriority = Integer.MAX_VALUE;
        double maxTimeGenerated = -1.0;

        for (int i = 0; i < capacity; i++) {
            if (slots[i] != null) {
                if (slots[i].sourceId < bestPriority) {
                    bestPriority = slots[i].sourceId;
                    bestIndex = i;
                    maxTimeGenerated = slots[i].timeGenerated;
                } else if (slots[i].sourceId == bestPriority) {
                    if (slots[i].timeGenerated > maxTimeGenerated) {
                        bestIndex = i;
                        maxTimeGenerated = slots[i].timeGenerated;
                    }
                }
            }
        }

        if (bestIndex == -1) return null;

        Request selected = slots[bestIndex];
        slots[bestIndex] = null;
        count--;
        return selected;
    }

    public String getStateString() {
        StringBuilder sb = new StringBuilder("[ ");
        for (int i = 0; i < capacity; i++) {
            if (slots[i] == null) {
                sb.append("[  ---  ] ");
            } else {
                sb.append(String.format("[#%d(Ист%d)] ", slots[i].id, slots[i].sourceId));
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
