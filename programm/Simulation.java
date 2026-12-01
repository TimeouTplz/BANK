import java.util.*;

public class Simulation {
    private double currentTime = 0.0;
    private int numSources;
    private Device[] devices;
    private Buffer buffer;
    private PriorityQueue<Event> eventQueue;

    private double genMin, genMax, serviceMean;
    private Random random = new Random();

    private int reqIdCounter = 1;
    private int statsGenerated = 0;
    private int statsRejected = 0;
    private int statsProcessed = 0;

    private double totalTimeInSystem = 0.0;
    private double totalTimeInSystemProcessed = 0.0;
    private double totalWaitTime = 0.0;
    private double totalServiceTime = 0.0;

    private int lastDeviceIndex = -1;

    public Simulation(int numSources, int numDevices, int bufferCapacity,
                      double genMin, double genMax, double serviceMean) {
        this.numSources = numSources;
        this.devices = new Device[numDevices];
        for (int i = 0; i < numDevices; i++) {
            devices[i] = new Device(i + 1);
        }

        this.buffer = new Buffer(bufferCapacity);
        this.eventQueue = new PriorityQueue<>();

        this.genMin = genMin;
        this.genMax = genMax;
        this.serviceMean = serviceMean;
    }

    public void runStepByStep(int maxSteps) {
        System.out.println("Запуск пошагового режима... (Максимум шагов: " + maxSteps + ")");
        System.out.println("Нажмите Enter для следующего шага, или введите 'q' для выхода.");

        reset();

        for (int i = 1; i <= numSources; i++) {
            scheduleNextGeneration(i);
        }

        Scanner scanner = new Scanner(System.in);
        int step = 0;

        while (step < maxSteps && !eventQueue.isEmpty()) {
            System.out.println("\n--- Шаг " + (step + 1) + " ---");
            System.out.print("Нажмите Enter для продолжения (или 'q' + Enter для выхода): ");
                String input = scanner.nextLine();
            if (input.trim().equalsIgnoreCase("q")) {
                break;
            }

            Event event = eventQueue.poll();
            if (event == null) break;

            currentTime = event.time;
            String eventTypeStr = (event.type == Event.Type.GEN) ? "Генерация заявки" : "Освобождение прибора";
            System.out.printf("⏱ Время: %.2f | Событие: %s (ID источника/прибора: %d)\n",
                    currentTime, eventTypeStr, event.payload);

            if (event.type == Event.Type.GEN) {
                handleGeneration(event.payload);
            } else {
                handleRelease(event.payload);
            }

            printState();
            step++;
        }
        scanner.close();
        System.out.println("\nПошаговый режим завершен.");
        printResults();
    }

    private void reset() {
        currentTime = 0.0;
        for (Device d : devices) {
            d.isBusy = false;
            d.currentRequest = null;
            d.totalBusyTime = 0.0;
            d.processedCount = 0;
        }
        buffer.reset();
        eventQueue.clear();
        reqIdCounter = 1;
        statsGenerated = 0;
        statsRejected = 0;
        statsProcessed = 0;
        totalTimeInSystem = 0.0;
        totalTimeInSystemProcessed = 0.0;
        totalWaitTime = 0.0;
        totalServiceTime = 0.0;
        lastDeviceIndex = -1;
    }

    private void printState() {
        System.out.println("📊 Состояние системы:");
        System.out.printf("   Заявки: сгенерировано = %d, обслужено = %d, отклонено = %d\n",
                statsGenerated, statsProcessed, statsRejected);
        System.out.printf("   Буфер: %d / %d мест занято\n", buffer.getCount(), buffer.getCapacity());

        System.out.print("   Приборы: ");
        for (Device d : devices) {
            if (d.isBusy) {
                System.out.printf("[Прибор %d: Занят (Заявка #%d)] ", d.id, d.currentRequest.id);
            } else {
                System.out.printf("[Прибор %d: Свободен] ", d.id);
            }
        }
        System.out.println();
    }

    public void runAutomatic(int targetRequests) {
        System.out.println("Запуск автоматического режима... (Цель: " + targetRequests + " успешно сгенерированных заявок)");
        reset();

        for (int i = 1; i <= numSources; i++) {
            scheduleNextGeneration(i);
        }

        while (statsGenerated < targetRequests && !eventQueue.isEmpty()) {
            Event event = eventQueue.poll();
            if (event == null) break;

            currentTime = event.time;

            if (event.type == Event.Type.GEN) {
                handleGeneration(event.payload);
            } else {
                handleRelease(event.payload);
            }
        }

        printResults();
    }

    private void scheduleNextGeneration(int sourceId) {
        double delay = genMin + random.nextDouble() * (genMax - genMin);
        eventQueue.add(new Event(currentTime + delay, Event.Type.GEN, sourceId));
    }

    private void handleGeneration(int sourceId) {
        Request req = new Request(reqIdCounter++, sourceId, currentTime);
        statsGenerated++;
        scheduleNextGeneration(sourceId);

        Request evicted = buffer.addRequest(req);

        if (evicted != null) {
            statsRejected++;
            evicted.isRejected = true;
            evicted.timeExited = currentTime;
        }

        tryDispatch();
    }

    private void handleRelease(int deviceId) {
        Device dev = devices[deviceId - 1];
        dev.isBusy = false;

        Request req = dev.currentRequest;
        req.timeExited = currentTime;
        statsProcessed++;

        double timeInSystem = req.timeExited - req.timeGenerated;
        totalTimeInSystemProcessed += timeInSystem;

        totalWaitTime += (req.timeStartService - req.timeGenerated);
        totalServiceTime += (req.timeExited - req.timeStartService);

        dev.totalBusyTime += (req.timeExited - req.timeStartService);
        dev.processedCount++;
        dev.currentRequest = null;

        tryDispatch();
    }

    private void tryDispatch() {
        Device freeDevice = null;

        for (int i = 1; i <= devices.length; i++) {
            int checkIndex = (lastDeviceIndex + i) % devices.length;
            if (!devices[checkIndex].isBusy) {
                freeDevice = devices[checkIndex];
                lastDeviceIndex = checkIndex;
                break;
            }
        }

        if (freeDevice == null) return;

        Request req = buffer.selectRequest();
        if (req == null) return;

        freeDevice.isBusy = true;
        freeDevice.currentRequest = req;
        req.timeStartService = currentTime;

        double serviceTime = -serviceMean * Math.log(1.0 - random.nextDouble());
        eventQueue.add(new Event(currentTime + serviceTime, Event.Type.REL, freeDevice.id));
    }

    private void printResults() {
        System.out.println("\n=======================================================");
        System.out.println("РЕЗУЛЬТАТЫ МОДЕЛИРОВАНИЯ (ОР2)");
        System.out.println("=======================================================");
        System.out.printf("Общее время симуляции: %.2f\n", currentTime);
        System.out.println("Сгенерировано заявок: " + statsGenerated);
        System.out.println("Обслужено заявок: " + statsProcessed);
        System.out.println("Отклонено заявок: " + statsRejected);

        double pReject = (statsGenerated > 0) ? ((double) statsRejected / statsGenerated * 100) : 0.0;
        System.out.printf("Вероятность отказа (P_отк): %.2f%%\n", pReject);

        if (statsProcessed > 0) {
            System.out.printf("Среднее время пребывания в системе (T_преб): %.3f\n", totalTimeInSystemProcessed / statsProcessed);
            System.out.printf("Среднее время ожидания в буфере (T_ож): %.3f\n", totalWaitTime / statsProcessed);
            System.out.printf("Среднее время обслуживания (T_обсл): %.3f\n", totalServiceTime / statsProcessed);
        } else {
            System.out.println("Средние времена: Недостаточно данных (0 обслуженных заявок)");
        }

        System.out.println("\nЗагрузка приборов (К_исп):");
        for (Device d : devices) {
            double utilization = (currentTime > 0) ? (d.totalBusyTime / currentTime) * 100 : 0.0;
            System.out.printf("  Прибор %d: %.2f%% (Обслужено: %d)\n", d.id, utilization, d.processedCount);
        }
    }
}
