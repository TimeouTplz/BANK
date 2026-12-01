public class Request {
    public int id;
    public int sourceId;
    public double timeGenerated;
    public double timeStartService;
    public double timeExited;
    public boolean isRejected;

    public Request(int id, int sourceId, double timeGenerated) {
        this.id = id;
        this.sourceId = sourceId;
        this.timeGenerated = timeGenerated;
        this.isRejected = false;
    }
}
