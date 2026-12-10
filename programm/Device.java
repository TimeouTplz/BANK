public class Device {
    public int id;
    public boolean isBusy;
    public Request currentRequest;

    public double totalBusyTime = 0.0;
    public int processedCount = 0;

    public Device(int id) {
        this.id = id;
        this.isBusy = false;
    }
}
