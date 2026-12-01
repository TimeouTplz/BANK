public class Event implements Comparable<Event> {
    public enum Type { GEN, REL }

    public double time;
    public Type type;
    public int payload;

    public Event(double time, Type type, int payload) {
        this.time = time;
        this.type = type;
        this.payload = payload;
    }

    @Override
    public int compareTo(Event other) {
        return Double.compare(this.time, other.time);
    }
}
